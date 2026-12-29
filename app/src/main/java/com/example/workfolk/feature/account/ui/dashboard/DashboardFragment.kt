package com.example.workfolk.feature.account.ui.dashboard

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavDeepLinkRequest
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.example.workfolk.R
import com.example.workfolk.core.utils.ImageUtils
import com.example.workfolk.databinding.FragmentDashboardBinding
import com.example.workfolk.databinding.ItemDashboardEntryBinding
import com.example.workfolk.feature.account.data.api.*
import com.example.workfolk.feature.account.data.repository.DashboardRules
import com.example.workfolk.feature.account.navigation.AccountNavigator
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

class DashboardFragment : Fragment(R.layout.fragment_dashboard) {
    private val vm: DashboardViewModel by viewModels()
    private val currency = NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
        maximumFractionDigits = 0
    }
    private fun money(amount: BigDecimal?) = amount?.let { currency.format(it) } ?: "—"

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val b = FragmentDashboardBinding.bind(view)
        b.refresh.setOnClickListener { vm.reload() }
        b.avatar.setOnClickListener { tab(R.id.myProfileFragment) }
        b.ordersLink.setOnClickListener { tab(R.id.orderListFragment) }
        b.ordersTile.setOnClickListener { tab(R.id.orderListFragment) }
        b.match.setOnClickListener { vm.match() }
        var previous: HomeState? = null
        vm.state.observe(viewLifecycleOwner) { s ->
            if (s.sessionEnded) {
                Toast.makeText(requireContext(), R.string.p03_expired, Toast.LENGTH_LONG).show()
                findNavController().navigate(R.id.loginFragment, null, navOptions {
                    popUpTo(R.id.nav_graph) { inclusive = true }
                    launchSingleTop = true
                })
                return@observe
            }
            val old = previous
            previous = s
            b.loading.isVisible = s.busy
            b.errorMessage.isVisible = s.errors.any { it != "ai" }
            b.refresh.isEnabled = !s.busy && !s.matching
            b.refresh.setText(if (b.errorMessage.isVisible) R.string.p03_retry else R.string.p03_refresh)
            b.body.isVisible = s.user != null
            val user = s.user ?: return@observe
            val client = s.client
            if (old?.user != user) {
                b.hello.text = getString(R.string.p03_hello, user.name.trim().substringBefore(' '))
                if (!user.avatarUrl.isNullOrBlank()) {
                    b.avatar.scaleType = ImageView.ScaleType.CENTER_CROP
                    ImageUtils.loadAvatar(b.avatar, user.avatarUrl)
                }
                b.role.setText(if (client) R.string.p03_client else R.string.p03_freelancer)
                b.valueLabel.setText(if (client) R.string.p03_spent else R.string.p03_earned)
                b.ordersLabel.setText(R.string.p03_active)
                b.ownedLabel.setText(if (client) R.string.p03_jobs else R.string.p03_gigs)
                b.proposalsLabel.setText(R.string.p03_proposals)
                b.proposalsTile.isVisible = !client
                b.heading.setText(if (client) R.string.p03_services else R.string.p03_opportunities)
                val browse = if (client) R.string.p03_browse_gigs else R.string.p03_browse_jobs
                val destination = if (client) R.id.gigListFragment else R.id.jobListFragment
                val create = link(if (client) "job/create" else "gig/create")
                val supported = findNavController().graph.hasDeepLink(create)
                b.primary.setText(when {
                    !supported -> browse
                    client -> R.string.p03_new_job
                    else -> R.string.p03_new_gig
                })
                b.primary.setOnClickListener {
                    if (supported) findNavController().navigate(create) else tab(destination)
                }
                b.browse.setText(browse)
                b.browse.isVisible = supported
                b.browse.setOnClickListener { tab(destination) }
            }
            val stats = s.stats
            b.ordersCount.text = stats?.active?.toString() ?: "—"
            b.ownedCount.text = (if (client) s.projects?.size else s.gigCount)?.toString() ?: "—"
            b.proposalsCount.text = s.proposals?.size?.toString() ?: "—"
            b.value.text = money(stats?.value)
            b.completed.isVisible = stats != null
            b.attention.isVisible = stats != null
            if (stats != null) {
                b.completed.text = getString(R.string.p03_completed, stats.completed)
                b.attention.text = getString(if (client) R.string.p03_review else R.string.p03_accept, stats.needsAction)
            }
            b.historyStatus.isVisible = stats?.recent.isNullOrEmpty()
            b.historyStatus.setText(when {
                "stats" in s.errors -> R.string.p03_orders_error
                stats == null -> R.string.p03_loading
                else -> R.string.p03_no_orders
            })
            if (stats == null || old?.stats != stats) {
                b.history.removeAllViews()
                stats?.recent?.forEach { order(b.history, it, client) }
            }
            b.project.isVisible = client && s.selected != null
            b.project.isEnabled = !s.matching
            b.project.text = getString(R.string.p03_for, s.selected?.title.orEmpty())
            b.project.setOnClickListener {
                val choices = s.projects.orEmpty()
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.p03_which)
                    .setItems(choices.map { it.title }.toTypedArray()) { _, index -> vm.select(choices[index]) }
                    .show()
            }
            b.match.isVisible = !client || s.selected != null
            b.match.isEnabled = !s.matching && !s.busy
            b.match.setText(when {
                s.matching -> R.string.p03_wait
                s.ai != null -> R.string.p03_again
                else -> R.string.p03_ai
            })
            renderMatches(b, s)
        }
    }

    private fun renderMatches(b: FragmentDashboardBinding, s: HomeState) {
        val aiRows = s.ai.orEmpty().mapNotNull { result ->
            val item = (if (s.client) result.gig else result.job) ?: return@mapNotNull null
            if (!s.client && item.id in s.applied) null else item to result
        }.distinctBy { it.first.id }
        val local = DashboardRules.picks(s.feed.orEmpty(), s.selected,
            s.user?.skills.orEmpty(), s.applied)
        b.hint.setText(when {
            aiRows.isNotEmpty() -> R.string.p03_rank
            !s.client -> R.string.p03_local_job
            s.selected != null -> R.string.p03_local_gig
            s.projects == null -> R.string.p03_recent_gigs
            else -> R.string.p03_no_project
        })
        val status = when {
            "ai" in s.errors -> R.string.p03_ai_error
            aiRows.isNotEmpty() -> null
            "feed" in s.errors -> R.string.p03_feed_error
            s.feed == null -> R.string.p03_loading
            local.isEmpty() -> R.string.p03_empty
            s.ai != null -> R.string.p03_ai_empty
            else -> null
        }
        b.note.isVisible = status != null
        status?.let { b.note.setText(it) }
        b.listings.removeAllViews()
        if (aiRows.isNotEmpty()) {
            aiRows.forEach { (item, match) -> listing(b.listings, item, match, s.client) }
        } else {
            local.forEach { listing(b.listings, it, null, s.client) }
        }
    }

    private fun card(parent: LinearLayout): ItemDashboardEntryBinding {
        val row = ItemDashboardEntryBinding.inflate(layoutInflater, parent, false)
        parent.addView(row.root)
        return row
    }

    private fun listing(parent: LinearLayout, item: HomeListing, match: HomeMatch?, client: Boolean) {
        val row = card(parent)
        val person = if (client) item.freelancer?.name else item.client?.name
        row.kicker.text = listOfNotNull(item.category, person).joinToString(" · ")
        row.title.text = item.title
        row.amount.text = if (client) getString(R.string.p03_price, money(item.priceBasic))
            else money(item.budgetMin) + " – " + money(item.budgetMax)
        val score = match?.matchScore?.takeIf { it in 0.0..100.0 }?.let {
            getString(R.string.p03_score, it.toInt())
        }
        row.reason.text = listOfNotNull(score, match?.reason).joinToString("\n")
        row.reason.isVisible = row.reason.text.isNotBlank()
        val owner = item.freelancerId
        if (client && !owner.isNullOrBlank()) {
            row.seller.isVisible = true
            row.seller.setOnClickListener {
                AccountNavigator.openFreelancerProfile(findNavController(), owner)
            }
        }
        val type = if (client) "gig" else "job"
        row.root.setOnClickListener {
            detail("$type/detail/${item.id}", item.title,
                listOfNotNull(row.amount.text.toString(), item.description).joinToString("\n\n"))
        }
    }

    private fun order(parent: LinearLayout, item: HomeOrder, client: Boolean) {
        val row = card(parent)
        val title = item.gig?.title ?: item.jobRequest?.title ?: getString(R.string.p03_order)
        val who = if (client) item.freelancer?.name else item.client?.name
        val status = when (item.status) {
            "PENDING" -> getString(R.string.p03_pending)
            "IN_PROGRESS" -> getString(R.string.p03_progress)
            "DELIVERED" -> getString(R.string.p03_delivered)
            "COMPLETED" -> getString(R.string.p03_done)
            "CANCELLED" -> getString(R.string.p03_cancelled)
            else -> item.status
        }
        row.kicker.text = listOfNotNull(status, who).joinToString(" · ")
        row.title.text = title
        row.amount.text = money(item.totalPrice)
        row.root.setOnClickListener {
            detail("order/detail/${item.id}", title, row.kicker.text.toString() + "\n" + row.amount.text)
        }
    }

    private fun link(path: String) =
        NavDeepLinkRequest.Builder.fromUri(Uri.parse("workfolk://$path")).build()

    private fun detail(path: String, title: String, text: String) {
        val nav = findNavController()
        val request = link(path)
        if (nav.graph.hasDeepLink(request)) nav.navigate(request)
        else MaterialAlertDialogBuilder(requireContext())
            .setTitle(title).setMessage(text).setPositiveButton(android.R.string.ok, null).show()
    }

    private fun tab(id: Int) {
        val menu = requireActivity().findViewById<BottomNavigationView>(R.id.bottomNavigation)
        if (menu != null) menu.selectedItemId = id else findNavController().navigate(id)
    }
}
