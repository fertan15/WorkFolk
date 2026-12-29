package com.example.workfolk.feature.account.ui.freelancerprofile

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavDeepLinkRequest
import androidx.navigation.fragment.findNavController
import com.example.workfolk.R
import com.example.workfolk.core.utils.ImageUtils
import com.example.workfolk.databinding.FragmentFreelancerProfileBinding
import com.example.workfolk.databinding.ItemPublicEntryBinding
import com.example.workfolk.feature.account.data.api.PublicGig
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.NumberFormat
import java.util.Locale

class FreelancerProfileFragment : Fragment(R.layout.fragment_freelancer_profile) {
    private val vm: FreelancerProfileViewModel by viewModels()
    private val rupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
        maximumFractionDigits = 0
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val b = FragmentFreelancerProfileBinding.bind(view)
        b.bar.setNavigationOnClickListener { findNavController().navigateUp() }
        b.retry.setOnClickListener { vm.load() }
        b.gigsMore.setOnClickListener { vm.moreGigs() }
        b.reviewsMore.setOnClickListener { vm.moreReviews() }
        b.generate.setOnClickListener { vm.summarize() }

        var headerBound = false
        vm.state.observe(viewLifecycleOwner) { s ->
            val user = s.user
            b.loading.isVisible = user == null && s.profileError == null
            b.errorText.isVisible = s.profileError != null
            b.retry.isVisible = s.profileError != null
            s.profileError?.let { b.errorText.setText(it) }
            b.content.isVisible = user != null
            if (user == null) return@observe

            val count = user.reviewCount ?: 0
            if (!headerBound) {
                headerBound = true
                b.userName.text = user.name
                b.bio.text = user.bio?.takeIf { it.isNotBlank() } ?: getString(R.string.p06_no_bio)
                if (!user.avatarUrl.isNullOrBlank()) {
                    b.avatar.scaleType = ImageView.ScaleType.CENTER_CROP
                    ImageUtils.loadAvatar(b.avatar, user.avatarUrl)
                }
                b.rating.text = when (count) {
                    0 -> getString(R.string.p06_no_reviews)
                    1 -> getString(R.string.p06_one, user.ratingAvg ?: 0.0)
                    else -> getString(R.string.p06_rating, user.ratingAvg ?: 0.0, count)
                }
                val skills = user.skills.orEmpty().filter { it.isNotBlank() }.distinct()
                b.skillsTitle.isVisible = skills.isNotEmpty()
                b.skills.isVisible = skills.isNotEmpty()
                skills.forEach { skill ->
                    b.skills.addView(Chip(requireContext()).apply {
                        text = skill
                        isCheckable = false
                        isClickable = false
                        setChipBackgroundColorResource(R.color.wf_primary_light)
                        setTextColor(ContextCompat.getColor(context, R.color.wf_primary_dark))
                        chipStrokeWidth = 0f
                    })
                }
            }

            b.aiCard.isVisible = count > 0
            b.summary.text = s.summary
            b.summary.isVisible = s.summary.isNotBlank()
            b.aiError.isVisible = s.aiError != null
            s.aiError?.let { b.aiError.setText(it) }
            b.generate.isEnabled = !s.generating
            b.generate.setText(when {
                s.generating -> R.string.p06_generating
                s.summary.isBlank() -> R.string.p06_generate
                else -> R.string.p06_refresh
            })

            addRows(b.gigs, s.gigs.items) { row, gig ->
                row.headline.text = gig.title
                row.detail.text = gig.category
                row.meta.text = getString(R.string.p06_price, rupiah.format(gig.priceBasic), gig.deliveryDays)
                if (!gig.thumbnailUrl.isNullOrBlank()) {
                    row.cover.isVisible = true
                    ImageUtils.loadThumbnail(row.cover, gig.thumbnailUrl)
                }
                row.root.isFocusable = true
                row.root.setOnClickListener { openGig(gig) }
            }
            addRows(b.reviews, s.reviews.items) { row, review ->
                val author = review.client?.name ?: getString(R.string.p06_author)
                row.headline.text = getString(R.string.p06_review, author, review.rating)
                row.detail.text = review.comment.orEmpty()
                row.meta.text = review.createdAt.take(10)
            }
            section(s.gigs, b.gigsStatus, b.gigsMore, R.string.p06_empty_gigs)
            section(s.reviews, b.reviewsStatus, b.reviewsMore, R.string.p06_no_reviews)
        }
    }

    private fun <T> addRows(parent: LinearLayout, items: List<T>, bind: (ItemPublicEntryBinding, T) -> Unit) {
        for (index in parent.childCount until items.size) {
            val row = ItemPublicEntryBinding.inflate(layoutInflater, parent, false)
            bind(row, items[index])
            parent.addView(row.root)
        }
    }

    private fun section(data: PublicSection<*>, label: TextView, button: TextView, empty: Int) {
        val message = when {
            data.busy -> R.string.p06_loading
            data.error -> R.string.p06_error
            data.items.isEmpty() && data.next == 0 -> empty
            else -> null
        }
        label.isVisible = message != null
        message?.let { label.setText(it) }
        button.isVisible = !data.busy && data.next > 0
        button.setText(if (data.error) R.string.p06_retry else R.string.p06_more)
    }

    private fun openGig(gig: PublicGig) {
        val nav = findNavController()
        val uri = Uri.parse("workfolk://gig/detail").buildUpon().appendPath(gig.id).build()
        val request = NavDeepLinkRequest.Builder.fromUri(uri).build()
        if (nav.graph.hasDeepLink(request)) {
            nav.navigate(request)
        } else {
            val price = getString(R.string.p06_price, rupiah.format(gig.priceBasic), gig.deliveryDays)
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(gig.title)
                .setMessage(price + "\n\n" + gig.description)
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
    }
}
