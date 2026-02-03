package com.example.centinel.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.centinel.ui.theme.PlusJakartaSans
import com.example.centinel.viewmodel.ForgotPasswordViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    viewModel: ForgotPasswordViewModel = viewModel(),
    onSendReset: () -> Unit,
    onGoToSignIn: () -> Unit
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
                verticalArrangement = Arrangement.spacedBy(26.dp)
            ) {
                Spacer(Modifier.height(112.dp))

                AppLogo()

                TitleText("Forgot Password")

                Column(modifier = Modifier.fillMaxWidth()) {
                    InputEmailCard(
                        value = viewModel.email,
                        onValueChange = { viewModel.onEmailChange(it) },
                        placeholder = "Enter email to reset password",
                    )
                    viewModel.emailError?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = PlusJakartaSans,
                                color = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                        )
                    }
                }

                PrimaryAuthButton(text = "Send Reset Link") {
                    viewModel.sendResetLink(
                        onSendReset = onSendReset,
                        onSuccess = onGoToSignIn
                    )
                }


                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                )

                InlineActionButton(
                    prompt = "Remembered your password?",
                    action = "Sign In",
                    onClick = onGoToSignIn
                )

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}
