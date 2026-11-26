package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.mapboxtestapp.R

/**
 * Password field with an optional visibility toggle.
 *
 * @param label Header text displayed above the field.
 * @param value Current password value.
 * @param onValueChange Callback when the text changes.
 * @param placeholder Placeholder text when empty.
 * @param modifier Custom modifier for the field container.
 * @param showVisibilityToggle Whether to show the eye button that reveals the password.
 */
@Composable
fun PasswordTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    showVisibilityToggle: Boolean = true,
) {
    var isPasswordVisible by remember { mutableStateOf(false) }

    CustomTextField(
        label = label,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        visualTransformation = if (isPasswordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = if (showVisibilityToggle) {
            {
                IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                    Icon(
                        painter = painterResource(
                            id = if (isPasswordVisible) R.drawable.ic_eye else R.drawable.ic_eye_off
                        ),
                        contentDescription = if (isPasswordVisible) "Sembunyikan password" else "Tampilkan password",
                        tint = Color.Gray,
                    )
                }
            }
        } else {
            null
        },
    )
}
