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
        return accessToken?.let { accessToken ->
            Conversation.fetchConversation(
                oauthRetrofit, accessToken, conversationId
            )
        } ?: run {
            throw LoginRequiredError()
        }
    }

    suspend fun refreshMessagesInConversation(conversation: Conversation): Pair<Conversation, ModMailUser?>? {
        return accessToken?.let { accessToken ->
            conversation.id?.let { id ->
                Conversation.fetchConversation(
                    oauthRetrofit, accessToken, id
                )
            }
        }
    }

    suspend fun sendMessage(conversation: Conversation, content: String, isAuthorHidden: Boolean, isInternal: Boolean) {
        accessToken?.let { accessToken ->
            conversation.id?.let { id ->
                Conversation.reply(
                    oauthRetrofit, accessToken, id, content, isAuthorHidden, isInternal
                )
            }
        } ?: run {
            throw LoginRequiredError()
        }

    }

    suspend fun executeModConversationAction(
        conversation: Conversation,
        modConversationAction: ModConversationAction,
    ) {
        accessToken?.let { accessToken ->
            conversation.id?.let { id ->
                Conversation.executeAction(
                    oauthRetrofit, accessToken, id, modConversationAction
                )
            }
        } ?: run {
            throw LoginRequiredError()
        }
    }

    suspend fun executeUserAction(
        conversation: Conversation,
        modUserAction: ModUserAction
    ): Pair<Conversation?, ModMailUser?>? {
        return accessToken?.let { accessToken ->
            conversation.id?.let { id ->
                Conversation.executeUserAction(
                    oauthRetrofit, accessToken, id, modUserAction
                )
            }
        }
    }

    fun setAccessToken(accessToken: String) {
        this.accessToken = accessToken
    }
}