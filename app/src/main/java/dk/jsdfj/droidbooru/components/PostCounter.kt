package dk.jsdfj.droidbooru.components

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import dk.jsdfj.droidbooru.R
import dk.jsdfj.droidbooru.data.repositories.BooruRepository
import kotlinx.coroutines.launch

class PostCounterViewModel(
    private val repository: BooruRepository
) : ViewModel() {
    var countString by mutableStateOf("")
        private set

    fun updateTotalCount() {
        viewModelScope.launch {
            val count = repository.getTotalPostCount()
            countString = count.toString()
        }
    }
}

@Composable
fun PostCounter(
    booruRepository: BooruRepository
) {
    val viewModel = viewModel<PostCounterViewModel>(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return PostCounterViewModel(booruRepository) as T
            }
        }
    )
    LaunchedEffect(Unit) {
        viewModel.updateTotalCount()
    }
    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(start = 20.dp, end = 20.dp, bottom = 100.dp)
    ) {
        viewModel.countString.forEach {
            SinglePostCounterImage(it, Modifier.weight(1f))
        }
    }
}

@Composable
fun SinglePostCounterImage(digit: Char, modifier: Modifier) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data("https://gelbooru.com/counter/$digit.gif")
            .crossfade(true)
            .build(),
        placeholder = painterResource(R.drawable.ic_launcher_foreground),
        contentDescription = digit.toString(),
        contentScale = ContentScale.FillWidth,
        error = ColorPainter(Color.Red),
        filterQuality = FilterQuality.None,
        onError = {
            Log.e("AsyncImage", it.result.throwable.message ?: "error")
        },
        modifier = modifier.fillMaxHeight()
    )
}