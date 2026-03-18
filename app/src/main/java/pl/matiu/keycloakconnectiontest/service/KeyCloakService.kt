package pl.matiu.keycloakconnectiontest.service

import android.util.Base64
import com.google.gson.Gson

fun getTokenDataFromJwt(accessToken: String, refreshToken: String): KeyCloakToken {

    var keycloakTokenPayload = KeyCloakToken()

    try {
        val parts = accessToken.split(".")
        if (parts.size > 2) {
            val payload = parts[1]
            val decodedBytes = Base64.decode(
                payload,
                Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
            )
            val json = String(decodedBytes, Charsets.UTF_8)

            var payloadMapped = Gson().fromJson(json, KeycloakTokenPayload::class.java)


            keycloakTokenPayload.token = accessToken
            keycloakTokenPayload.refreshToken = refreshToken
            keycloakTokenPayload.data = payloadMapped
        }
    } catch (e: Exception) {

    }

    return keycloakTokenPayload
}