package ml.docilealligator.infinityforreddit.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ml.docilealligator.infinityforreddit.database.RedditDataRoomDatabase
import ml.docilealligator.infinityforreddit.repositories.CreateModMailConversationRepository
import retrofit2.Retrofit

class CreateModMailConversationViewModel(
    private val redditRoomDatabase: RedditDataRoomDatabase,
    private val oauthRetrofit: Retrofit,
    private var accessToken: String?,
    private val repository: CreateModMailConversationRepository
) : ViewModel() {
    @Suppress("UNCHECKED_CAST")
    class Factory(
        private val redditRoomDatabase: RedditDataRoomDatabase,
        private val oauthRetrofit: Retrofit,
        private val accessToken: String?,
        private val repository: CreateModMailConversationRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CreateModMailConversationViewModel(redditRoomDatabase, oauthRetrofit, accessToken, repository) as T
        }
    }
}