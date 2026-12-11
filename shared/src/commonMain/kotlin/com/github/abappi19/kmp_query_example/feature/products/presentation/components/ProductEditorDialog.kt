package com.github.abappi19.kmp_query_example.feature.products.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.github.abappi19.kmp_query_example.core.designsystem.components.Chip
import com.github.abappi19.kmp_query_example.feature.products.data.model.Category
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductDraft

/** Add or edit a product: a roomy rounded sheet with filled fields, a header and a sticky footer. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductEditorDialog(
    heading: String,
    initial: ProductDraft?,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (ProductDraft) -> Unit,
) {
    var title by rememberSaveable { mutableStateOf(initial?.title.orEmpty()) }
    var price by rememberSaveable { mutableStateOf(initial?.price?.toString().orEmpty()) }
    var description by rememberSaveable { mutableStateOf(initial?.description.orEmpty()) }
    var category by rememberSaveable { mutableStateOf(initial?.category ?: categories.firstOrNull()?.slug.orEmpty()) }

    val parsedPrice = price.toDoubleOrNull()?.takeIf { it > 0 }
    val canSave = title.isNotBlank() && parsedPrice != null && category.isNotEmpty()

    // Our own width instead of the platform's, so it can grow to a comfortable form size on big screens.
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.padding(16.dp).widthIn(max = 560.dp).fillMaxWidth(),
        ) {
            Column {
                Row(Modifier.padding(start = 24.dp, end = 16.dp, top = 20.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(heading, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            if (initial == null) "It shows up at the top of the list straight away." else "Changes appear everywhere this product is shown.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    FilledTonalIconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, "Close") }
                }

                Column(
                    Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Field("Title") { FilledField(title, { title = it }, "e.g. Linen armchair") }
                    Field("Price") {
                        FilledField(
                            price,
                            { price = it },
                            "0.00",
                            prefix = "$ ",
                            isError = price.isNotEmpty() && parsedPrice == null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        )
                    }
                    Field("Description") { FilledField(description, { description = it }, "What makes it special?", singleLine = false) }
                    Field("Category") {
                        // No extra row gap: each chip already reserves a 48dp touch area around itself.
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            categories.forEach { Chip(it.name, it.slug == category) { category = it.slug } }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        enabled = canSave,
                        onClick = { onSave(ProductDraft(title.trim(), parsedPrice ?: return@Button, description.trim(), category)) },
                    ) { Text(if (initial == null) "Add product" else "Save changes") }
                }
            }
        }
    }
}

@Composable
private fun Field(label: String, content: @Composable () -> Unit) = Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    content()
}

@Composable
private fun FilledField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    prefix: String? = null,
    singleLine: Boolean = true,
    isError: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) = TextField(
    value = value,
    onValueChange = onValueChange,
    placeholder = { Text(placeholder) },
    prefix = prefix?.let { { Text(it) } },
    singleLine = singleLine,
    minLines = if (singleLine) 1 else 4,
    isError = isError,
    keyboardOptions = keyboardOptions,
    shape = MaterialTheme.shapes.medium,
    colors = TextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
        errorContainerColor = MaterialTheme.colorScheme.surfaceContainer,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        errorIndicatorColor = Color.Transparent,
    ),
    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
)
