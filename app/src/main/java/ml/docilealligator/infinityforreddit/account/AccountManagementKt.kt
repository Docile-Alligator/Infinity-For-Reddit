package ml.docilealligator.infinityforreddit.account

import android.content.SharedPreferences
import ml.docilealligator.infinityforreddit.database.RedditDataRoomDatabase
import ml.docilealligator.infinityforreddit.utils.SharedPreferencesUtils
import androidx.core.content.edit

suspend fun switchAccount(
    redditDataRoomDatabase: RedditDataRoomDatabase,
    currentAccountSharedPreferences: SharedPreferences,
    newAccountName: String,
): Account? {
    redditDataRoomDatabase.accountDaoKt().markAllAccountsNonCurrent()
    redditDataRoomDatabase.accountDaoKt().markAccountCurrent(newAccountName)

    val account = redditDataRoomDatabase.accountDaoKt().getCurrentAccount()

    account?.let {
        currentAccountSharedPreferences.edit {
            putString(SharedPreferencesUtils.ACCESS_TOKEN, account.accessToken)
            putString(SharedPreferencesUtils.ACCOUNT_NAME, account.accountName)
            putString(SharedPreferencesUtils.ACCOUNT_IMAGE_URL, account.profileImageUrl)
            remove(SharedPreferencesUtils.SUBSCRIBED_THINGS_SYNC_TIME)
        }
    }

    return account
}