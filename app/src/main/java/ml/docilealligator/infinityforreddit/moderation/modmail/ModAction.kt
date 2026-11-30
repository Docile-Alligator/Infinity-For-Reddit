package ml.docilealligator.infinityforreddit.moderation.modmail

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize
import ml.docilealligator.infinityforreddit.R
import ml.docilealligator.infinityforreddit.extensions.toEpochMilliForModMail
import java.lang.reflect.Type

@Parcelize
data class ModAction(
    @SerializedName("date") val date: String,
    @SerializedName("actionTypeId") val actionType: ModActionType,
    @SerializedName("id") override val id: String,
    @SerializedName("author") val author: Author?
): ModMailItem {
    @IgnoredOnParcel
    @Transient
    private var _dateUTC: Long? = null

    val dateUTC: Long
        get() {
            if (_dateUTC == null) {
                _dateUTC = date.toEpochMilliForModMail()
            }

            return _dateUTC!!
        }
}

enum class ModActionType(
    val code: Int,
    val partialStringResId: Int
) {
    HIGHLIGHT(0, R.string.mod_action_highlighted_by),
    UN_HIGHLIGHT(1, R.string.mod_action_unhighlighted_by),
    ARCHIVE(2, R.string.mod_action_archived_by),
    UN_ARCHIVE(3, R.string.mod_action_unarchived_by),
    REPORTED_TO_ADMINS(4, R.string.mod_action_reported_to_admins_by),
    MUTE(5, R.string.mod_action_muted_by),
    UN_MUTE(6, R.string.mod_action_unmuted_by),
    BANNED(7, R.string.mod_action_banned_by),
    UNBANNED(8, R.string.mod_action_unbanned_by),
    APPROVED(9, R.string.mod_action_approved_by),
    DISAPPROVED(10, R.string.mod_action_disapproved_by),
    FILTERED(11, R.string.mod_action_filtered_by),
    UNFILTERED(12, R.string.mod_action_unfiltered_by),
    UNKNOWN(-1, R.string.mod_action_unknown_action_by);

    companion object {
        fun fromCode(code: Int): ModActionType =
            entries.find { it.code == code } ?: UNKNOWN
    }
}

class ModActionTypeDeserializer : JsonDeserializer<ModActionType> {
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): ModActionType {
        val code = json?.asInt ?: -1

        return ModActionType.fromCode(code)
    }
}