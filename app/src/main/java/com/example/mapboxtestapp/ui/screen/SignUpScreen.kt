package com.example.mapboxtestapp.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mapboxtestapp.R
import com.example.mapboxtestapp.ui.components.AuthScreenScaffold
import com.example.mapboxtestapp.ui.components.CustomTextField
import com.example.mapboxtestapp.ui.components.PasswordTextField
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.viewmodel.SignUpUiState
import com.example.mapboxtestapp.ui.viewmodel.SignUpViewModel

/**
 * Sign Up Screen Composable connected to [SignUpViewModel] and the backend
 * (`POST /api/users`).
 *
 * @param modifier Custom modifier for the root container.
 * @param viewModel ViewModel managing screen state and registration logic.
 * @param onSignUpSuccess Callback triggered when the account is created.
 * @param customImagePainter Optional custom painter to override the bottom illustration.
 */
@Composable
fun SignUpScreen(
    modifier: Modifier = Modifier,
    viewModel: SignUpViewModel = viewModel(),
    onSignUpSuccess: () -> Unit = {},
    customImagePainter: Painter? = null,
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isRegistered) {
        if (uiState.isRegistered) {
            onSignUpSuccess()
        }
    }

    SignUpScreenContent(
        modifier = modifier,
        uiState = uiState,
        onNameChange = viewModel::onNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onSignUpClick = viewModel::signUp,
        customImagePainter = customImagePainter,
    )
}

/**
 * Stateless Sign Up Screen Content Composable.
 */
@Composable
fun SignUpScreenContent(
    uiState: SignUpUiState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onSignUpClick: () -> Unit,
    modifier: Modifier = Modifier,
    customImagePainter: Painter? = null,
) {
    AuthScreenScaffold(
        title = "Buat Akun",
        subtitle = "Daftar untuk mulai berbagi makanan",
        imageContentDescription = "Ilustrasi tas belanja berisi makanan",
        imageRes = R.drawable.illus_signup,
        modifier = modifier,
        imagePainter = customImagePainter,
        contentTopSpacing = 32.dp,
        imageHeight = 200.dp,
    ) {
        // Email Field
        CustomTextField(
            label = "Email",
            value = uiState.email,
            onValueChange = onEmailChange,
            placeholder = "nama@email.com",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Name Field (sent to the backend as `name`)
        CustomTextField(
            label = "Username",
            value = uiState.name,
            onValueChange = onNameChange,
            placeholder = "Contoh: maya.lin",
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Create Password Field
        PasswordTextField(
            label = "Buat password",
            value = uiState.password,
            onValueChange = onPasswordChange,
            placeholder = "Minimal 6 karakter",
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Confirm Password Field
        PasswordTextField(
            label = "Konfirmasi password",
            value = uiState.confirmPassword,
            onValueChange = onConfirmPasswordChange,
            placeholder = "Ulangi password",
        )

        if (uiState.errorMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = uiState.errorMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Sign Up Button
        OutlinedButton(
            onClick = onSignUpClick,
            enabled = !uiState.isLoading,
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(48.dp),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.5.dp, PrimaryTeal),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = PrimaryTeal
            ),
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = PrimaryTeal,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.5.dp,
                )
            } else {
                Text(
                    text = "Daftar",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryTeal,
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SignUpScreenPreview() {
    SignUpScreenContent(
        uiState = SignUpUiState(),
        onNameChange = {},
        onEmailChange = {},
        onPasswordChange = {},
        onConfirmPasswordChange = {},
        onSignUpClick = {},
    )
}
