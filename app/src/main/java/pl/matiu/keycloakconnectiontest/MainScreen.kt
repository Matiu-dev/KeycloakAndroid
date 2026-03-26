package pl.matiu.keycloakconnectiontest

import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val viewModel: MainActivityViewModel = hiltViewModel()
    val context = LocalContext.current
    val authState by viewModel.authState.collectAsState()

    var loginButtonVisibility by rememberSaveable { mutableStateOf(true) }


    Column(modifier = modifier) {

        when (val state = authState) {
            is AuthState.Idle -> {
                Text("Jesteś niezalogowany")
                loginButtonVisibility = true
            }
            is AuthState.Loading -> CircularProgressIndicator()
            is AuthState.Success -> {
                Text("Witaj ${state.keyCloakToken.data?.name}!")
                loginButtonVisibility = false
                viewModel.getAccount()
            }
            is AuthState.Error -> Text("Błąd: ${state.message}", color = Color.Red)
            AuthState.LogoutError -> {
                Text("Problem z wylogowaniem")
            }
            AuthState.LogoutSuccess -> {
                Text("Zostałeś wylogowany")
                loginButtonVisibility = true
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter)) {
                Column {
                    Row {
                        if(loginButtonVisibility) {
                            Button(
                                modifier = Modifier.fillMaxWidth().padding(start = 5.dp, end = 5.dp),
                                onClick = {
                                    viewModel.authorizationRequest(context as Activity, prompt = "login")
                                }) {
                                Text("Zaloguj")
                            }
                        } else {
                            Button(
                                modifier = Modifier.fillMaxWidth().padding(start = 5.dp, end = 5.dp),
                                onClick = {
                                    viewModel.revokeToken()
                                }) {
                                Text("Wyloguj")
                            }
                        }
                    }

                    if(loginButtonVisibility) {
                        Row {
                            Button(
                                modifier = Modifier.fillMaxWidth().padding(start = 5.dp, end = 5.dp),
                                onClick = {
                                    viewModel.authorizationRequest(context as Activity, prompt = "create")
                                }) {
                                Text("Zarejestruj")
                            }
                        }
                    }
                }

            }
        }

    }
}