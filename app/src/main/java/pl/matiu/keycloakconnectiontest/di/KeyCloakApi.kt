package pl.matiu.keycloakconnectiontest.di

import pl.matiu.keycloakconnectiontest.data.TokenResponse
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface KeyCloakApi {
    @FormUrlEncoded
    @POST("/realms/myrealm/protocol/openid-connect/revoke")
    suspend fun revokeToken(
        @Field("client_id") clientId: String = "myclient",
        @Field("token") refreshToken: String,
        @Field("token_type_hint") tokenTypeHint: String = "refresh_token"
    ): Response<Unit>

    @FormUrlEncoded
    @POST("/realms/myrealm/protocol/openid-connect/token")
    suspend fun exchangeCodeForToken(
        @Field("grant_type") grantType: String = "authorization_code",
        @Field("client_id") clientId: String = "myclient",
        @Field("code") code: String,
        @Field("redirect_uri") redirectUI: String = "pl.matiu.keycloakconnectiontest://callback",
        @Field("code_verifier") codeVerifier: String
    ): Response<TokenResponse>
}