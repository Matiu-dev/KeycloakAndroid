package pl.matiu.keycloakconnectiontest.di

import pl.matiu.keycloakconnectiontest.data.TokenResponse
import retrofit2.Response

interface KeyCloakRepository {
    suspend fun revokeToken(refreshToken: String): Response<Unit>
    suspend fun exchangeCodeForToken(code: String, codeVerifier: String): TokenResponse?
    suspend fun getAccount()
}