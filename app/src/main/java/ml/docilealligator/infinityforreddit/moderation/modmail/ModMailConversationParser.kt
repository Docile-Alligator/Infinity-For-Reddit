package ml.docilealligator.infinityforreddit.moderation.modmail

import androidx.annotation.WorkerThread
import com.google.gson.GsonBuilder
import ml.docilealligator.infinityforreddit.utils.JSONUtils
import org.json.JSONObject

@WorkerThread
fun parseConversations(response: String): MutableList<Conversation>? {
    val json = JSONObject(response)
    val conversationIdsArray = json.getJSONArray(JSONUtils.CONVERSATION_IDS_KEY)
    return if (conversationIdsArray.length() == 0) {
        null
    } else {
        val gson = GsonBuilder()
            .registerTypeAdapter(
                ModActionType::class.java,
                ModActionTypeDeserializer()
            )
            .create()
        val conversations: MutableList<Conversation> = mutableListOf()

        for (i in 0 until conversationIdsArray.length()) {
            val conversationId = conversationIdsArray.getString(i)
            try {
                conversations.add(
                    Conversation.parseConversation(
                        gson,
                        json.getJSONObject(JSONUtils.CONVERSATIONS_KEY)
                            .getString(conversationId),
                        json.getJSONObject(JSONUtils.MESSAGES_KEY),
                        if (json.has(JSONUtils.MOD_ACTIONS_KEY)) json.getJSONObject(
                            JSONUtils.MOD_ACTIONS_KEY
                        ) else null
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        conversations
    }
}