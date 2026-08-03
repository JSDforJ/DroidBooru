package dk.jsdfj.droidbooru.data.api

import android.util.Log
import dk.jsdfj.droidbooru.data.repositories.BooruApi
import dk.jsdfj.droidbooru.pages.SettingsViewModel
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.AndroidClientEngine
import io.ktor.client.engine.android.AndroidEngineConfig
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.flow.first

class GelbooruApiImpl(settingsViewModel: SettingsViewModel) : BooruApi(settingsViewModel) {
    private val client = HttpClient(AndroidClientEngine(AndroidEngineConfig()))

    override suspend fun getPosts(
        limit: Int?,
        pid: Int?,
        tags: String?,
        cid: Int?,
        id: Int?
    ): String? {
        val response = client.get(GelbooruApiEndpoints.POSTS.getURL(settingsViewModel.website.value, settingsViewModel.userPreferencesRepository.apiKeyFlow().first())) {
            url {
                if (limit != null) parameter("limit", limit.toString())
                if (pid != null) parameter("pid", pid.toString())
                if (tags != null) parameter("tags", tags)
                if (cid != null) parameter("cid", cid.toString())
                if (id != null) parameter("id", id.toString())
            }
        }
        if (response.status.value in 200..299) {
            return response.body()
        } else {
            Log.e(this::class.simpleName, "API request for total post count returned ${response.status.value} ${response.status.description}")
        }
        return null
    }
}

class GelbooruApiEndpoints(val endpoint: String) : IApiEndpoints {
    companion object {
        val POSTS = GelbooruApiEndpoints("post")
    }

    override fun getURL(website: String?, apiKey: String?): String = "$website/index.php?page=dapi&s=${this.endpoint}&q=index&json=1$apiKey"
}