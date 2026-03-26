package pl.matiu.keycloakconnectiontest.di

import pl.matiu.keycloakconnectiontest.data.TokenResponse
import retrofit2.Response
import javax.inject.Inject

class KeyCloakRepositoryImpl @Inject constructor(private val keyCloakApi: KeyCloakApi) : KeyCloakRepository {

    override suspend fun revokeToken(refreshToken: String): Response<Unit> {
        val response = keyCloakApi.revokeToken(refreshToken = refreshToken)

        return response
    }

    override suspend fun exchangeCodeForToken(code: String, codeVerifier: String): TokenResponse? {
        val response = keyCloakApi.exchangeCodeForToken(
            code = code,
            codeVerifier = codeVerifier
        )

        if(response.isSuccessful) {
            val body = response.body()
            return body

        } else {
            return null
        }
    }

    override suspend fun getAccount() {
        keyCloakApi.getAccount()
    }
}