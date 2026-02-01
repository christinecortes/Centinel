package com.example.centinel.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.centinel.ui.theme.Blue
import com.example.centinel.ui.theme.PlusJakartaSans

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LockScreen(
    onUseBiometric: () -> Unit,
    onUsePin: () -> Unit
) {

    // clears focus (from text field from previous screen) so it hides keyboard automatically when new screen shows up
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        focusManager.clearFocus()
        keyboardController?.hide()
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
                verticalArrangement = Arrangement.spacedBy(26.dp)
            ) {
                Spacer(Modifier.height(112.dp))

                AppLogo()

                TitleText("Welcome to Centinel")

                Spacer(Modifier.weight(1f))

                FilledTonalIconButton(
                    onClick = onUseBiometric,
                    modifier = Modifier.size(86.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Blue.copy(alpha = 0.12f),
                        contentColor = Blue
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Fingerprint,
                        contentDescription = "Use fingerprint",
                        modifier = Modifier.size(62.dp)
                    )
                }

                Text(
                    text = "Touch the fingerprint sensor to unlock",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = PlusJakartaSans,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    textAlign = TextAlign.Center
                )

                TextButton(onClick = onUsePin) {
                    Text(
                        text = "USE  PIN",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.SemiBold,
                            color = Blue
                        )
                    )
                }

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}