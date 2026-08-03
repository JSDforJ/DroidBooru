package dk.jsdfj.droidbooru.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dk.jsdfj.droidbooru.pages.BrowsePageViewModel
import dk.jsdfj.droidbooru.pages.SettingsViewModel

@Composable
fun SearchField(viewModel: BrowsePageViewModel, settingsViewModel: SettingsViewModel, onSearch: () -> Unit, modifier: Modifier = Modifier, fillWidth: Boolean = false) {
    val defaultSearch by settingsViewModel.defaultSearch.collectAsStateWithLifecycle()

    if (!viewModel.hasChanged) viewModel.searchText = defaultSearch

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround,
        modifier = modifier.fillMaxWidth(if (fillWidth) 1f else .9f)
    ) {
        Button(
            onClick = { },
            shape = SegmentedButtonDefaults.itemShape(if (fillWidth) 1 else 0, 3),
            contentPadding = if(!fillWidth) PaddingValues(5.dp, 4.dp, 2.dp, 4.dp) else PaddingValues(4.dp, 4.dp, 4.dp, 4.dp),
            modifier = Modifier
                .height(55.dp)
                .weight(.15f)
        ) {
            Icon(Icons.Default.DisplaySettings, "Filters")
        }
        TextField(
            if (viewModel.hasChanged) viewModel.searchText else defaultSearch,
            onValueChange = { viewModel.hasChanged = true; viewModel.searchText = it },
            singleLine = true,
            modifier = Modifier
                .height(55.dp)
                .weight(.85f)
        )
        Button(
            onClick = onSearch,
            shape = SegmentedButtonDefaults.itemShape(if (fillWidth) 1 else 2, 3),
            contentPadding = if(!fillWidth) PaddingValues(2.dp, 4.dp, 5.dp, 4.dp) else PaddingValues(4.dp, 4.dp, 4.dp, 4.dp),
            modifier = Modifier
                .height(55.dp)
                .weight(.15f)
        ) {
            Icon(Icons.Default.Search, "Search")
        }
    }
}