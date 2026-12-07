package ml.docilealligator.infinityforreddit.repositories

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ml.docilealligator.infinityforreddit.R
import ml.docilealligator.infinityforreddit.apis.RedditAPIKt
import ml.docilealligator.infinityforreddit.error.ModMailCreateModMailError
import ml.docilealligator.infinityforreddit.moderation.modmail.Conversation
import ml.docilealligator.infinityforreddit.moderation.modmail.ModActionType
import ml.docilealligator.infinityforreddit.moderation.modmail.ModActionTypeDeserializer
import ml.docilealligator.infinityforreddit.result.APIError
import ml.docilealligator.infinityforreddit.result.APIResult
import ml.docilealligator.infinityforreddit.utils.APIUtils
import ml.docilealligator.infinityforreddit.utils.JSONUtils
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.create

class CreateModMailConversationRepository(
    val oauthRetrofit: Retrofit,
    val accessToken: String
) {
    suspend fun createModMailConversation(
        body: String,
        isAuthorHidden: Boolean,
        subreddit: String,
        subject: String,
        conversationTo: String
    ): APIResult<Conversation> {
        try {
            val response = oauthRetrofit.create<RedditAPIKt>().createModMailConversation(
                APIUtils.getOAuthHeader(accessToken),
                mutableMapOf<String, String>().apply {
                    put(APIUtils.BODY_KEY, body)
                    put(APIUtils.IS_AUTHOR_HIDDEN_KEY, isAuthorHidden.toString())
                    put(APIUtils.SRNAME_KEY, subreddit)
                    put(APIUtils.SUBJECT_KEY, subject)
                    put(APIUtils.TO_KEY, conversationTo)
                }
            )
            return if (response.isSuccessful) {
                response.body()?.let {
                    return withContext(Dispatchers.Default) {
                        val responseJson = JSONObject(it)

                        val gson = GsonBuilder()
                            .registerTypeAdapter(
                                ModActionType::class.java,
                                ModActionTypeDeserializer()
                            )
                            .create()

                        APIResult.Success(Conversation.parseConversation(
                            gson,
                            responseJson.getString(JSONUtils.CONVERSATION_KEY),
                            responseJson.getJSONObject(JSONUtils.MESSAGES_KEY),
                            if (responseJson.has(JSONUtils.MOD_ACTIONS_KEY)) responseJson.getJSONObject(JSONUtils.MOD_ACTIONS_KEY) else null
                        ))
                    }
                } ?: APIResult.Error(APIError.MessageRes(R.string.response_error))
            } else {
                response.errorBody()?.string()?.let {
                    val modMailCreateModMailError: ModMailCreateModMailError? = Gson().fromJson(it,
                        ModMailCreateModMailError::class.java)
                    modMailCreateModMailError?.let { error ->
                        APIResult.Error(APIError.Message(error.explanation ?: error.reason ?: "None"))
                    } ?: APIResult.Error(APIError.ResponseCode(response.code()))
                } ?: APIResult.Error(APIError.ResponseCode(response.code()))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            return APIResult.Error(APIError.Message(e.message ?: "Unknown"))
        }
    }
}