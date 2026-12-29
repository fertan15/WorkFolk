package com.example.workfolk.shared.dialog

import android.content.Context
import com.google.android.material.dialog.MaterialAlertDialogBuilder

object DialogUtils {

    fun showConfirmation(
        context: Context,
        title: String,
        message: String,
        confirmText: String = "Konfirmasi",
        cancelText: String = "Batal",
        onConfirm: () -> Unit
    ) {

        MaterialAlertDialogBuilder(context)
            .setTitle(title)
            .setMessage(message)
            .setNegativeButton(cancelText, null)
            .setPositiveButton(confirmText) { _, _ ->
                onConfirm()
            }
            .show()
    }

    fun showDeleteDialog(
        context: Context,
        itemName: String,
        onConfirm: () -> Unit
    ) {

        showConfirmation(
            context = context,
            title = "Hapus Data",
            message = "Apakah kamu yakin ingin menghapus $itemName?",
            confirmText = "Hapus",
            onConfirm = onConfirm
        )
    }

    fun showLogoutDialog(
        context: Context,
        onConfirm: () -> Unit
    ) {

        showConfirmation(
            context = context,
            title = "Keluar dari Akun",
            message = "Apakah kamu yakin ingin keluar?",
            confirmText = "Keluar",
            onConfirm = onConfirm
        )
    }

    fun showSuccess(
        context: Context,
        message: String,
        onClose: () -> Unit = {}
    ) {

        MaterialAlertDialogBuilder(context)
            .setTitle("Berhasil")
            .setMessage(message)
            .setPositiveButton("OK") { _, _ ->
                onClose()
            }
            .show()
    }

    fun showError(
        context: Context,
        message: String
    ) {

        MaterialAlertDialogBuilder(context)
            .setTitle("Terjadi Kesalahan")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
}