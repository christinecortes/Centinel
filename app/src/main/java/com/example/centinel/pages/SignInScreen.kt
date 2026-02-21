package com.example.centinel.pages

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.centinel.ui.theme.Blue
import com.example.centinel.ui.theme.PlusJakartaSans
import com.example.centinel.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignInScreen(
    onSignIn: () -> Unit,
    onForgotPassword: () -> Unit,
    onGoogle: () -> Unit,
    onGoToSignUp: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            state.successMessage?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            }
            viewModel.clearSuccessFlag()
            onSignIn()
        }
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearError()
        }
    }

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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(Modifier.height(100.dp))

                AppLogo()

                TitleText("Sign in to Centinel")

                Spacer(Modifier.height(8.dp))

                InputEmailCard(
                    value = state.email,
                    onValueChange = viewModel::onEmailChange,
                    error = state.emailError
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    InputPasswordCard(
                        value = state.password,
                        onValueChange = viewModel::onPasswordChange,
                        error = state.passwordError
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

                Spacer(Modifier.height(46.dp))

                PrimaryAuthButton(
                    text = if (state.isLoading) "Signing In..." else "Sign In",
                    onClick = viewModel::signIn,
                    enabled = !state.isLoading
                )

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