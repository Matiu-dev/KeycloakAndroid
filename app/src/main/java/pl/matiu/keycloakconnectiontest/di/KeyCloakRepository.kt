package pl.matiu.keycloakconnectiontest.di

import pl.matiu.keycloakconnectiontest.data.TokenResponse

interface KeyCloakRepository {
    suspend fun revokeToken(refreshToken: String)
    suspend fun exchangeCodeForToken(code: String, codeVerifier: String): TokenResponse?
    suspend fun getAccount()
}