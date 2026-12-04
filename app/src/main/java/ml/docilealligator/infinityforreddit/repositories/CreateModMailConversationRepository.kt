package ml.docilealligator.infinityforreddit.repositories

import retrofit2.Retrofit

class CreateModMailConversationRepository(
    val oauthRetrofit: Retrofit,
    val accessToken: String
) {
}