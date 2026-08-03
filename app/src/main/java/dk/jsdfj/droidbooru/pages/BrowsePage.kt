package dk.jsdfj.droidbooru.pages

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dk.jsdfj.droidbooru.components.SearchField
import dk.jsdfj.droidbooru.data.repositories.BooruRepository
import dk.jsdfj.droidbooru.data.repositories.Post
import kotlinx.coroutines.launch

class BrowsePageViewModel(
    private val repository: BooruRepository
) : ViewModel() {
    var searchText by mutableStateOf("")

    var hasChanged by mutableStateOf(false)

    var currentSearchText by mutableStateOf(searchText)

    var page = 0

    var posts = mutableStateListOf<Post>()
        private set

    var seenIds = mutableListOf<Int>()

    var isDone by mutableStateOf(false)

    fun updatePosts() {
        if (isDone) return
        viewModelScope.launch {
            val limit = 10
            val newPosts = repository.searchPosts(page = page, tags = currentSearchText, limit = limit).posts.filter { it.id !in seenIds }
            posts.addAll(newPosts)
            seenIds.addAll(newPosts.map { it.id })
            page++
            if(newPosts.size < limit) isDone = true
        }
    }

    fun searchPosts() {
        currentSearchText = searchText
        page = 0
        posts.clear()
        seenIds.clear()
        isDone = false
        updatePosts()
    }
}

@Composable
fun BrowsePage(
    viewModel: BrowsePageViewModel,
    settingsViewModel: SettingsViewModel
) {
    Scaffold(
        topBar = {
            SearchField(viewModel, settingsViewModel, { viewModel.searchPosts() }, Modifier.statusBarsPadding(), fillWidth = true)
        }
    ) { paddingValues ->
        Text("test", modifier = Modifier.padding(paddingValues))
    }
}