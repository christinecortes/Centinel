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
import com.example.centinel.ui.state.InputFieldState
import com.example.centinel.domain.validation.ValidateEmailUseCase
import com.example.centinel.domain.validation.ValidationResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    onSendReset: (email: String) -> Unit,
    onGoToSignIn: () -> Unit
) {

    val validateEmail = remember { ValidateEmailUseCase() }
    var emailState by remember { mutableStateOf(InputFieldState()) }
    val isFormValid = emailState.value.isNotBlank() && emailState.error == null
    var hasSubmitted by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current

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

                InputEmailCard(
                    value = emailState.value,
                    placeholder = "Enter email to reset password",
                    errorText = emailState.error,
                    isTouched =  emailState.isTouched || hasSubmitted,
                    onValueChange = { newValue ->
                        val result = validateEmail(newValue)
                        emailState = emailState.copy(
                            value = newValue,
                            isTouched = true,
                            error = (result as? ValidationResult.Error)?.message
                        )
                    },
                )

                PrimaryAuthButton(
                    text = "Send Reset Link"
                ) {
                    hasSubmitted = true

                    val result = validateEmail(emailState.value)

                    emailState = emailState.copy(
                        isTouched = true,
                        error = (result as? ValidationResult.Error)?.message
                    )

                    if (result is ValidationResult.Success) {
                        onSendReset(emailState.value)

                        Toast.makeText(
                            context,
                            "Reset password link sent successfully",
                            Toast.LENGTH_SHORT
                            ).show()
                    }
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