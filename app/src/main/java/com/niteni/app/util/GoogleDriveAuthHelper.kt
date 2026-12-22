package com.niteni.app.util

import android.accounts.Account
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.RevokeAccessRequest
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Scope

object GoogleDriveAuthHelper {

    private const val GOOGLE_ACCOUNT_TYPE = "com.google"

    fun buildAuthorizationRequest(accountEmail: String? = null): AuthorizationRequest {
        val builder = AuthorizationRequest.builder()
            .setRequestedScopes(listOf(Scope(GoogleDriveBackupClient.DRIVE_APP_DATA_SCOPE)))
        val cleanEmail = accountEmail?.trim()?.takeIf { it.isNotEmpty() }
        if (cleanEmail != null) {
            builder.setAccount(Account(cleanEmail, GOOGLE_ACCOUNT_TYPE))
        }
        return builder.build()
    }

    fun buildRevokeAccessRequest(accountEmail: String): RevokeAccessRequest {
        return RevokeAccessRequest.builder()
            .setAccount(Account(accountEmail.trim(), GOOGLE_ACCOUNT_TYPE))
            .setScopes(listOf(Scope(GoogleDriveBackupClient.DRIVE_APP_DATA_SCOPE)))
            .build()
    }

    fun mapAuthErrorMessage(throwable: Throwable): String {
        val apiException = throwable as? ApiException
        return when (apiException?.statusCode) {
            CommonStatusCodes.NETWORK_ERROR ->
                "Koneksi internet bermasalah. Periksa jaringan lalu coba lagi."
            CommonStatusCodes.DEVELOPER_ERROR ->
                "Konfigurasi Google Drive API belum aktif untuk aplikasi ini (OAuth SHA-1)."
            CommonStatusCodes.CANCELED ->
                "Penyambungan akun Google Drive dibatalkan."
            CommonStatusCodes.SIGN_IN_REQUIRED ->
                "Silakan login ulang ke akun Google Drive."
            else ->
                throwable.message?.takeIf { it.isNotBlank() }
                    ?: "Gagal menyambungkan akun Google Drive."
        }
    }
}
