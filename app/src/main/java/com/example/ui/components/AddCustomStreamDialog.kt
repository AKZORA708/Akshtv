package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.PureFrostWhite

@Composable
fun AddCustomStreamDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, url: String, category: String) -> Unit
) {
    val palette = LocalGlassPalette.current
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Entertainment") }
    var errorText by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            shape = RoundedCornerShape(26.dp),
            highlighted = true,
            elevationAlpha = 1.4f,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = stringResource(R.string.custom_stream_dialog_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = PureFrostWhite
                )
                Spacer(Modifier.height(14.dp))

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.primary,
                    unfocusedBorderColor = PureFrostWhite.copy(alpha = 0.2f),
                    focusedTextColor = PureFrostWhite,
                    unfocusedTextColor = PureFrostWhite,
                    focusedLabelColor = palette.primary,
                    unfocusedLabelColor = MistSecondary,
                    cursorColor = palette.primary
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorText = null },
                    label = { Text(stringResource(R.string.custom_stream_name_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("custom_name_input")
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it; errorText = null },
                    label = { Text(stringResource(R.string.custom_stream_url_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("custom_url_input")
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text(stringResource(R.string.custom_stream_cat_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("custom_category_input")
                )

                if (errorText != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = errorText.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(Modifier.height(18.dp))
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("custom_cancel_button")
                    ) {
                        Text(stringResource(R.string.action_cancel), color = MistSecondary)
                    }
                    Button(
                        onClick = {
                            val trimmedUrl = url.trim()
                            val trimmedName = name.trim()
                            when {
                                trimmedName.isEmpty() -> errorText = "Enter a channel name."
                                !(trimmedUrl.startsWith("https://", true) ||
                                    trimmedUrl.startsWith("http://", true)) ->
                                    errorText = "URL must start with https:// or http://"
                                else -> onAdd(trimmedName, trimmedUrl, category.trim().ifBlank { "Entertainment" })
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.primary,
                            contentColor = palette.background
                        ),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("custom_add_button")
                    ) {
                        Text(stringResource(R.string.action_add))
                    }
                }
            }
        }
    }
}
