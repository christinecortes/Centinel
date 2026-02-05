package com.example.centinel.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.centinel.ui.theme.Blue
import com.example.centinel.ui.theme.PlusJakartaSans

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignInScreen(
    onSignIn: () -> Unit,
    onForgotPassword: () -> Unit,
    onGoogle: () -> Unit,
    onGoToSignUp: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.surface
    ) { inner ->
        Surface(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 0.dp)
                    .imePadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(26.dp)
            ) {
                Spacer(Modifier.height(112.dp))

                AppLogo()

                TitleText("Sign in to Centinel")

                InputEmailCard(
                    value = email,
                    onValueChange = { email = it }
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    InputPasswordCard(
                        value = password,
                        onValueChange = { password = it }
                    )

                    Box(Modifier.fillMaxWidth()) {
                        TextButton(
                            onClick = onForgotPassword,
                            modifier = Modifier.align(Alignment.CenterEnd)
                        ) {
                            Text(
                                "Forgot password?",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Blue
                                )
                            )
                        }
                    }
                }

                PrimaryAuthButton(text = "Sign In") {
                    onSignIn()
                }

                DividerWithOr()

                GoogleButton(onClick = onGoogle)

                InlineActionButton(
                    prompt = "Don't have an account yet?",
                    action = "Sign Up",
                    onClick = onGoToSignUp
                )

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}