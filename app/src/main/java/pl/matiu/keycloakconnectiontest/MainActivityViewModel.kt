package pl.matiu.keycloakconnectiontest


import android.app.Activity
import android.content.ContentValues.TAG
import android.content.Intent
import android.net.Uri
import android.util.Base64
import android.util.Log
import androidx.annotation.Nullable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationRequest
import net.openid.appauth.AuthorizationService
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.AuthorizationServiceConfiguration.RetrieveConfigurationCallback
import net.openid.appauth.RegistrationRequest
import net.openid.appauth.RegistrationResponse
import net.openid.appauth.ResponseTypeValues
import pl.matiu.keycloakconnectiontest.di.KeyCloakRepository
import pl.matiu.keycloakconnectiontest.service.KeyCloakToken
import pl.matiu.keycloakconnectiontest.service.getTokenDataFromJwt
import java.util.Arrays
import javax.inject.Inject


@HiltViewModel
class MainActivityViewModel @Inject constructor(
    private val keyCloakRepository: KeyCloakRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState
    private var codeVerifier: String = ""
    private var codeChallange: String = ""
    private lateinit var keyCloakToken: KeyCloakToken

    fun handleIntent(intent: Intent) {

        Log.d("AUTH", "handleIntent: ${intent.data}")

        val uri = intent.data

        if (uri != null && uri.scheme == "pl.matiu.keycloakconnectiontest") {
            val code = uri.getQueryParameter("code")
            val error = uri.getQueryParameter("error")

            when {
                code != null -> {
                    Log.d("AUTH", "Got code: $code")
                    _authState.value = AuthState.Loading
                    exchangeCodeForToken(code)
                }
                error != null -> {
                    _authState.value = AuthState.Error(error)
                }
                else -> {
                    Log.d("AUTH", "code and error are empty")
                }
            }
        } else {
            Log.d("AUTH", "Intent doesnt have data")
        }
    }

    private fun exchangeCodeForToken(code: String) {

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val newTokenResponse = keyCloakRepository.exchangeCodeForToken(code = code, codeVerifier = codeVerifier)
                newTokenResponse?.let {

                    val kCT = getTokenDataFromJwt(accessToken = it.accessToken, refreshToken = it.refreshToken)
                    keyCloakToken = kCT
                    _authState.value = AuthState.Success(keyCloakToken)
                }
            } catch (e: Exception) {
                Log.e("AUTH", "Token exchange error: ${e.message}")
                _authState.value = AuthState.Error(e.message ?: "Błąd")
            }
        }
    }

    fun authorizationRequest(activity: Activity, prompt: String) {
        _authState.value = AuthState.Loading

        codeVerifier = generateCodeVerifier()
        codeChallange = generateCodeChallenge(codeVerifier)

        val serviceConfig = AuthorizationServiceConfiguration(
            Uri.parse("http://10.0.2.2:8080/realms/myrealm/protocol/openid-connect/auth"),
            Uri.parse("http://10.0.2.2:8080/realms/myrealm/protocol/openid-connect/token")
        )

        val authRequest = AuthorizationRequest.Builder(
            serviceConfig,
            "myclient",
            ResponseTypeValues.CODE,
            Uri.parse("pl.matiu.keycloakconnectiontest://callback")
        )
            .setCodeVerifier(codeVerifier, codeChallange, "S256")
            .setScopes("openid", "profile", "email")
            .setPrompt(prompt)//login, create
            .build()

        val authService = AuthorizationService(activity)
        val authIntent = authService.getAuthorizationRequestIntent(authRequest)

        activity.startActivity(authIntent)
        authService.dispose()
    }

    fun revokeToken() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                keyCloakToken.refreshToken.let {
                    keyCloakRepository.revokeToken(refreshToken = it)
                    _authState.value = AuthState.Idle
                }
            }
        }
    }

    fun getAccount() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                keyCloakRepository.getAccount()
            }
        }
    }

    private fun generateCodeVerifier(): String {
        val bytes = ByteArray(32)
        java.security.SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    private fun generateCodeChallenge(verifier: String): String {
        val bytes = verifier.toByteArray(Charsets.US_ASCII)
        val digest = java.security.MessageDigest.getInstance("SHA-256").digest(bytes)
        return Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val keyCloakToken: KeyCloakToken) : AuthState()
    data class Error(val message: String) : AuthState()
}