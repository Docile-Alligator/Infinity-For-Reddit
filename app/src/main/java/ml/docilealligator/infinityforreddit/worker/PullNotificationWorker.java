package ml.docilealligator.infinityforreddit.worker;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Named;

import ml.docilealligator.infinityforreddit.Infinity;
import ml.docilealligator.infinityforreddit.R;
import ml.docilealligator.infinityforreddit.account.Account;
import ml.docilealligator.infinityforreddit.activities.InboxActivity;
import ml.docilealligator.infinityforreddit.activities.LinkResolverActivity;
import ml.docilealligator.infinityforreddit.apis.RedditAPI;
import ml.docilealligator.infinityforreddit.customtheme.CustomThemeWrapper;
import ml.docilealligator.infinityforreddit.database.RedditDataRoomDatabase;
import ml.docilealligator.infinityforreddit.message.FetchMessage;
import ml.docilealligator.infinityforreddit.message.Message;
import ml.docilealligator.infinityforreddit.message.ParseMessage;
import ml.docilealligator.infinityforreddit.moderation.modmail.Conversation;
import ml.docilealligator.infinityforreddit.moderation.modmail.ModMailNotificationSenderKt;
import ml.docilealligator.infinityforreddit.moderation.modmail.UnreadModMailFetcherKt;
import ml.docilealligator.infinityforreddit.result.APIError;
import ml.docilealligator.infinityforreddit.result.APIResult;
import ml.docilealligator.infinityforreddit.utils.APIUtils;
import ml.docilealligator.infinityforreddit.utils.JSONUtils;
import ml.docilealligator.infinityforreddit.utils.NotificationUtils;
import ml.docilealligator.infinityforreddit.utils.SharedPreferencesUtils;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.Retrofit;

public class PullNotificationWorker extends Worker {
    public static final String UNIQUE_WORKER_NAME = "PNWT";
    @Inject
    @Named("oauth_without_authenticator")
    Retrofit mOauthWithoutAuthenticatorRetrofit;
    @Inject
    @Named("no_oauth")
    Retrofit mRetrofit;
    @Inject
    RedditDataRoomDatabase mRedditDataRoomDatabase;
    @Inject
    @Named("default")
    SharedPreferences mSharedPreferences;
    @Inject
    @Named("current_account")
    SharedPreferences mCurrentAccountSharedPreferences;
    @Inject
    CustomThemeWrapper mCustomThemeWrapper;
    private final Context context;

    public PullNotificationWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        this.context = context;
        ((Infinity) context.getApplicationContext()).getAppComponent().inject(this);
    }

    @NonNull
    @Override
    public Result doWork() {
        NotificationManagerCompat notificationManager = NotificationUtils.getNotificationManager(context);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationManager.areNotificationsEnabled()) {
            return Result.success();
        }

        try {
            List<Account> accounts = mRedditDataRoomDatabase.accountDao().getAllAccounts();
            int color = mCustomThemeWrapper.getColorPrimaryLightTheme();
            long lastNotificationTime = mSharedPreferences.getLong(SharedPreferencesUtils.PULL_NOTIFICATION_TIME, -1L);
            for (int accountIndex = 0; accountIndex < accounts.size(); accountIndex++) {
                Account account = accounts.get(accountIndex);

                String accountName = account.getAccountName();

                Response<String> messageResponse = fetchMessages(account, 1);

                if (!sendMessageNotifications(messageResponse, accountName, notificationManager,
                        lastNotificationTime, color, accountIndex)) {
                    return Result.retry();
                }

                if (account.isMod()) {
                    List<Conversation> conversations = fetchModMailConversations(account, 1);
                    if (conversations == null) {
                        return Result.retry();
                    }

                    if (!conversations.isEmpty()) {
                        ModMailNotificationSenderKt.sendModMailNotifications(
                                context, conversations, accountName, notificationManager,
                                color, accountIndex, lastNotificationTime
                        );
                    }
                }
            }

            long currentTime = Calendar.getInstance().getTimeInMillis();
            mSharedPreferences.edit().putLong(SharedPreferencesUtils.PULL_NOTIFICATION_TIME, currentTime).apply();
        } catch (Exception e) {
            e.printStackTrace();
            return Result.retry();
        }

        return Result.success();
    }

    private Response<String> fetchMessages(Account account, int retryCount) throws IOException {
        if (retryCount < 0) {
            return null;
        }

        Call<String> call = mOauthWithoutAuthenticatorRetrofit.create(RedditAPI.class)
                .getMessages(APIUtils.getOAuthHeader(account.getAccessToken()),
                        FetchMessage.WHERE_UNREAD, null);
        Response<String> response = call.execute();

        if (response.isSuccessful()) {
            return response;
        } else {
            if (response.code() == 401) {
                String accessToken = refreshAccessToken(account);
                if (!accessToken.isEmpty()) {
                    account.setAccessToken(accessToken);
                    return fetchMessages(account, retryCount - 1);
                }
            }
            return null;
        }
    }

    @Nullable
    private List<Conversation> fetchModMailConversations(Account account, int retryCount) throws IOException {
        if (retryCount < 0) {
            return null;
        }

        APIResult<List<Conversation>> result = UnreadModMailFetcherKt.fetchUnreadModMailForNotification(
                mOauthWithoutAuthenticatorRetrofit, account.getAccessToken()
        );
        if (result instanceof APIResult.Success) {
            return ((APIResult.Success<List<Conversation>>) result).getData();
        } else if (result instanceof APIResult.Error) {
            if (((APIResult.Error) result).getError() instanceof APIError.ResponseCode) {
                if (((APIError.ResponseCode) ((APIResult.Error) result).getError()).getCode() == 401) {
                    String accessToken = refreshAccessToken(account);
                    if (!accessToken.isEmpty()) {
                        account.setAccessToken(accessToken);
                        return fetchModMailConversations(account, retryCount - 1);
                    }
                }
            }
        }

        return null;
    }

    private boolean sendMessageNotifications(
            Response<String> response,
            String accountName,
            NotificationManagerCompat notificationManager,
            long lastNotificationTime,
            int color,
            int accountIndex
    ) throws JSONException {
        if (response != null && response.isSuccessful() && response.body() != null) {
            String responseBody = response.body();
            JSONArray messageArray = new JSONObject(responseBody).getJSONObject(JSONUtils.DATA_KEY).getJSONArray(JSONUtils.CHILDREN_KEY);
            ArrayList<Message> messages = ParseMessage.parseMessages(messageArray,
                    context.getResources().getConfiguration().locale, FetchMessage.MESSAGE_TYPE_NOTIFICATION);

            if (!messages.isEmpty()) {
                NotificationCompat.InboxStyle inboxStyle = new NotificationCompat.InboxStyle();

                int messageSize = Math.min(messages.size(), 20);

                int validMessageCount = 0;

                int pendingIntentFlags = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE : PendingIntent.FLAG_UPDATE_CURRENT;
                for (int messageIndex = messageSize - 1; messageIndex >= 0; messageIndex--) {
                    Message message = messages.get(messageIndex);
                    if (message.getTimeUTC() <= lastNotificationTime) {
                        continue;
                    }

                    validMessageCount++;

                    inboxStyle.addLine(message.getAuthor() + " " + message.getBody());

                    String kind = message.getKind();
                    String title;
                    String summary;
                    if (kind.equals(Message.TYPE_COMMENT) || kind.equals(Message.TYPE_LINK)) {
                        title = message.getAuthor();
                        summary = message.getSubject().substring(0, 1).toUpperCase() + message.getSubject().substring(1);
                    } else {
                        title = message.getTitle() == null || message.getTitle().isEmpty() ? message.getSubject() : message.getTitle();
                        if (kind.equals(Message.TYPE_ACCOUNT)) {
                            summary = context.getString(R.string.notification_summary_account);
                        } else if (kind.equals(Message.TYPE_MESSAGE)) {
                            summary = context.getString(R.string.notification_summary_message);
                        } else if (kind.equals(Message.TYPE_SUBREDDIT)) {
                            summary = context.getString(R.string.notification_summary_subreddit);
                        } else {
                            summary = context.getString(R.string.notification_summary_award);
                        }
                    }

                    int notificationId = NotificationUtils.getNotificationIdUnreadMessage(accountIndex, messageIndex);

                    NotificationCompat.Builder builder = NotificationUtils.buildNotification(notificationManager,
                            context, title, message.getBody(), summary,
                            NotificationUtils.CHANNEL_ID_NEW_MESSAGES,
                            NotificationUtils.CHANNEL_NEW_MESSAGES,
                            NotificationUtils.getAccountGroupName(accountName), color);

                    if (kind.equals(Message.TYPE_COMMENT)) {
                        Intent intent = new Intent(context, LinkResolverActivity.class);
                        Uri uri = Uri.parse(message.getContext());
                        intent.setData(uri);
                        intent.putExtra(LinkResolverActivity.EXTRA_NEW_ACCOUNT_NAME, accountName);
                        intent.putExtra(LinkResolverActivity.EXTRA_MESSAGE_FULLNAME, message.getFullname());
                        PendingIntent pendingIntent = PendingIntent.getActivity(context, notificationId, intent, pendingIntentFlags);
                        builder.setContentIntent(pendingIntent);
                    } else if (kind.equals(Message.TYPE_ACCOUNT)) {
                        Intent intent = new Intent(context, InboxActivity.class);
                        intent.putExtra(InboxActivity.EXTRA_NEW_ACCOUNT_NAME, accountName);
                        PendingIntent summaryPendingIntent = PendingIntent.getActivity(context, notificationId, intent, pendingIntentFlags);
                        builder.setContentIntent(summaryPendingIntent);
                    } else if (kind.equals(Message.TYPE_LINK)) {
                        Intent intent = new Intent(context, LinkResolverActivity.class);
                        Uri uri = Uri.parse(message.getContext());
                        intent.setData(uri);
                        intent.putExtra(LinkResolverActivity.EXTRA_NEW_ACCOUNT_NAME, accountName);
                        intent.putExtra(LinkResolverActivity.EXTRA_MESSAGE_FULLNAME, message.getFullname());
                        PendingIntent pendingIntent = PendingIntent.getActivity(context, notificationId, intent, pendingIntentFlags);
                        builder.setContentIntent(pendingIntent);
                    } else if (kind.equals(Message.TYPE_MESSAGE)) {
                        Intent intent = new Intent(context, InboxActivity.class);
                        intent.putExtra(InboxActivity.EXTRA_NEW_ACCOUNT_NAME, accountName);
                        intent.putExtra(InboxActivity.EXTRA_VIEW_MESSAGE, true);
                        PendingIntent summaryPendingIntent = PendingIntent.getActivity(context, notificationId, intent, pendingIntentFlags);
                        builder.setContentIntent(summaryPendingIntent);
                    } else if (kind.equals(Message.TYPE_SUBREDDIT)) {
                        Intent intent = new Intent(context, InboxActivity.class);
                        intent.putExtra(InboxActivity.EXTRA_NEW_ACCOUNT_NAME, accountName);
                        PendingIntent summaryPendingIntent = PendingIntent.getActivity(context, notificationId, intent, pendingIntentFlags);
                        builder.setContentIntent(summaryPendingIntent);
                    } else {
                        Intent intent = new Intent(context, InboxActivity.class);
                        intent.putExtra(InboxActivity.EXTRA_NEW_ACCOUNT_NAME, accountName);
                        PendingIntent summaryPendingIntent = PendingIntent.getActivity(context, notificationId, intent, pendingIntentFlags);
                        builder.setContentIntent(summaryPendingIntent);
                    }
                    notificationManager.notify(notificationId, builder.build());
                }

                if (validMessageCount > 0) {
                    NotificationCompat.Builder summaryBuilder = NotificationUtils.buildSummaryNotification(context,
                            notificationManager, accountName,
                            context.getString(R.string.notification_new_messages, validMessageCount),
                            NotificationUtils.CHANNEL_ID_NEW_MESSAGES, NotificationUtils.CHANNEL_NEW_MESSAGES,
                            NotificationUtils.getAccountGroupName(accountName), color);

                    inboxStyle.setBigContentTitle(context.getString(R.string.notification_new_messages, validMessageCount))
                            .setSummaryText(accountName);

                    summaryBuilder.setStyle(inboxStyle);

                    int summaryId = NotificationUtils.getSummaryIdUnreadMessage(accountIndex);

                    Intent summaryIntent = new Intent(context, InboxActivity.class);
                    summaryIntent.putExtra(InboxActivity.EXTRA_NEW_ACCOUNT_NAME, accountName);
                    PendingIntent summaryPendingIntent = PendingIntent.getActivity(context, summaryId, summaryIntent, pendingIntentFlags);
                    summaryBuilder.setContentIntent(summaryPendingIntent);

                    notificationManager.notify(summaryId, summaryBuilder.build());
                }
            }
            return true;
        } else {
            return false;
        }
    }

    private String refreshAccessToken(Account account) {
        String refreshToken = account.getRefreshToken();

        RedditAPI api = mRetrofit.create(RedditAPI.class);

        Map<String, String> params = new HashMap<>();
        params.put(APIUtils.GRANT_TYPE_KEY, APIUtils.GRANT_TYPE_REFRESH_TOKEN);
        params.put(APIUtils.REFRESH_TOKEN_KEY, refreshToken);

        Call<String> accessTokenCall = api.getAccessToken(APIUtils.getHttpBasicAuthHeader(), params);
        try {
            Response<String> response = accessTokenCall.execute();
            if (response.isSuccessful() && response.body() != null) {
                JSONObject jsonObject = new JSONObject(response.body());
                String newAccessToken = jsonObject.getString(APIUtils.ACCESS_TOKEN_KEY);
                String newRefreshToken = jsonObject.has(APIUtils.REFRESH_TOKEN_KEY) ? jsonObject.getString(APIUtils.REFRESH_TOKEN_KEY) : null;
                if (newRefreshToken == null) {
                    mRedditDataRoomDatabase.accountDao().updateAccessToken(account.getAccountName(), newAccessToken);
                } else {
                    mRedditDataRoomDatabase.accountDao().updateAccessTokenAndRefreshToken(account.getAccountName(), newAccessToken, newRefreshToken);
                }
                if (mCurrentAccountSharedPreferences.getString(SharedPreferencesUtils.ACCOUNT_NAME, Account.ANONYMOUS_ACCOUNT).equals(account.getAccountName())) {
                    mCurrentAccountSharedPreferences.edit().putString(SharedPreferencesUtils.ACCESS_TOKEN, newAccessToken).apply();
                }
                return newAccessToken;
            }
            return "";
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }

        return "";
    }
}
