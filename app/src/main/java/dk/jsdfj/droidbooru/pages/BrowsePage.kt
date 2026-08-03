package dk.jsdfj.droidbooru.pages

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dk.jsdfj.droidbooru.components.SearchField
import dk.jsdfj.droidbooru.data.repositories.BooruRepository
import dk.jsdfj.droidbooru.data.repositories.Post
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

data class UiState(val posts: List<Post> = emptyList())

class BrowsePageViewModel(
    private val repository: BooruRepository
) : ViewModel() {

    var searchText by mutableStateOf("")
    var currentSearchText by mutableStateOf(searchText)

    private var page = 0
    private var isUpdating = false
    var hasChanged by mutableStateOf(false)
    private var isDone = false

    private val seenIds = mutableSetOf<Int>()

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state

    fun updatePosts() {
        if (isDone || isUpdating) return
        isUpdating = true

        viewModelScope.launch {
            val limit = 10
            val current = _state.value.posts

            val newPosts = repository.searchPosts(
                page = page,
                tags = currentSearchText,
                limit = limit
            )?.posts
                ?.filter { it.id !in seenIds }
                ?: emptyList()

            if (newPosts.isEmpty()) {
                isDone = true
                isUpdating = false
                return@launch
            }

            seenIds.addAll(newPosts.map { it.id })
            page++

            _state.value = UiState(
                posts = current + newPosts // new list reference
            )

            isUpdating = false
        }
    }

    fun searchPosts() {
        currentSearchText = searchText
        page = 0
        isDone = false
        isUpdating = false
        seenIds.clear()
        _state.value = UiState(posts = emptyList()) // force UI update
        updatePosts()
    }
}

@Composable
fun BrowsePage(
    viewModel: BrowsePageViewModel,
    settingsViewModel: SettingsViewModel,
    listState: LazyListState = rememberLazyListState()
) {
    val uiState by viewModel.state.collectAsState()

    LaunchedEffect(listState) {
        snapshotFlow { listState.canScrollForward }.distinctUntilChanged()
            .collect { canScrollForward ->
                if (!canScrollForward) viewModel.updatePosts()
            }
    }

    Scaffold(
        topBar = {
            SearchField(
                viewModel,
                settingsViewModel,
                { viewModel.searchPosts() },
                Modifier.statusBarsPadding(),
                fillWidth = true
            )
        }
    ) { paddingValues ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxHeight()
        ) {
            items(uiState.posts, key = { it.id }) { post ->
                Row {
                    Text(post.id.toString(), modifier = Modifier.weight(1f))
                    Text(post.tags.joinToString(" "), modifier = Modifier.weight(1f))
                    Text(post.rating.name, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}