package ml.docilealligator.infinityforreddit.repositories

import ml.docilealligator.infinityforreddit.error.LoginRequiredError
import ml.docilealligator.infinityforreddit.moderation.modmail.Conversation
import ml.docilealligator.infinityforreddit.moderation.modmail.ModMailUser
import ml.docilealligator.infinityforreddit.viewmodels.ModConversationAction
import ml.docilealligator.infinityforreddit.viewmodels.ModUserAction
import retrofit2.Retrofit

class ModMailSingleConversationRepository(
    private val oauthRetrofit: Retrofit,
    private var accessToken: String?
) {
    suspend fun fetchConversation(conversationId: String): Pair<Conversation, ModMailUser?> {
        val accessToken = accessToken ?: throw LoginRequiredError()
        return Conversation.fetchConversation(
            oauthRetrofit, accessToken, conversationId
        )
    }

    suspend fun refreshMessagesInConversation(conversation: Conversation): Pair<Conversation, ModMailUser?>? {
        val accessToken = accessToken ?: throw LoginRequiredError()
        return conversation.id?.let { id ->
            Conversation.fetchConversation(
                oauthRetrofit, accessToken, id
            )
        }
    }

    suspend fun sendMessage(conversation: Conversation, content: String, isAuthorHidden: Boolean, isInternal: Boolean) {
        val accessToken = accessToken ?: throw LoginRequiredError()
        conversation.id?.let { id ->
            Conversation.reply(
                oauthRetrofit, accessToken, id, content, isAuthorHidden, isInternal
            )
        }
    }

    suspend fun executeModConversationAction(
        conversation: Conversation,
        modConversationAction: ModConversationAction,
    ) {
        val accessToken = accessToken ?: throw LoginRequiredError()
        conversation.id?.let { id ->
            Conversation.executeAction(
                oauthRetrofit, accessToken, id, modConversationAction
            )
        }
    }

    suspend fun executeUserAction(
        conversation: Conversation,
        modUserAction: ModUserAction
    ): Pair<Conversation?, ModMailUser?>? {
        val accessToken = accessToken ?: throw LoginRequiredError()
        return conversation.id?.let { id ->
            Conversation.executeUserAction(
                oauthRetrofit, accessToken, id, modUserAction
            )
        }
    }

    fun setAccessToken(accessToken: String) {
        this.accessToken = accessToken
    }
}