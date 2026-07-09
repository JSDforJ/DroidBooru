package dk.jsdfj.droidbooru.data.repositories

import android.util.Log
import dk.jsdfj.droidbooru.data.BooruRating
import dk.jsdfj.droidbooru.pages.SettingsViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

class BooruDataSource(
    private val booruApi: BooruApi,
    private val ioDispatcher: CoroutineDispatcher
) {
    suspend fun getPosts(limit: Int?, pid: Int?, tags: String?, cid: Int?, id: Int?): Posts? =
        withContext(ioDispatcher) {
            val data = booruApi.getPosts(limit, pid, tags, cid, id)?: return@withContext null

            try {
                val jObj = JSONObject(data)
                val attributes = jObj.getJSONObject("@attributes")

                val posts = ArrayList<Post>()

                var i = 0
                while (i < jObj.getJSONArray("post").length()) {
                    val post = jObj.getJSONArray("post").getJSONObject(i)

                    posts.add(Post(
                        post.getInt("id"),
                        BooruRating.valueOf(post.getString("rating").uppercase()),
                        post.getString("tags").split(" ")
                    ))

                    i++
                }

                return@withContext Posts(
                    attributes.getInt("limit"),
                    attributes.getInt("offset"),
                    attributes.getInt("count"),
                    posts
                )
            } catch (ex: JSONException) {
                Log.w("Booru Post getter", "unexpected JSON exception", ex)
            }

            return@withContext null
        }
    suspend fun getPosts(limit: Int?, pid: Int?, tags: List<String>, cid: Int?, id: Int?): Posts? = getPosts(limit, pid, tags.joinToString(" "), cid, id)
}

abstract class BooruApi(protected val settingsViewModel: SettingsViewModel) {
    abstract suspend fun getPosts(limit: Int? = null, pid: Int? = null, tags: String? = null, cid: Int? = null, id: Int? = null): String?
    suspend fun getPosts(limit: Int? = null, pid: Int? = null, tags: List<String>, cid: Int? = null, id: Int? = null): String? = getPosts(limit, pid,
        tags.joinToString(" "), cid, id)
}