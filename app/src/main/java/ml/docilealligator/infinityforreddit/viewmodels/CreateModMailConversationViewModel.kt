package ml.docilealligator.infinityforreddit.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ml.docilealligator.infinityforreddit.R
import ml.docilealligator.infinityforreddit.database.RedditDataRoomDatabase
import ml.docilealligator.infinityforreddit.moderation.modmail.Conversation
import ml.docilealligator.infinityforreddit.moderation.modmail.ModMailSubreddit
import ml.docilealligator.infinityforreddit.moderation.modmail.fetchModMailSubreddits
import ml.docilealligator.infinityforreddit.repositories.CreateModMailConversationRepository
import ml.docilealligator.infinityforreddit.error.APIError
import ml.docilealligator.infinityforreddit.error.AppError
import ml.docilealligator.infinityforreddit.result.APIResult
import ml.docilealligator.infinityforreddit.result.AppResult
import ml.docilealligator.infinityforreddit.state.ActionState
import retrofit2.Retrofit

class CreateModMailConversationViewModel(
    private val redditRoomDatabase: RedditDataRoomDatabase,
    private val oauthRetrofit: Retrofit,
    private var accessToken: String,
    private val repository: CreateModMailConversationRepository
) : ViewModel() {
    private val _subreddit = MutableStateFlow<ModMailSubreddit?>(null)
    val subreddit = _subreddit.asStateFlow()

    private val _conversationTo = MutableStateFlow("")
    val conversationTo = _conversationTo.asStateFlow()

    private val _subject = MutableStateFlow("")
    val subject = _subject.asStateFlow()

    private val _body = MutableStateFlow("")
    val body = _body.asStateFlow()

    private val _isAuthorHidden = MutableStateFlow(false)
    val isAuthorHidden = _isAuthorHidden.asStateFlow()

    private val _conversationType = MutableStateFlow(ConversationType.USER)
    val conversationType = _conversationType.asStateFlow()

    private val _isLoadingModeratedSubreddits = MutableStateFlow(false)
    val isLoadingModeratedSubreddits = _isLoadingModeratedSubreddits.asStateFlow()

    private val _moderatedSubreddits = MutableStateFlow<List<ModMailSubreddit>?>(null)
    val moderatedSubreddits = _moderatedSubreddits.asStateFlow()

    /*private val _createdConversation = MutableStateFlow<Conversation?>(null)
    val createdConversation = _createdConversation.asStateFlow()

    private val _creationError = MutableStateFlow<String?>(null)
    val creationError = _creationError.asStateFlow()*/

    private val _creationState = MutableStateFlow<ActionState<Conversation>>(ActionState.Idle)
    val creationState = _creationState.asStateFlow()

    fun createModMailConversation() {
        _subreddit.value?.name?.let {
            _creationState.value = ActionState.Running

            val conversationTo = if (_conversationType.value == ConversationType.SUBREDDIT && !_conversationTo.value.startsWith("r/")) {
                "r/${_conversationTo.value}"
            } else {
                _conversationTo.value
            }
            viewModelScope.launch {
                when (val result = repository.createModMailConversation(
                    _body.value,
                    _isAuthorHidden.value,
                    it,
                    _subject.value,
                    conversationTo
                )) {
                    is APIResult.Success<Conversation> -> {
                        _creationState.value = ActionState.Success(result.data)
                    }
                    is APIResult.Error -> {
                        _creationState.value = ActionState.Error(when (result.error) {
                            is APIError.Message -> AppError.Message(result.error.message)
                            is APIError.MessageRes -> AppError.MessageRes(result.error.resId)
                            is APIError.ResponseCode -> AppError.ResponseCode(result.error.code)
                        })
                    }
                }
            }
        } ?: run {
            _creationState.value = ActionState.Error(AppError.MessageRes(R.string.select_a_subreddit))
        }
    }

    fun loadModeratedSubreddits() {
        if (!_isLoadingModeratedSubreddits.value) {
            viewModelScope.launch {
                _isLoadingModeratedSubreddits.value = true

                try {
                    when (
                        val result = fetchModMailSubreddits(oauthRetrofit, accessToken)
                    ) {
                        is AppResult.Success<List<ModMailSubreddit>> -> {
                            _moderatedSubreddits.value = result.data
                        }

                        is AppResult.Error<*> -> {

                        }
                    }

                    _isLoadingModeratedSubreddits.value = false
                } catch (e: CancellationException) {
                    _isLoadingModeratedSubreddits.value = false
                    throw e
                }
            }
        }
    }

    fun setSubreddit(subreddit: ModMailSubreddit) {
        _subreddit.value = subreddit
    }

    fun setConversationTo(conversationTo: String) {
        _conversationTo.value = conversationTo
    }

    fun setSubject(subject: String) {
        _subject.value = subject
    }

    fun setBody(body: String) {
        _body.value = body
    }

    fun setIsAuthorHidden(isAuthorHidden: Boolean) {
        _isAuthorHidden.value = isAuthorHidden
    }

    fun setConversationType(conversationType: ConversationType) {
        _conversationType.value = conversationType
    }

    @Suppress("UNCHECKED_CAST")
    class Factory(
        private val redditRoomDatabase: RedditDataRoomDatabase,
        private val oauthRetrofit: Retrofit,
        private val accessToken: String,
        private val repository: CreateModMailConversationRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CreateModMailConversationViewModel(
                redditRoomDatabase, oauthRetrofit, accessToken, repository
            ) as T
        }
    }
}

enum class ConversationType(val title: String) {
    USER("User"),
    SUBREDDIT("Subreddit"),
    INTERNAL("Internal Mod Discussion")
}