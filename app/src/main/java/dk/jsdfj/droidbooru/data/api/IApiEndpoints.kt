package dk.jsdfj.droidbooru.data.api

interface IApiEndpoints {
    fun getURL(website: String?, apiKey: String?): String
}