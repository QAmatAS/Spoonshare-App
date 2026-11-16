package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.ui.theme.PrimaryTeal

/**
 * Reusable labeled text field component matching app design style.
 *
 * @param label Header text displayed above the text field.
 * @param value Current input text value.
 * @param onValueChange Callback when text changes.
 * @param modifier Custom modifier for the root container.
 * @param placeholder Placeholder text when empty.
 * @param helperText Optional note/message displayed below the text field.
 * @param isError Indicates if the text field is in an error state.
 * @param helperTextColor Custom color for helper text. Defaults to error red if isError is true, or gray otherwise.
 * @param singleLine Whether the text field should be single line.
 * @param visualTransformation Visual transformation for text (e.g. password masking).
 * @param keyboardOptions Keyboard options (e.g. keyboard type).
 * @param trailingIcon Optional trailing icon composable.
 */
@Composable
fun CustomTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    helperText: String = "",
    isError: Boolean = false,
    helperTextColor: Color? = null,
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
    ) {
        if (label.isNotEmpty()) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        TextField(
            value = value,
            onValueChange = onValueChange,
            isError = isError,
            placeholder = {
                if (placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        color = Color.Gray,
                        fontSize = 14.sp,
                    )
                }
            },
            singleLine = singleLine,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            trailingIcon = trailingIcon,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                errorContainerColor = Color.Transparent,
                focusedIndicatorColor = PrimaryTeal,
                unfocusedIndicatorColor = Color(0xFFE0E0E0),
                errorIndicatorColor = Color(0xFFD32F2F),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                errorTextColor = Color.Black,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        if (helperText.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            val noteColor = helperTextColor ?: if (isError) Color(0xFFD32F2F) else Color.Gray
            Text(
                text = helperText,
                fontSize = 12.sp,
                color = noteColor,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CustomTextFieldPreview() {
    Column(modifier = Modifier.fillMaxWidth()) {
        CustomTextField(
            label = "Username",
            value = "MonaNeko",
            onValueChange = {},
            placeholder = "Isi Username Anda",
            helperText = "Username available",
            helperTextColor = Color(0xFF388E3C),
        )
        Spacer(modifier = Modifier.height(16.dp))
        CustomTextField(
            label = "Confirm Password",
            value = "12345",
            onValueChange = {},
            isError = true,
            helperText = "Password didn't match",
        )
    }
}
