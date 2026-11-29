package ml.docilealligator.infinityforreddit.moderation.modmail

import androidx.annotation.WorkerThread
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ml.docilealligator.infinityforreddit.apis.RedditAPIKt
import ml.docilealligator.infinityforreddit.result.AppResult
import ml.docilealligator.infinityforreddit.subreddit.ParseSubredditData
import ml.docilealligator.infinityforreddit.subreddit.ParseSubredditData.parseSubredditListingDataSync
import ml.docilealligator.infinityforreddit.subreddit.SubredditData
import ml.docilealligator.infinityforreddit.utils.APIUtils
import ml.docilealligator.infinityforreddit.utils.JSONUtils
import org.json.JSONObject
import retrofit2.Retrofit

suspend fun fetchModMailSubreddits(
    oauthRetrofit: Retrofit,
    accessToken: String
): AppResult<List<ModMailSubreddit>, String> {
    try {
        val response = oauthRetrofit.create(RedditAPIKt::class.java).getModMailSubreddits(APIUtils.getOAuthHeader(accessToken))
        return if (response.isSuccessful) {
            withContext(Dispatchers.Default) {
                val gson = Gson()
                val jsonObject = gson.fromJson(response.body(), JsonObject::class.java)
                val subreddits = jsonObject.getAsJsonObject(JSONUtils.SUBREDDITS_KEY)

                val type = object : TypeToken<ModMailSubreddit>() {}.type

                AppResult.Success(subreddits.entrySet().map { entry ->
                    gson.fromJson(entry.value, type)
                })
            }
        } else {
            AppResult.Error(response.errorBody()?.string() ?: "Response error")
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        e.printStackTrace()
        return AppResult.Error(e.message ?: "Unknown reason")
    }
}