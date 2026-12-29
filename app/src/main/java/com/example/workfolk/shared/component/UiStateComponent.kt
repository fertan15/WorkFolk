package com.example.workfolk.shared.component

import androidx.core.view.isVisible
import com.example.workfolk.R
import com.example.workfolk.databinding.LayoutUiStateBinding
import android.view.View
import com.example.workfolk.core.utils.UiState
fun LayoutUiStateBinding.hideAll() {

    root.isVisible = false

    layoutLoading.isVisible = false
    layoutEmpty.isVisible = false
    layoutError.isVisible = false

    btnRetry.setOnClickListener(null)
}

fun LayoutUiStateBinding.showLoading(
    message: String = "Sedang memuat data..."
) {

    hideAll()

    root.isVisible = true
    layoutLoading.isVisible = true

    tvLoading.text = message
}

fun LayoutUiStateBinding.showEmpty(
    title: String = "Belum ada data",
    message: String = "Data akan muncul di sini.",
    icon: Int = R.drawable.ic_orders
) {

    hideAll()

    root.isVisible = true
    layoutEmpty.isVisible = true

    tvEmptyTitle.text = title
    tvEmptyMessage.text = message

    ivEmpty.setImageResource(icon)
}

fun LayoutUiStateBinding.showError(
    message: String,
    onRetry: () -> Unit
) {

    hideAll()

    root.isVisible = true
    layoutError.isVisible = true

    tvErrorMessage.text = message

    btnRetry.setOnClickListener {
        onRetry()
    }
}

fun <T> LayoutUiStateBinding.renderState(
    state: UiState<T>,
    content: View,
    emptyTitle: String = "Belum ada data",
    emptyMessage: String = "Data akan muncul di sini.",
    emptyIcon: Int = R.drawable.ic_orders,
    onRetry: () -> Unit,
    onSuccess: (T) -> Unit
) {

    content.isVisible = state is UiState.Success

    when (state) {

        UiState.Idle -> {
            hideAll()
        }

        UiState.Loading -> {
            showLoading()
        }

        UiState.Empty -> {
            showEmpty(
                title = emptyTitle,
                message = emptyMessage,
                icon = emptyIcon
            )
        }

        is UiState.Error -> {
            showError(
                message = state.message,
                onRetry = onRetry
            )
        }

        is UiState.Success -> {
            hideAll()
            onSuccess(state.data)
        }
    }
}