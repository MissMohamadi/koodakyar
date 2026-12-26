package com.example.ui.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.KeyboardHide
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.PastelLavenderBorder

/**
 * Normalizes Persian/Arabic letter variants (ي/ی, ك/ک, half-spaces, case)
 * so text matching works reliably regardless of keyboard layout.
 */
fun normalizePersianForSearch(raw: String): String = raw
    .trim()
    .lowercase()
    .replace('ي', 'ی')
    .replace('ى', 'ی')
    .replace('ك', 'ک')
    .replace('ة', 'ه')
    .replace('أ', 'ا')
    .replace('إ', 'ا')
    .replace("\u200C", " ")

private val PERSIAN_KEY_ROWS = listOf(
    listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه"),
    listOf("خ", "ح", "ج", "چ", "ش", "س", "ی", "ب"),
    listOf("ل", "ا", "آ", "ت", "ن", "م", "ک", "گ"),
    listOf("ظ", "ط", "ز", "ژ", "ر", "ذ", "د", "پ", "و"),
)

@Composable
fun PersianSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    quickSuggestions: List<String> = emptyList(),
    testTag: String = "persian_search_input",
    modifier: Modifier = Modifier,
) {
    val dark = false
    val borderColor = if (dark) MaterialTheme.colorScheme.outline else PastelLavenderBorder
    var showPersianKeypad by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            placeholder = { Text(placeholder, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            leadingIcon = {
                Icon(
                    Icons.Filled.Search,
                    contentDescription = "جستجو",
                    tint = MaterialTheme.colorScheme.tertiary,
                )
            },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (query.isNotBlank()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.testTag("${testTag}_clear"),
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "پاک کردن جستجو")
                        }
                    }
                    IconButton(
                        onClick = {
                            val next = !showPersianKeypad
                            showPersianKeypad = next
                            if (next) keyboardController?.hide()
                        },
                        modifier = Modifier.testTag("${testTag}_fa_keypad_toggle"),
                    ) {
                        Icon(
                            imageVector = if (showPersianKeypad) Icons.Filled.KeyboardHide else Icons.Filled.Keyboard,
                            contentDescription = if (showPersianKeypad) "بستن کیبورد فارسی" else "باز کردن کیبورد فارسی داخلی",
                            tint = if (showPersianKeypad) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = borderColor,
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Search,
                hintLocales = LocaleList("fa"),
            ),
            singleLine = true,
            shape = RoundedCornerShape(50),
        )

        if (quickSuggestions.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "سریع:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 2.dp),
                )
                quickSuggestions.forEach { suggestion ->
                    val selected = normalizePersianForSearch(query) == normalizePersianForSearch(suggestion)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else borderColor,
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onQueryChange(if (selected) "" else suggestion) },
                    ) {
                        Text(
                            text = suggestion,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = showPersianKeypad) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${testTag}_fa_keypad"),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        "کیبورد فارسی داخلی (برای دستگاه‌های فاقد کیبورد فارسی)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp),
                    )
                    PERSIAN_KEY_ROWS.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            row.forEach { key ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(0.5.dp, borderColor),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onQueryChange(query + key) },
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Medium,
                                            textAlign = TextAlign.Center,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.5.dp, borderColor),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    if (query.isNotEmpty()) onQueryChange(query.dropLast(1))
                                },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Backspace,
                                    contentDescription = "حذف آخرین حرف",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.5.dp, borderColor),
                            modifier = Modifier
                                .weight(2f)
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    if (query.isNotEmpty() && !query.endsWith(" ")) onQueryChange("$query ")
                                },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("فاصله", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                        TextButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.heightIn(min = 44.dp),
                        ) { Text("پاک") }
                        TextButton(
                            onClick = { showPersianKeypad = false },
                            modifier = Modifier.heightIn(min = 44.dp),
                        ) { Text("بستن") }
                    }
                }
            }
        }
    }
}
