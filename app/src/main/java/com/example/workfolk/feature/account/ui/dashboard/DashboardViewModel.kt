package com.example.workfolk.feature.account.ui.dashboard

import androidx.lifecycle.*
import com.example.workfolk.core.model.User
import com.example.workfolk.feature.account.data.api.*
import com.example.workfolk.feature.account.data.repository.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class HomeState(
    val user: User? = null,
    val stats: HomeTotals? = null,
    val projects: List<HomeListing>? = null,
    val selected: HomeListing? = null,
    val gigCount: Int? = null,
    val proposals: List<HomeProposal>? = null,
    val feed: List<HomeListing>? = null,
    val ai: List<HomeMatch>? = null,
    val matching: Boolean = false,
    val sessionEnded: Boolean = false,
    val errors: Set<String> = emptySet()
) {
    val client get() = user?.role == "CLIENT"
    val applied get() = proposals.orEmpty().map { it.jobRequestId }.toSet()
    val busy: Boolean get() = !sessionEnded && (
        (user == null && "profile" !in errors) ||
        (user != null && ((stats == null && "stats" !in errors) ||
            (feed == null && "feed" !in errors) ||
            (client && projects == null && "projects" !in errors) ||
            (!client && gigCount == null && "gigs" !in errors) ||
            (!client && proposals == null && "proposals" !in errors))))
}

class DashboardViewModel : ViewModel() {
    private val repo = DashboardRepository()
    private val auth = AuthRepository()
    private val live = MutableLiveData(HomeState())
    val state: LiveData<HomeState> = live
    private val now get() = checkNotNull(live.value)
    private var matchJob: Job? = null
    private var loggingOut = false

    init { reload() }

    private fun runPart(key: String, task: suspend () -> Unit) = viewModelScope.launch {
        try {
            task()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (e is HttpException && e.code() == 401) {
                if (!loggingOut) {
                    loggingOut = true
                    try {
                        auth.logout()
                        live.value = HomeState(sessionEnded = true)
                    } catch (cancel: CancellationException) {
                        throw cancel
                    } catch (_: Exception) {
                        loggingOut = false
                        live.value = HomeState(errors = setOf("profile"))
                    }
                }
            } else if (!loggingOut) {
                live.value = now.copy(errors = now.errors + key,
                    matching = if (key == "ai") false else now.matching)
            }
        }
    }

    fun reload() {
        if (loggingOut) return
        matchJob?.cancel()
        live.value = HomeState()
        runPart("profile") {
            val me = repo.me()
            require(me.role in listOf("CLIENT", "FREELANCER"))
            val client = me.role == "CLIENT"
            live.value = now.copy(user = me)
            runPart("stats") {
                val totals = repo.totals(client)
                live.value = now.copy(stats = totals)
            }
            runPart("feed") {
                val items = repo.feed(client)
                live.value = now.copy(feed = items)
            }
            if (client) {
                runPart("projects") {
                    val jobs = repo.projects(me.id)
                    live.value = now.copy(projects = jobs, selected = jobs.firstOrNull())
                }
            } else {
                runPart("gigs") {
                    val count = repo.activeGigs(me.id)
                    live.value = now.copy(gigCount = count)
                }
                runPart("proposals") {
                    val entries = repo.proposals()
                    live.value = now.copy(proposals = entries)
                }
            }
        }
    }

    fun select(item: HomeListing) {
        if (now.matching) return
        live.value = now.copy(selected = item, ai = null, errors = now.errors - "ai")
    }

    fun match() {
        val s = now
        if (s.matching || loggingOut) return
        val target = (if (s.client) s.selected?.id else s.user?.id) ?: return
        live.value = s.copy(matching = true, errors = s.errors - "ai")
        matchJob = runPart("ai") {
            val rows = repo.match(s.client, target)
            live.value = now.copy(ai = rows, matching = false)
        }
    }
}
