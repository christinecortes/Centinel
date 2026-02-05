package com.example.centinel.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.centinel.ui.theme.Blue
import com.example.centinel.ui.theme.PlusJakartaSans
import com.example.centinel.viewmodel.SignInViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignInScreen(
    viewModel: SignInViewModel = viewModel(),
    onSignIn: () -> Unit,
    onForgotPassword: () -> Unit,
    onGoogle: () -> Unit,
    onGoToSignUp: () -> Unit
) {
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(Modifier.height(112.dp))

                AppLogo()

                TitleText("Sign in to Centinel")

                Column(modifier = Modifier.fillMaxWidth()) {
                    InputEmailCard(
                        value = viewModel.email,
                        onValueChange = { viewModel.onEmailChange(it) }
                    )
                    viewModel.emailError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    InputPasswordCard(
                        value = viewModel.password,
                        onValueChange = { viewModel.onPasswordChange(it) }
                    )
                    viewModel.passwordError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                        )
                    }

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
                    viewModel.signIn(onSignIn)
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
