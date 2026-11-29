package ml.docilealligator.infinityforreddit.moderation.modmail

import com.google.gson.annotations.SerializedName

data class ModMailSubreddit(
    @SerializedName("communityIcon")
    val communityIcon: String,

    @SerializedName("keyColor")
    val keyColor: String,

    @SerializedName("display_name")
    val displayName: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("subscribers")
    val subscribers: Int,

    @SerializedName("primaryColor")
    val primaryColor: String,

    @SerializedName("id")
    val id: String,

    @SerializedName("lastUpdated")
    val lastUpdated: String,

    @SerializedName("icon")
    val icon: String
)