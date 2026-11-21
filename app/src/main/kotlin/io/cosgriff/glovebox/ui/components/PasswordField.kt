package io.cosgriff.glovebox.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType

/**
 * A backup password, typed into [state]: every character hidden unless [show], with the eye that turns it
 * on or off, which TalkBack reads as [toggleLabel] ("Show password"). A secure field, so it is marked a
 * password for accessibility and autofill, and can't be copied or cut.
 */
@Composable
internal fun PasswordField(
    label: String,
    state: TextFieldState,
    show: Boolean,
    onToggleShow: () -> Unit,
    toggleLabel: String,
    imeAction: ImeAction = ImeAction.Default,
    error: Boolean = false,
    enabled: Boolean = true,
) {
    OutlinedSecureTextField(
        state = state,
        label = { Text(label) },
        enabled = enabled,
        isError = error,
        // Hidden, not the last letter typed shown for a moment.
        textObfuscationMode = if (show) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
        // Password type also keeps it out of the keyboard's suggestions and learned words.
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false, imeAction = imeAction),
        trailingIcon = {
            IconButton(onClick = onToggleShow) {
                Icon(if (show) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, contentDescription = toggleLabel)
            }
        },
        modifier = Modifier.fillMaxWidth(),
    )
}
