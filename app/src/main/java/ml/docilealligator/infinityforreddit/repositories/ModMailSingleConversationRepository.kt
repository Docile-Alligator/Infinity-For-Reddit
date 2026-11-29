package ml.docilealligator.infinityforreddit.repositories

import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import ml.docilealligator.infinityforreddit.moderation.modmail.Conversation
import ml.docilealligator.infinityforreddit.moderation.modmail.ModMailUser
import ml.docilealligator.infinityforreddit.state.DataLoadState
import ml.docilealligator.infinityforreddit.viewmodels.ModConversationAction
import ml.docilealligator.infinityforreddit.viewmodels.ModUserAction
import retrofit2.Retrofit
import kotlin.coroutines.cancellation.CancellationException

class ModMailSingleConversationRepository(
    private val oauthRetrofit: Retrofit,
    private val accessToken: String
) {
    suspend fun refreshMessagesInConversation(conversation: Conversation): Pair<Conversation, ModMailUser?>? {
        conversation.id?.let { id ->
            return Conversation.fetchConversation(
                oauthRetrofit, accessToken, id
            )
        }

        return null
    }

    suspend fun sendMessage(conversation: Conversation, content: String, isAuthorHidden: Boolean, isInternal: Boolean) {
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
        conversation.id?.let { id ->
            return Conversation.executeUserAction(
                oauthRetrofit, accessToken, id, modUserAction
            )
        }

        return null
    }
}