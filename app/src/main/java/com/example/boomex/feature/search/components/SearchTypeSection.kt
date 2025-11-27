package com.example.boomex.feature.search.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ElevatedFilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.capitalize
import androidx.compose.ui.unit.dp
import com.example.boomex.core.presentation.SearchType
import java.util.Locale

@Composable
fun SearchTypeSection(
	selectedSearchType: SearchType,
	modifier: Modifier = Modifier,
	onSelect: (SearchType) -> Unit
) {
	Row (
		modifier = modifier
			.fillMaxWidth()
			.horizontalScroll(rememberScrollState()),
	){
		SearchType.entries.forEach { searchType ->
			Spacer(Modifier.width(16.dp))
			ElevatedFilterChip(
				selected = searchType == selectedSearchType,
				onClick = {
					onSelect(searchType)
				},
				label = {
					Text(searchType.value)
				},
				shape = RoundedCornerShape(16.dp),
				colors = FilterChipDefaults.filterChipColors(
					containerColor = MaterialTheme.colorScheme.surface,
					selectedContainerColor = MaterialTheme.colorScheme.primary,
					selectedLabelColor = MaterialTheme.colorScheme.surfaceContainerLowest
				)
			)
		}
		Spacer(Modifier.width(16.dp))
	}
}