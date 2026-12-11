package com.github.abappi19.kmp_query_example.core.designsystem.components

import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/** Card colours for list items: a soft neutral fill, tinted with the accent when selected. */
@Composable
fun selectableCardColors(selected: Boolean): CardColors = CardDefaults.cardColors(
    containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
)

/**
 * No lift on hover or press. Material raises a card 1dp on hover, and on the web canvas that shadow
 * paints a grey block over the card. The design is flat anyway; the hover tint is feedback enough.
 */
@Composable
fun flatCardElevation(): CardElevation = CardDefaults.cardElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp, 0.dp)
