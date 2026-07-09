package dk.jsdfj.droidbooru.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dk.jsdfj.droidbooru.data.repositories.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


class SettingsViewModel(
    val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {
    val apiKey: StateFlow<String> = userPreferencesRepository.apiKeyFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferencesRepository.API_KEY_DEFAULT
        )

    fun setApiKey(newValue: String) {
        viewModelScope.launch {
            userPreferencesRepository.setApiKey(newValue)
        }
    }

    val website: StateFlow<String> = userPreferencesRepository.websiteFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferencesRepository.WEBSITE_DEFAULT
        )

    fun setWebsite(newValue: String) {
        viewModelScope.launch {
            userPreferencesRepository.setWebsite(newValue)
        }
    }

    val defaultSearch: StateFlow<String> = userPreferencesRepository.defaultSearchFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferencesRepository.DEFAULT_SEARCH_DEFAULT
        )

    fun setDefaultSearch(newValue: String) {
        viewModelScope.launch {
            userPreferencesRepository.setDefaultSearch(newValue)
        }
    }
}

@Composable
fun StringOption(title: String, description: String, value: String, defaultValue: () -> String, changeLocal: (String) -> Unit, changeGlobal: (String) -> Unit) {
    Column(
        modifier = Modifier.padding(0.dp, 0.dp, 0.dp, 20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(0.dp, 0.dp, 0.dp, 10.dp)
        ) {
            Text(
                title,
                fontSize = TextUnit(22f, TextUnitType.Sp)
            )
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        changeLocal.invoke(defaultValue.invoke())
                        changeGlobal.invoke(defaultValue.invoke())
                    },
                    modifier = Modifier.size(45.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.Restore, "Reset", modifier = Modifier.size(30.dp))
                }
            }
        }
        TextField(
            value,
            onValueChange = {
                val thing = it.replace("\n", "").replace("\r", "")
                changeLocal.invoke(thing)
                changeGlobal.invoke(thing)
            },
            singleLine = false,
            placeholder = { Text(description) },
            maxLines = 5,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun SettingsPage(
    goToAccount: () -> Unit,
    settingsViewModel: SettingsViewModel
) {
    var apiKey by remember { mutableStateOf(settingsViewModel.apiKey.value) }
    var website by remember { mutableStateOf(settingsViewModel.website.value) }
    var defaultSearch by remember { mutableStateOf(settingsViewModel.defaultSearch.value) }

    val apiKeyFlow by settingsViewModel.apiKey.collectAsStateWithLifecycle()
    LaunchedEffect(apiKeyFlow) {
        apiKey = apiKeyFlow
    }
    val websiteFlow by settingsViewModel.website.collectAsStateWithLifecycle()
    LaunchedEffect(websiteFlow) {
        website = websiteFlow
    }
    val defaultSearchFlow by settingsViewModel.defaultSearch.collectAsStateWithLifecycle()
    LaunchedEffect(defaultSearchFlow) {
        defaultSearch = defaultSearchFlow
    }


    Scaffold(
        topBar = { SettingsTopBar(goToAccount) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(20.dp, 0.dp)
                .padding(paddingValues)
                .fillMaxWidth(),
        ) {
            StringOption("API Key", "The API key for your Booru website", apiKey, { UserPreferencesRepository.API_KEY_DEFAULT }, { apiKey = it }, { settingsViewModel.setApiKey(it) })
            StringOption("Website", "The root URL of your Booru website", website, { UserPreferencesRepository.WEBSITE_DEFAULT }, { website = it }, { settingsViewModel.setWebsite(it) })
            StringOption("Default Search", "The default search when you boot the app", defaultSearch, { UserPreferencesRepository.DEFAULT_SEARCH_DEFAULT }, { defaultSearch = it }, { settingsViewModel.setDefaultSearch(it) })
        }
    }
}

@Composable
fun SettingsTopBar(
    goToAccount: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = goToAccount,
                modifier = Modifier
                    .size(60.dp)
                    .padding(5.dp),
                contentPadding = PaddingValues(0.dp),
                colors = ButtonColors(
                    Color.Transparent,
                    Color.LightGray,
                    Color.Transparent,
                    Color.LightGray
                )
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    "Return",
                    modifier = Modifier.size(30.dp)
                )
            }
            Text(
                "Settings",
                fontSize = TextUnit(22f, TextUnitType.Sp)
            )
        }
        HorizontalDivider(modifier = Modifier.padding(0.dp, 0.dp, 0.dp, 25.dp))
    }
}