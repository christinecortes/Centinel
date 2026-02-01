package com.example.centinel.pages

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.centinel.R
import com.example.centinel.ui.theme.Blue
import com.example.centinel.ui.theme.PlusJakartaSans
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.VisualTransformation
import com.example.centinel.domain.validation.ValidateConfirmPasswordUseCase
import com.example.centinel.domain.validation.ValidateEmailUseCase
import com.example.centinel.domain.validation.ValidatePasswordUseCase
import com.example.centinel.domain.validation.ValidationResult
import com.example.centinel.ui.state.InputFieldState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    onSignUp: () -> Unit,
    onGoogle: () -> Unit,
    onGoToSignIn: () -> Unit
) {
    val validateEmail = remember { ValidateEmailUseCase() }
    var emailState by remember { mutableStateOf(InputFieldState()) }

    val validatePassword = remember { ValidatePasswordUseCase() }
    var passwordState by remember { mutableStateOf(InputFieldState()) }

    val validateConfirmPassword = remember { ValidateConfirmPasswordUseCase() }
    var confirmPasswordState by remember { mutableStateOf(InputFieldState()) }

    val isFormValid by remember {
        derivedStateOf {
            emailState.isValid() && passwordState.isValid() && confirmPasswordState.isValid()
        }
    }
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

                TitleText("Sign up for Centinel")

                    InputEmailCard(
                        value = emailState.value,
                        errorText = emailState.error,
                        // makes it so error show only after being submitted/while typing initially
                        isTouched =  emailState.isTouched || hasSubmitted,
                        onValueChange = { newValue ->
                            val result = validateEmail(newValue)
                            emailState = emailState.copy(
                                value = newValue,
                                isTouched = true,
                                error = (result as? ValidationResult.Error)?.message
                            )
                        }
                    )

                    InputPasswordCard(
                        value = passwordState.value,
                        errorText = passwordState.error,
                        isTouched = passwordState.isTouched || hasSubmitted,
                        onValueChange = { newValue ->
                            val result = validatePassword(newValue)
                            passwordState = passwordState.copy(
                                value = newValue,
                                isTouched = true,
                                error = (result as? ValidationResult.Error)?.message
                            )

                            // re-validate 'confirm password' if user inputted there first
                            if (confirmPasswordState.isTouched) {
                                val confirmResult =
                                    validateConfirmPassword(newValue, confirmPasswordState.value)

                                confirmPasswordState = confirmPasswordState.copy(
                                    error = (confirmResult as? ValidationResult.Error)?.message
                                )
                            }

                        }
                    )

                    InputPasswordCard(
                        label = "Confirm Password",
                        placeholder = "Re-enter your password",
                        value = confirmPasswordState.value,
                        errorText = confirmPasswordState.error,
                        isTouched = confirmPasswordState.isTouched || hasSubmitted,
                        onValueChange = { newValue ->
                            val result = validateConfirmPassword(passwordState.value, newValue)
                            confirmPasswordState = confirmPasswordState.copy(
                                value = newValue,
                                isTouched = true,
                                error = (result as? ValidationResult.Error)?.message
                            )

                        }
                    )

                PrimaryAuthButton(text = "Sign Up") {
                    hasSubmitted = true

                    val emailResult = validateEmail(emailState.value)
                    val passwordResult = validatePassword(passwordState.value)
                    val confirmPasswordResult = validateConfirmPassword(passwordState.value, confirmPasswordState.value)

                    emailState = emailState.copy(
                        isTouched = true,
                        error = (emailResult as? ValidationResult.Error)?.message
                    )

                    passwordState = passwordState.copy(
                        isTouched = true,
                        error = (passwordResult as? ValidationResult.Error)?.message
                    )

                    confirmPasswordState = confirmPasswordState.copy(
                        isTouched = true,
                        error = (confirmPasswordResult as? ValidationResult.Error)?.message
                    )

                    if(isFormValid) {
                        Toast.makeText(
                            context,
                            "Account registered successfully.",
                            Toast.LENGTH_SHORT
                        ).show()

                        onSignUp()
                    }
                }

                DividerWithOr()

                GoogleButton(onClick = onGoogle)

                InlineActionButton(
                    prompt = "Already have an account?",
                    action = "Sign In",
                    onClick = onGoToSignIn
                )

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun InlineActionButton(
    prompt: String,
    action: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    centered: Boolean = true
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (centered) Arrangement.Center else Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$prompt ",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = PlusJakartaSans,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Text(
                text = action,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    color = Blue
                )
            )
        }
    }
}

@Composable
fun AppLogo() {
    Surface(
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 2.dp,
        modifier = Modifier.size(76.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.centinel_icon),
            contentDescription = "App Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun TitleText(
    text: String
) {
    Text(
        text,
        style = MaterialTheme.typography.headlineSmall.copy(
            fontFamily = PlusJakartaSans,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}

@Composable
fun InputEmailCard(
    label: String = "Email",
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "Enter email",
    errorText: String? = null,
    isTouched: Boolean = false
) {
    val isError = errorText != null && isTouched
    Column {
        OutlinedCard(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp,
                if (isError) {
                    MaterialTheme.colorScheme.error
                } else {
                    Color.DarkGray
                }),
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp, 12.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isError) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                )
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { inner ->
                        if (value.isEmpty()) {
                            Text(
                                placeholder,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                                )
                            )
                        }
                        inner()
                    }
                )
            }
        }

        if (isError) {
            Text(
                text = errorText,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp)
            )
        }
    }
}

@Composable
fun InputPasswordCard(
    label: String = "Password",
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "Enter password",
    errorText: String? = null,
    isTouched: Boolean = false
) {
    val isError = errorText != null && isTouched
    var visible by rememberSaveable { mutableStateOf(false) }

    Column {
        OutlinedCard(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp,
                if (isError) {
                    MaterialTheme.colorScheme.error
                } else {
                    Color.DarkGray
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp, 12.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isError) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        visualTransformation = if (visible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .weight(1f),
                        decorationBox = { inner ->
                            if (value.isEmpty()) {
                                Text(
                                    placeholder,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                                    )
                                )
                            }
                            inner()
                        }
                    )

                    IconButton(onClick = { visible = !visible }) {
                        Icon(
                            imageVector = if (visible) Icons.Outlined.Visibility
                            else Icons.Outlined.VisibilityOff,
                            contentDescription = if (visible) "Hide password" else "Show password",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        if (isError) {
            Text(
                text = errorText,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp)
            )
        }
    }
}

@Composable
fun PrimaryAuthButton(
    text: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Blue,
            contentColor = Color.White,
            disabledContainerColor = Blue.copy(alpha = 0.4f),
            disabledContentColor = Color.White.copy(alpha = 0.6f)
        )
    ) {
        Text(
            text,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = PlusJakartaSans, fontWeight = FontWeight.ExtraBold
            )
        )
    }
}

@Composable
fun DividerWithOr() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = DividerDefaults.Thickness,
            color = DividerDefaults.color
        )
        Text(
            "  Or  ",
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = PlusJakartaSans,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = DividerDefaults.Thickness,
            color = DividerDefaults.color
        )
    }
}

@Composable
fun GoogleButton(
    modifier: Modifier = Modifier,
    text: String = "Continue with Google",
    onClick: () -> Unit,
    googleIconRes: Int = R.drawable.google_icon,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color.DarkGray),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Icon(
            painter = painterResource(id = googleIconRes),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}
