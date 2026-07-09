package dk.jsdfj.droidbooru.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import dk.jsdfj.droidbooru.AppDestinations
import dk.jsdfj.droidbooru.UpperViewModel
import dk.jsdfj.droidbooru.components.PostCounter
import dk.jsdfj.droidbooru.components.SearchField
import dk.jsdfj.droidbooru.data.repositories.BooruRepository

class HomePageViewModel(
    private val upperViewModel: UpperViewModel,
    private val browsePageViewModel: BrowsePageViewModel
) : ViewModel() {
    fun goToBrowse() {
        upperViewModel.currentDestination = AppDestinations.BROWSE
        browsePageViewModel.searchPosts()
    }
}

@Composable
fun HomePage(
    booruRepository: BooruRepository,
    browsePageViewModel: BrowsePageViewModel,
    upperViewModel: UpperViewModel,
    settingsViewModel: SettingsViewModel
) {
    val viewModel = viewModel<HomePageViewModel>(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return HomePageViewModel(upperViewModel, browsePageViewModel) as T
            }
        }
    )

    Column(
        verticalArrangement = Arrangement.SpaceAround,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(vertical = 150.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 25.dp)
        ) {
            Text(
                "Droid",
                color = Color.Blue,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Serif,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(),
                modifier = Modifier.weight(1f),
            )
            Text(
                "Booru",
                color = Color.Blue,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(),
                modifier = Modifier.weight(1.3f)
            )
        }
        SearchField(browsePageViewModel, settingsViewModel, { viewModel.goToBrowse() })
        PostCounter(booruRepository)
    }
}