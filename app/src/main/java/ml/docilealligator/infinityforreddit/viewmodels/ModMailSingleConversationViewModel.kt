package ml.docilealligator.infinityforreddit.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ml.docilealligator.infinityforreddit.database.RedditDataRoomDatabase
import ml.docilealligator.infinityforreddit.moderation.modmail.Conversation
import ml.docilealligator.infinityforreddit.moderation.modmail.ModMailUser
import ml.docilealligator.infinityforreddit.repositories.ModMailSingleConversationRepository
import ml.docilealligator.infinityforreddit.result.AppResult
import ml.docilealligator.infinityforreddit.state.DataLoadState
import ml.docilealligator.infinityforreddit.user.UserData
import ml.docilealligator.infinityforreddit.user.fetchUserData
import retrofit2.Retrofit

class ModMailSingleConversationViewModel(
    private val redditRoomDatabase: RedditDataRoomDatabase,
    private val oauthRetrofit: Retrofit,
    private val accessToken: String,
    private val repository: ModMailSingleConversationRepository
) : ViewModel() {
    private val _conversations = MutableStateFlow<List<Conversation>?>(null)
    val conversations = _conversations.asStateFlow()

    private val _loadState: MutableStateFlow<DataLoadState<Unit>> = MutableStateFlow(DataLoadState.Idle)
    val loadState = _loadState.asStateFlow()

    private val _isRefreshingConversations: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isRefreshingConversations = _isRefreshingConversations.asStateFlow()

    private var _conversationMessagesDataLoadState = MutableStateFlow<DataLoadState<Unit>>(DataLoadState.Idle)
    val conversationMessagesDataLoadState = _conversationMessagesDataLoadState.asStateFlow()

    private val _userData = MutableStateFlow<UserData?>(null)
    val userData = _userData.asStateFlow()

    private val _modMailUser = MutableStateFlow<ModMailUser?>(null)
    val modMailUser = _modMailUser.asStateFlow()

    private var conversationIds = mutableSetOf<String>()

    suspend fun refreshMessagesInConversation(conversation: Conversation) {
        if (_conversationMessagesDataLoadState.value !is DataLoadState.Loading) {
            _conversationMessagesDataLoadState.value = DataLoadState.Loading
        }

        try {
            val pair = repository.refreshMessagesInConversation(conversation)

            pair?.first?.let {
                updateConversation(conversation, it)
            }

            pair?.second?.let {
                _modMailUser.value = it
            }

            _conversationMessagesDataLoadState.value = DataLoadState.Success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            _conversationMessagesDataLoadState.value = DataLoadState.Error(e.message ?: "Error refreshing the conversation")

            if (e is kotlin.coroutines.cancellation.CancellationException) {
                throw e
            }
        }
    }

    fun updateConversation(
        conversation: Conversation,
        updatedConversation: Conversation,
        updateAuthors: Boolean = true
    ) {
        conversation.apply {
            if (updatedConversation.id == id) {
                isAuto = updatedConversation.isAuto
                participant = updatedConversation.participant
                objIds = updatedConversation.objIds
                isRepliable = updatedConversation.isRepliable
                lastUserUpdate = updatedConversation.lastUserUpdate
                isInternal = updatedConversation.isInternal
                lastModUpdate = updatedConversation.lastModUpdate
                if (updateAuthors) {
                    authors = updatedConversation.authors
                }
                lastUpdated = updatedConversation.lastUpdated
                legacyFirstMessageId = updatedConversation.legacyFirstMessageId
                this.state = updatedConversation.state
                conversationType = updatedConversation.conversationType
                lastUnread = updatedConversation.lastUnread
                owner = updatedConversation.owner
                subject = updatedConversation.subject
                isHighlighted = updatedConversation.isHighlighted
                numMessages = updatedConversation.numMessages
                modMailItems = updatedConversation.modMailItems
                isUpdated = true
            }
        }
    }

    suspend fun sendMessage(
        conversation: Conversation,
        content: String,
        isAuthorHidden: Boolean,
        isInternal: Boolean
    ) {
        repository.sendMessage(conversation, content, isAuthorHidden, isInternal)
    }

    suspend fun executeModConversationAction(
        conversation: Conversation,
        modConversationAction: ModConversationAction,
        shouldUpdateState: Boolean = false
    ) {
        try {
            repository.executeModConversationAction(conversation, modConversationAction)

            if (shouldUpdateState) {
                _conversations.update { items ->
                    items?.map {
                        if (it.id == conversation.id) {
                            when (modConversationAction) {
                                ModConversationAction.ARCHIVE -> it.copy(isArchived = !it.isArchived)
                                ModConversationAction.UNARCHIVE -> it.copy(isArchived = !it.isArchived)
                                ModConversationAction.HIGHLIGHT -> it.copy(isHighlighted = it.isHighlighted?.let { !it })
                                ModConversationAction.UNHIGHLIGHT -> it.copy(isHighlighted = it.isHighlighted?.let { !it })
                                ModConversationAction.READ -> it.copy(isRead = !it.isRead)
                                ModConversationAction.UNREAD -> it.copy(isRead = !it.isRead)
                            }
                        } else {
                            it
                        }
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {

        }
    }

    fun readConversation(
        conversation: Conversation,
        shouldUpdateState: Boolean = false
    ) {
        viewModelScope.launch {
            try {
                executeModConversationAction(conversation, ModConversationAction.READ, shouldUpdateState)
                if (!shouldUpdateState) {
                    conversation.isRead = true
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Return true if modMailUser is updated
    suspend fun executeUserAction(
        conversation: Conversation,
        modUserAction: ModUserAction
    ): Boolean {
        val pair = repository.executeUserAction(conversation, modUserAction)
        pair?.first?.let {
            updateConversation(conversation, it, false)
        }

        pair?.second?.let {
            _modMailUser.value = it

            return true
        }

        return false
    }

    fun loadUserData(userName: String) {
        if (_userData.value != null) {
            return
        }

        viewModelScope.launch {
            when (val result = fetchUserData(redditRoomDatabase, oauthRetrofit, accessToken, userName)) {
                is AppResult.Success<UserData> -> _userData.value = result.data
                is AppResult.Error<*> -> {}
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    class Factory(
        private val redditRoomDatabase: RedditDataRoomDatabase,
        private val oauthRetrofit: Retrofit,
        private val accessToken: String,
        private val repository: ModMailSingleConversationRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ModMailSingleConversationViewModel(redditRoomDatabase, oauthRetrofit, accessToken, repository) as T
        }
    }
}