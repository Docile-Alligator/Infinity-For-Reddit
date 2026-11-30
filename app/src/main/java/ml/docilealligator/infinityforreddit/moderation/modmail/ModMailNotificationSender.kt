package ml.docilealligator.infinityforreddit.moderation.modmail

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import ml.docilealligator.infinityforreddit.R
import ml.docilealligator.infinityforreddit.activities.InboxActivity
import ml.docilealligator.infinityforreddit.activities.ModMailActivity
import ml.docilealligator.infinityforreddit.activities.ModMailSingleConversationActivity.Companion.getModMailSingleConversationActivityIntent
import ml.docilealligator.infinityforreddit.extensions.toEpochMilliForModMail
import ml.docilealligator.infinityforreddit.utils.NotificationUtils

@RequiresPermission(android.Manifest.permission.POST_NOTIFICATIONS)
fun sendModMailNotifications(
    context: Context,
    conversations: List<Conversation>,
    accountName: String,
    notificationManager: NotificationManagerCompat,
    color: Int,
    accountIndex: Int,
    lastNotificationTime: Long
) {
    var validNotifications = 0
    val pendingIntentFlags =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE else PendingIntent.FLAG_UPDATE_CURRENT
    val inboxStyle = NotificationCompat.InboxStyle()

    conversations.forEachIndexed { index, conversation ->
        conversation.lastUnread?.let { lastUnread ->
            val millis = lastUnread.toEpochMilliForModMail()
            if (millis >= lastNotificationTime) {
                conversation.modMailItems.find {
                    conversation.objIds.firstOrNull()?.id?.let { objId ->
                        objId == it.id
                    } ?: false
                }?.let { modMailItem ->
                    val title = conversation.subject
                    val (content, summary) = when (modMailItem) {
                        is ModAction -> {
                            val content = context.getString(
                                modMailItem.actionType.partialStringResId,
                                modMailItem.author?.name?.let {"u/$it"}
                                    ?: context.getString(R.string.mod_action_unknown_user)
                            )
                            inboxStyle.addLine((modMailItem.author?.name ?: "Unknown user") + " " + content)

                            Pair(content, context.getString(R.string.notification_summary_mod_mail_action))
                        }
                        is ModMessage -> {
                            inboxStyle.addLine((modMailItem.author?.name ?: "Unknown user") + " " + modMailItem.bodyMarkdown)

                            Pair(modMailItem.bodyMarkdown, context.getString(R.string.notification_summary_mod_mail_action))
                        }
                    }

                    val builder = NotificationUtils.buildNotification(
                        notificationManager,
                        context, title, content, summary,
                        NotificationUtils.CHANNEL_ID_NEW_MOD_MAIL_MESSAGES,
                        NotificationUtils.CHANNEL_NEW_MOD_MAIL_MESSAGES,
                        NotificationUtils.getAccountGroupName(accountName), color
                    )

                    val notificationId = NotificationUtils.getNotificationIdUnreadModMail(
                        accountIndex,
                        index,
                    )

                    modMailItem.id?.let { modMailId ->
                        val pendingIntent = PendingIntent.getActivity(
                            context,
                            notificationId,
                            getModMailSingleConversationActivityIntent(context, modMailId),
                            pendingIntentFlags
                        )
                        builder.setContentIntent(pendingIntent)
                    }

                    notificationManager.notify(
                        notificationId, builder.build()
                    )

                    validNotifications++
                }
            }
        }
    }

    if (validNotifications > 0) {
        val summaryBuilder = NotificationUtils.buildSummaryNotification(
            context,
            notificationManager, accountName,
            context.getString(R.string.notification_new_messages, validNotifications),
            NotificationUtils.CHANNEL_ID_NEW_MOD_MAIL_MESSAGES, NotificationUtils.CHANNEL_NEW_MOD_MAIL_MESSAGES,
            NotificationUtils.getAccountGroupName(accountName), color
        )

        inboxStyle.setBigContentTitle(
            context.getString(
                R.string.notification_new_messages,
                validNotifications
            )
        )
            .setSummaryText(accountName)

        summaryBuilder.setStyle(inboxStyle)

        val summaryId = NotificationUtils.getSummaryIdUnreadModMail(accountIndex)

        val summaryIntent = Intent(context, ModMailActivity::class.java)
        summaryIntent.putExtra(InboxActivity.EXTRA_NEW_ACCOUNT_NAME, accountName)
        val summaryPendingIntent = PendingIntent.getActivity(
            context,
            summaryId,
            summaryIntent,
            pendingIntentFlags
        )
        summaryBuilder.setContentIntent(summaryPendingIntent)

        notificationManager.notify(
            summaryId,
            summaryBuilder.build()
        )
    }
}