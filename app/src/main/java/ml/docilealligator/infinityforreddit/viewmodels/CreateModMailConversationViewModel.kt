package ml.docilealligator.infinityforreddit.viewmodels

import androidx.compose.runtime.MutableState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ml.docilealligator.infinityforreddit.apis.RedditAPIKt
import ml.docilealligator.infinityforreddit.database.RedditDataRoomDatabase
import ml.docilealligator.infinityforreddit.repositories.CreateModMailConversationRepository
import ml.docilealligator.infinityforreddit.utils.APIUtils
import retrofit2.Retrofit
import retrofit2.create

class CreateModMailConversationViewModel(
    private val redditRoomDatabase: RedditDataRoomDatabase,
    private val oauthRetrofit: Retrofit,
    private var accessToken: String,
    private val repository: CreateModMailConversationRepository
) : ViewModel() {
    private val _subreddit = MutableStateFlow("")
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

    fun createModMailConversation() {
        viewModelScope.launch {
            try {
                val response = oauthRetrofit.create<RedditAPIKt>().createModMailConversation(
                    APIUtils.getOAuthHeader(accessToken),
                    mutableMapOf<String, String>().apply {
                        put(APIUtils.BODY_KEY, _body.value)
                        put(APIUtils.IS_AUTHOR_HIDDEN_KEY, _isAuthorHidden.value.toString())
                        put(APIUtils.SR_NAME_KEY, _subreddit.value)
                        put(APIUtils.SUBJECT_KEY, _subject.value)
                        put(APIUtils.TO_KEY, _conversationTo.value)
                    }
                )
                if (response.isSuccessful) {

                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun setSubreddit(subreddit: String) {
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
            return CreateModMailConversationViewModel(redditRoomDatabase, oauthRetrofit, accessToken, repository) as T
        }
    }
}

enum class ConversationType(val title: String) {
    USER("User"),
    SUBREDDIT("Subreddit"),
    INTERNAL("Internal Mod Discussion")
}