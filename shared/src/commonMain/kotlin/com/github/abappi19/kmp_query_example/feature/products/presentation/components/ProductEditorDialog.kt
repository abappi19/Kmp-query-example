package com.github.abappi19.kmp_query_example.feature.products.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.github.abappi19.kmp_query_example.feature.products.data.model.Category
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductDraft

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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(heading) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true)
                OutlinedTextField(
                    price,
                    { price = it },
                    label = { Text("Price") },
                    singleLine = true,
                    isError = price.isNotEmpty() && parsedPrice == null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                OutlinedTextField(description, { description = it }, label = { Text("Description") }, minLines = 3)
                Text("Category", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach {
                        FilterChip(selected = it.slug == category, onClick = { category = it.slug }, label = { Text(it.name) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = { onSave(ProductDraft(title.trim(), parsedPrice ?: return@TextButton, description.trim(), category)) },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
