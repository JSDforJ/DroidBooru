package dk.jsdfj.droidbooru.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

class AccountPageViewModel : ViewModel()

@Composable
fun AccountPage(
    settingsViewModel: SettingsViewModel
) {
    val accountPageViewModel = viewModel<AccountPageViewModel>()
    var currentDestination by rememberSaveable { mutableStateOf(AccountDestinations.ACCOUNT) }

    when (currentDestination) {
        AccountDestinations.ACCOUNT -> ActualAccountPage(goToSettings = { currentDestination = AccountDestinations.SETTINGS })
        AccountDestinations.SETTINGS -> SettingsPage(goToAccount = { currentDestination = AccountDestinations.ACCOUNT }, settingsViewModel)
    }
}

@Composable
fun ActualAccountPage(
    goToSettings: () -> Unit
) {
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier.statusBarsPadding().fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = goToSettings,
                    modifier = Modifier.size(75.dp).padding(10.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.Settings, "Settings", modifier = Modifier.size(30.dp))
                }
            }
        },
    ) { paddingValues ->
        Text("test", modifier = Modifier.padding(paddingValues))
    }
}

enum class AccountDestinations {
    ACCOUNT,
    SETTINGS,
}