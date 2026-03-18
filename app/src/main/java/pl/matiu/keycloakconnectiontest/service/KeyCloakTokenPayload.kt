package pl.matiu.keycloakconnectiontest.service

import com.google.gson.annotations.SerializedName

data class KeyCloakToken(
    @SerializedName("refresh_token")
    var refreshToken: String = "",

    @SerializedName("token")
    var token: String = "",

    @SerializedName("data")
    var data: KeycloakTokenPayload? = null,
)
data class KeycloakTokenPayload(
    @SerializedName("exp")
    var exp: Long? = null,

    @SerializedName("iat")
    val iat: Long? = null,

    @SerializedName("auth_time")
    val authTime: Long? = null,

    @SerializedName("jti")
    val jti: String? = null,

    @SerializedName("iss")
    val iss: String? = null,

    @SerializedName("aud")
    val aud: String? = null,

    @SerializedName("sub")
    val sub: String? = null,

    @SerializedName("typ")
    val typ: String? = null,

    @SerializedName("azp")
    val azp: String? = null,

    @SerializedName("sid")
    val sid: String? = null,

    @SerializedName("acr")
    val acr: String? = null,

    @SerializedName("allowed-origins")
    val allowedOrigins: List<String>? = null,

    @SerializedName("realm_access")
    val realmAccess: RealmAccess? = null,

    @SerializedName("resource_access")
    val resourceAccess: ResourceAccess? = null,

    @SerializedName("scope")
    val scope: String? = null,

    @SerializedName("email_verified")
    val emailVerified: Boolean? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("preferred_username")
    val preferredUsername: String? = null,

    @SerializedName("given_name")
    val givenName: String? = null,

    @SerializedName("family_name")
    val familyName: String? = null,

    @SerializedName("email")
    val email: String? = null
)

data class RealmAccess(
    @SerializedName("roles")
    val roles: List<String>? = null
)

data class ResourceAccess(
    @SerializedName("account")
    val account: AccountAccess? = null
)

data class AccountAccess(
    @SerializedName("roles")
    val roles: List<String>? = null
)