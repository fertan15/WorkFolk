package com.example.workfolk.feature.account.ui.freelancerprofile

import androidx.lifecycle.*
import com.example.workfolk.R
import com.example.workfolk.core.model.User
import com.example.workfolk.feature.account.data.api.*
import com.example.workfolk.feature.account.data.repository.PublicProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class PublicSection<T>(
    val items: List<T> = emptyList(),
    val next: Int = 1,
    val busy: Boolean = false,
    val error: Boolean = false
)

data class PublicProfileState(
    val user: User? = null,
    val profileError: Int? = null,
    val gigs: PublicSection<PublicGig> = PublicSection(),
    val reviews: PublicSection<PublicReview> = PublicSection(),
    val summary: String = "",
    val generating: Boolean = false,
    val aiError: Int? = null
)

class FreelancerProfileViewModel(handle: SavedStateHandle) : ViewModel() {
    private val id = handle.get<String>("freelancerId").orEmpty()
    private val repo = PublicProfileRepository()
    private val live = MutableLiveData(PublicProfileState())
    val state: LiveData<PublicProfileState> = live
    private val current get() = checkNotNull(live.value)

    init { load() }

    private fun request(failed: (Exception) -> Unit, work: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                work()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                failed(e)
            }
        }
    }

    fun load() {
        live.value = PublicProfileState()
        request({ e ->
            val missing = e is IllegalArgumentException ||
                (e is HttpException && e.code() in listOf(400, 404))
            live.value = current.copy(profileError =
                if (missing) R.string.p06_missing else R.string.p06_error)
        }) {
            val user = repo.profile(id)
            live.value = current.copy(user = user, summary = user.aiReviewSummary.orEmpty())
            moreGigs()
            moreReviews()
        }
    }

    fun moreGigs() {
        val old = current.gigs
        if (old.busy || old.next == 0) return
        live.value = current.copy(gigs = old.copy(busy = true, error = false))
        request({ live.value = current.copy(gigs = old.copy(error = true)) }) {
            val result = repo.gigs(id, old.next)
            val next = if (old.next < (result.meta?.totalPages ?: 0)) old.next + 1 else 0
            live.value = current.copy(gigs = PublicSection(
                (old.items + result.data).distinctBy { it.id }, next
            ))
        }
    }

    fun moreReviews() {
        val old = current.reviews
        if (old.busy || old.next == 0) return
        live.value = current.copy(reviews = old.copy(busy = true, error = false))
        request({ live.value = current.copy(reviews = old.copy(error = true)) }) {
            val result = repo.reviews(id, old.next)
            val next = if (old.next < (result.meta?.totalPages ?: 0)) old.next + 1 else 0
            live.value = current.copy(reviews = PublicSection(
                (old.items + result.data.reviews).distinctBy { it.id }, next
            ))
        }
    }

    fun summarize() {
        if (current.generating || (current.user?.reviewCount ?: 0) < 1) return
        live.value = current.copy(generating = true, aiError = null)
        request({ e ->
            val message = when ((e as? HttpException)?.code()) {
                401 -> R.string.p06_login
                400 -> R.string.p06_no_reviews
                429 -> R.string.p06_quota
                else -> R.string.p06_ai_error
            }
            live.value = current.copy(generating = false, aiError = message)
        }) {
            val summary = repo.summary(id)
            live.value = current.copy(summary = summary, generating = false)
        }
    }
}
