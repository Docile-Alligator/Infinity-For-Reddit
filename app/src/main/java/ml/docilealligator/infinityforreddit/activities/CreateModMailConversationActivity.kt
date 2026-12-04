package ml.docilealligator.infinityforreddit.activities

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBarDefaults.enterAlwaysScrollBehavior
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsControllerCompat
import ml.docilealligator.infinityforreddit.Infinity
import ml.docilealligator.infinityforreddit.R
import ml.docilealligator.infinityforreddit.customtheme.CustomThemeWrapper
import ml.docilealligator.infinityforreddit.customviews.compose.AppTheme
import ml.docilealligator.infinityforreddit.customviews.compose.CustomIconButton
import ml.docilealligator.infinityforreddit.customviews.compose.CustomScaffold
import ml.docilealligator.infinityforreddit.customviews.compose.CustomSpinner
import ml.docilealligator.infinityforreddit.customviews.compose.CustomTextField
import ml.docilealligator.infinityforreddit.customviews.compose.SwitchRow
import ml.docilealligator.infinityforreddit.customviews.compose.ToolbarIcon
import ml.docilealligator.infinityforreddit.database.RedditDataRoomDatabase
import ml.docilealligator.infinityforreddit.events.SwitchAccountEvent
import ml.docilealligator.infinityforreddit.thing.SelectThingReturnKey
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import retrofit2.Retrofit
import javax.inject.Inject
import javax.inject.Named

class CreateModMailConversationActivity: BaseActivity() {
    @Inject
    lateinit var mRedditDataRoomDatabase: RedditDataRoomDatabase
    @Inject
    @Named("oauth")
    lateinit var mOauthRetrofit: Retrofit
    @Inject
    @Named("default")
    lateinit var mSharedPreferences: SharedPreferences
    @Inject
    @Named("current_account")
    lateinit var mCurrentAccountSharedPreferences: SharedPreferences
    @Inject
    lateinit var mCustomThemeWrapper: CustomThemeWrapper

    companion object {
        fun startCreateModMailConversationActivity(context: Context) {
            context.startActivity(Intent(context, CreateModMailConversationActivity::class.java))
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        (application as Infinity).appComponent.inject(this)

        super.onCreate(savedInstanceState)

        if (accessToken == null) {
            Toast.makeText(this, R.string.login_first, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        EventBus.getDefault().register(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (isImmersiveInterfaceRespectForcedEdgeToEdge()) {
                enableEdgeToEdge()
            }
        }

        val windowInsetsController = WindowInsetsControllerCompat(window, window.decorView)
        windowInsetsController.isAppearanceLightStatusBars = customThemeWrapper.isLightStatusBar

        setContent {
            AppTheme(customThemeWrapper.themeType, mSharedPreferences) {
                val scrollBehavior = enterAlwaysScrollBehavior()

                var subreddit by remember { mutableStateOf("") }
                var conversationTo by remember { mutableStateOf("") }
                var subject by remember { mutableStateOf("") }
                var body by remember { mutableStateOf("") }
                var isAuthorHidden by remember { mutableStateOf(false) }
                var conversationType by remember { mutableStateOf(ConversationType.USER) }
                val isStateSpinnerShownState = remember { mutableStateOf(false) }

                val conversationToUserLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                    if (result.resultCode == RESULT_OK) {
                        val returnIntent = result.data
                        returnIntent?.extras?.let { extras ->
                            extras.getString(SelectThingReturnKey.RETURN_EXTRA_SUBREDDIT_OR_USER_NAME)?.let {
                                conversationTo = it
                            }
                        }
                    }
                }

                val conversationToSubredditLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                    if (result.resultCode == RESULT_OK) {
                        val returnIntent = result.data
                        returnIntent?.extras?.let { extras ->
                            extras.getString(SelectThingReturnKey.RETURN_EXTRA_SUBREDDIT_OR_USER_NAME)?.let {
                                conversationTo = it
                            }
                        }
                    }
                }

                CustomScaffold(
                    titleStringResId = R.string.create_mod_mail_conversation_activity_label,
                    isImmersiveInterfaceEnabled = isImmersiveInterfaceEnabled,
                    scrollBehavior = scrollBehavior,
                    windowInsetsController = windowInsetsController,
                    actions = {
                        IconButton(onClick = {

                        }) {
                            ToolbarIcon(
                                drawableId = R.drawable.ic_send_rounded_24dp,
                                contentDescription = stringResource(R.string.content_description_send_button)
                            )
                        }
                    },
                    triggerBackPress = this::triggerBackPress
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .padding(innerPadding)
                            .verticalScroll(rememberScrollState())
                    ) {
                        CustomSpinner(
                            modifier = Modifier.padding(16.dp),
                            isSpinnerShownState = isStateSpinnerShownState,
                            spinnerButtonText = conversationType.title,
                            options = ConversationType.entries,
                            optionName = { conversationType ->
                                conversationType.title
                            }
                        ) {
                            conversationType = it
                            conversationTo = ""
                            if (it == ConversationType.INTERNAL) {
                                isAuthorHidden = false
                            }
                        }

                        AnimatedVisibility(conversationType != ConversationType.INTERNAL) {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .padding(bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CustomTextField(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 16.dp),
                                        value = conversationTo,
                                        placeholder = stringResource(R.string.recipient),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        conversationTo = it
                                    }

                                    CustomIconButton(
                                        modifier = Modifier
                                            .size(24.dp),
                                        drawableId = R.drawable.ic_add_24dp,
                                        contentDescription = stringResource(R.string.content_description_choose_recipient_button)
                                    ) {
                                        when (conversationType) {
                                            ConversationType.USER -> {
                                                conversationToUserLauncher.launch(
                                                    Intent(this@CreateModMailConversationActivity,
                                                        SubscribedThingListingActivity::class.java
                                                    ).apply {
                                                        putExtra(
                                                            SubscribedThingListingActivity.EXTRA_THING_SELECTION_MODE,
                                                            true
                                                        )
                                                        putExtra(
                                                            SubscribedThingListingActivity.EXTRA_THING_SELECTION_TYPE,
                                                            SubscribedThingListingActivity.EXTRA_THING_SELECTION_TYPE_USER
                                                        )
                                                    }
                                                )
                                            }
                                            ConversationType.SUBREDDIT -> {
                                                conversationToSubredditLauncher.launch(Intent(
                                                    this@CreateModMailConversationActivity,
                                                    SubscribedThingListingActivity::class.java
                                                ).apply {
                                                    putExtra(
                                                        SubscribedThingListingActivity.EXTRA_THING_SELECTION_MODE,
                                                        true
                                                    )
                                                    putExtra(
                                                        SubscribedThingListingActivity.EXTRA_THING_SELECTION_TYPE,
                                                        SubscribedThingListingActivity.EXTRA_THING_SELECTION_TYPE_SUBREDDIT
                                                    )
                                                })
                                            }
                                            ConversationType.INTERNAL -> {
                                                // Not applicable
                                            }
                                        }
                                    }
                                }

                                SwitchRow(
                                    checked = !isAuthorHidden,
                                    title = stringResource(R.string.show_identity_to_recipient)
                                ) {
                                    isAuthorHidden = !it
                                }

                                Spacer(modifier = Modifier.padding(bottom = 8.dp))
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .padding(bottom = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CustomTextField(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 16.dp),
                                value = subreddit,
                                placeholder = stringResource(R.string.subreddit),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                subreddit = it
                            }

                            CustomIconButton(
                                modifier = Modifier
                                    .size(24.dp),
                                drawableId = R.drawable.ic_add_24dp,
                                contentDescription = stringResource(R.string.content_description_choose_subreddit_button)
                            ) {

                            }
                        }

                        CustomTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                                .padding(horizontal = 16.dp),
                            value = subject,
                            placeholder = stringResource(R.string.subject),
                            shape = RoundedCornerShape(16.dp),
                            maxChar = 100
                        ) {
                            subject = it
                        }

                        CustomTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                                .padding(horizontal = 16.dp),
                            value = body,
                            placeholder = stringResource(R.string.content),
                            minLines = 10,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            body = it
                        }
                    }
                }
            }
        }
    }

    override fun getDefaultSharedPreferences(): SharedPreferences {
        return mSharedPreferences
    }

    override fun getCurrentAccountSharedPreferences(): SharedPreferences {
        return mCurrentAccountSharedPreferences
    }

    override fun getCustomThemeWrapper(): CustomThemeWrapper {
        return mCustomThemeWrapper
    }

    override fun applyCustomTheme() {

    }

    protected override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    @Subscribe
    fun onAccountSwitchEvent(event: SwitchAccountEvent) {
        if (javaClass.getName() != event.excludeActivityClassName) {
            finish()
        }
    }

    private enum class ConversationType(val title: String) {
        USER("User"),
        SUBREDDIT("Subreddit"),
        INTERNAL("Internal Mod Discussion")
    }
}