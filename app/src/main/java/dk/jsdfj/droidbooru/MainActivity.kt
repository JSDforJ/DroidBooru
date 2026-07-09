package dk.jsdfj.droidbooru

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import dk.jsdfj.droidbooru.data.api.GelbooruApiImpl
import dk.jsdfj.droidbooru.data.repositories.BooruDataSource
import dk.jsdfj.droidbooru.data.repositories.BooruRepository
import dk.jsdfj.droidbooru.data.repositories.UserPreferencesRepository
import dk.jsdfj.droidbooru.pages.AccountPage
import dk.jsdfj.droidbooru.pages.BrowsePage
import dk.jsdfj.droidbooru.pages.BrowsePageViewModel
import dk.jsdfj.droidbooru.pages.HomePage
import dk.jsdfj.droidbooru.pages.ImagePage
import dk.jsdfj.droidbooru.pages.SettingsViewModel
import dk.jsdfj.droidbooru.ui.theme.DroidBooruTheme
import kotlinx.coroutines.Dispatchers

class UpperViewModel : ViewModel() {
    var currentDestination by mutableStateOf(AppDestinations.HOME)
}

// At the top level of your kotlin file:
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val upperViewModel by viewModels<UpperViewModel>()
        val settingsViewModel by viewModels<SettingsViewModel>(
            factoryProducer = {
                object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return SettingsViewModel(UserPreferencesRepository(this@MainActivity.dataStore)) as T
                    }
                }
            }
        )
        val booruRepository = BooruRepository(BooruDataSource(GelbooruApiImpl(settingsViewModel), Dispatchers.IO))
        val browsePageViewModel by viewModels<BrowsePageViewModel>(
            factoryProducer = {
                object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return BrowsePageViewModel(booruRepository) as T
                    }
                }
            }
        )

        enableEdgeToEdge()
        setContent {
            DroidBooruTheme {
                NavigationSuiteScaffold(
                    navigationSuiteItems = {
                        AppDestinations.entries.forEach {
                            item(
                                icon = {
                                    Icon(
                                        it.icon,
                                        contentDescription = stringResource(it.contentDescription)
                                    )
                                },
                                label = { Text(stringResource(it.label)) },
                                selected = it == upperViewModel.currentDestination,
                                onClick = { upperViewModel.currentDestination = it }
                            )
                        }
                    }
                ) {
                    when (upperViewModel.currentDestination) {
                        AppDestinations.HOME -> HomePage(booruRepository, browsePageViewModel, upperViewModel, settingsViewModel)
                        AppDestinations.BROWSE -> BrowsePage(browsePageViewModel, settingsViewModel)
                        AppDestinations.IMAGE -> ImagePage()
                        AppDestinations.ACCOUNT -> AccountPage(settingsViewModel)
                    }
                }
            }
        }
    }
}

enum class AppDestinations(
    @param:StringRes val label: Int,
    val icon: ImageVector,
    @param:StringRes val contentDescription: Int
) {
    HOME(R.string.home, Icons.Default.Home, R.string.home),
    BROWSE(R.string.browse, Icons.Default.Search, R.string.browse),
    IMAGE(R.string.image, Icons.Default.Photo, R.string.image),
    ACCOUNT(R.string.account, Icons.Default.AccountCircle, R.string.account),
}