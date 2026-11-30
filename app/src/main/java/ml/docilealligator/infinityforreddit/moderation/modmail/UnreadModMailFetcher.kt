package ml.docilealligator.infinityforreddit.moderation.modmail

import kotlinx.coroutines.runBlocking
import ml.docilealligator.infinityforreddit.apis.RedditAPIKt
import ml.docilealligator.infinityforreddit.result.APIError
import ml.docilealligator.infinityforreddit.result.APIResult
import ml.docilealligator.infinityforreddit.utils.APIUtils
import retrofit2.Retrofit
import java.io.IOException

@Throws(IOException::class)
fun fetchUnreadModMailForNotification(
    oauthRetrofit: Retrofit,
    accessToken: String,
): APIResult<List<Conversation>> {
    val response = oauthRetrofit.create(RedditAPIKt::class.java)
        .getUnreadModMailForNotification(
            APIUtils.getOAuthHeader(accessToken)
        ).execute()

    if (response.isSuccessful) {
        return response.body()?.let { body ->
            val conversationIds = mutableSetOf<String>()

            val conversations: MutableList<Conversation>? = runBlocking {
                parseConversations(body)
            }
            APIResult.Success(conversations?.let {
                it.filter { conversation ->
                    conversation.id?.let { id ->
                        conversationIds.add(id)
                    } ?: false
                }
            } ?: emptyList())
        } ?: APIResult.Error(APIError.ResponseCode(response.code()))
    }

    return APIResult.Error(APIError.ResponseCode(response.code()))
}