package com.example.centinel.pages

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.centinel.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    onSendReset: () -> Unit,
    onGoToSignIn: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    val context = LocalContext.current

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            Toast.makeText(
                context,
                "A reset link has been sent. Please check your spam folder.",
                Toast.LENGTH_LONG
            ).show()

            viewModel.clearSuccessFlag()
            onSendReset()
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

                TitleText("Forgot Password")

                Spacer(Modifier.height(8.dp))

                InputEmailCard(
                    value = state.email,
                    onValueChange = viewModel::onEmailChange,
                    error = state.emailError
                )

                PrimaryAuthButton(
                    text = if (state.isLoading) "Sending..." else "Send Reset Link",
                    onClick = viewModel::resetPassword,
                    enabled = !state.isLoading
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(259.dp)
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