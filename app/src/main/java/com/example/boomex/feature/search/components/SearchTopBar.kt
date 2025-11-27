package com.example.boomex.feature.search.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.boomex.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchTopBar(
	query: String,
	expanded: Boolean,
	modifier: Modifier = Modifier,
	onQueryChange: (String) -> Unit,
	onExpandChange: (Boolean) -> Unit,
	onSearchClicked: (String) -> Unit,
	onBackClicked: () -> Unit
){
	val focusRequester = remember { FocusRequester() }

	LaunchedEffect(Unit){
		focusRequester.requestFocus()
	}

	SearchBar(
		inputField = {
			SearchBarDefaults.InputField(
				query = query,
				onQueryChange = onQueryChange,
				onSearch = {
					onSearchClicked(it)
					onExpandChange(false)
				},
				expanded = expanded,
				onExpandedChange = onExpandChange,
				modifier = Modifier
					.focusRequester(focusRequester)
					.shadow(elevation = 1.dp , shape = RoundedCornerShape(32.dp))
					.background(MaterialTheme.colorScheme.surface),
				placeholder = {
					Text(
						text = stringResource(R.string.search),
						style = MaterialTheme.typography.bodyLarge.copy(
							color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
						)
					)
				},
				leadingIcon = {
					IconButton(onClick = onBackClicked ) {
						Icon(
							painter = painterResource(R.drawable.ic_arrow_back),
							contentDescription = null
						)
					}
				},
				trailingIcon = {
					Row {
						if (query.isNotEmpty()) {
							IconButton(
								onClick = { onQueryChange("") },
								modifier = Modifier.testTag("clearQuery")
							) {
								Icon(
									painter = painterResource(R.drawable.ic_close),
									contentDescription = null
								)
							}
						}
						IconButton(
							onClick = { onSearchClicked(query); onExpandChange(false) },
							modifier = Modifier.testTag("searchButton")
						) {
							Icon(
								painterResource(R.drawable.ic_search),
								contentDescription = null
							)
						}
					}
				},

				)
		},
		expanded =  false,
		onExpandedChange = onExpandChange,
		modifier = modifier
			.padding(horizontal = 16.dp),
		colors = SearchBarDefaults.colors(
			containerColor = MaterialTheme.colorScheme.surface,
			dividerColor = Color.Transparent
		),
	){}
}