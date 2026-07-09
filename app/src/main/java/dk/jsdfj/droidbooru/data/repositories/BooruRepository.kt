package dk.jsdfj.droidbooru.data.repositories

import dk.jsdfj.droidbooru.data.BooruRating

class BooruRepository(
    private val booruDataSource: BooruDataSource
) {
    suspend fun getTotalPostCount(): Int {
        return booruDataSource.getPosts(1, null, null, null, null)?.count ?: 0
    }

    suspend fun searchPosts(limit: Int = 100, page: Int = 0, tags: String = ""): Posts {
        return booruDataSource.getPosts(limit, page, tags, null, null)!!
    }
}

data class Posts(val limit: Int, val offset: Int, val count: Int, val posts: List<Post>)

data class Post(val id: Int, val rating: BooruRating, val tags: List<String>)