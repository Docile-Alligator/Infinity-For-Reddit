package ml.docilealligator.infinityforreddit.activities

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.Spanned
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults.enterAlwaysScrollBehavior
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import io.noties.markwon.AbstractMarkwonPlugin
import io.noties.markwon.MarkwonConfiguration
import io.noties.markwon.MarkwonPlugin
import io.noties.markwon.core.MarkwonTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import ml.docilealligator.infinityforreddit.Infinity
import ml.docilealligator.infinityforreddit.R
import ml.docilealligator.infinityforreddit.account.Account
import ml.docilealligator.infinityforreddit.bottomsheetfragments.UrlMenuBottomSheetFragment
import ml.docilealligator.infinityforreddit.composescreens.ConversationActionsSheetContent
import ml.docilealligator.infinityforreddit.composescreens.ConversationDetailsView
import ml.docilealligator.infinityforreddit.composescreens.ConversationInfoSheet
import ml.docilealligator.infinityforreddit.composescreens.ModMailBanUserSheetContent
import ml.docilealligator.infinityforreddit.composescreens.ModMailMuteUserSheetContent
import ml.docilealligator.infinityforreddit.composescreens.ModMailUserActionsSheetContent
import ml.docilealligator.infinityforreddit.composescreens.ModMailUserInfoSheetContent
import ml.docilealligator.infinityforreddit.customtheme.CustomThemeWrapper
import ml.docilealligator.infinityforreddit.customviews.compose.AppTheme
import ml.docilealligator.infinityforreddit.customviews.compose.CustomFilledButton
import ml.docilealligator.infinityforreddit.customviews.compose.CustomLoadingIndicator
import ml.docilealligator.infinityforreddit.customviews.compose.CustomModalBottomSheet
import ml.docilealligator.infinityforreddit.customviews.compose.EmptyPage
import ml.docilealligator.infinityforreddit.customviews.compose.LocalAppTheme
import ml.docilealligator.infinityforreddit.customviews.compose.ModalBottomSheetLoadingPlaceholder
import ml.docilealligator.infinityforreddit.customviews.compose.PrimaryText
import ml.docilealligator.infinityforreddit.customviews.compose.ThemedTopAppBar
import ml.docilealligator.infinityforreddit.customviews.compose.ToolbarIcon
import ml.docilealligator.infinityforreddit.database.RedditDataRoomDatabase
import ml.docilealligator.infinityforreddit.events.SwitchAccountEvent
import ml.docilealligator.infinityforreddit.markdown.MarkdownUtils
import ml.docilealligator.infinityforreddit.repositories.ModMailSingleConversationRepository
import ml.docilealligator.infinityforreddit.state.DataLoadState
import ml.docilealligator.infinityforreddit.utils.SharedPreferencesUtils
import ml.docilealligator.infinityforreddit.viewmodels.ModConversationAction
import ml.docilealligator.infinityforreddit.viewmodels.ModMailSingleConversationViewModel
import ml.docilealligator.infinityforreddit.viewmodels.ModUserAction
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import retrofit2.Retrofit
import javax.inject.Inject
import javax.inject.Named

class ModMailSingleConversationActivity : BaseActivity() {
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
    lateinit var viewModel: ModMailSingleConversationViewModel
    lateinit var mTimeFormatPattern: String

    companion object {
        private const val EXTRA_MOD_MAIL_ID = "EMMI"
        private const val EXTRA_MESSAGE_ID = "EMI"
        private const val EXTRA_NEW_ACCOUNT_NAME = "ENAN"

        fun startModMailSingleConversationActivity(context: Context, modMailId: String) {
            context.startActivity(
                Intent(context, ModMailSingleConversationActivity::class.java).apply {
                    putExtra(EXTRA_MOD_MAIL_ID, modMailId)
                }
            )
        }

        fun startModMailSingleConversationActivity(context: Context, modMailId: String, messageId: String?) {
            context.startActivity(
                Intent(context, ModMailSingleConversationActivity::class.java).apply {
                    putExtra(EXTRA_MOD_MAIL_ID, modMailId)
                    putExtra(EXTRA_MESSAGE_ID, messageId)
                }
            )
        }

        fun getModMailSingleConversationActivityIntent(context: Context, modMailId: String, messageId: String? = null, newAccountName: String?): Intent {
            return Intent(context, ModMailSingleConversationActivity::class.java).apply {
                putExtra(EXTRA_MOD_MAIL_ID, modMailId)
                putExtra(EXTRA_MESSAGE_ID, messageId)
                putExtra(EXTRA_NEW_ACCOUNT_NAME, newAccountName)
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        (application as Infinity).appComponent.inject(this)

        super.onCreate(savedInstanceState)

        val modMailId = intent.getStringExtra(EXTRA_MOD_MAIL_ID) ?: ""
        val modMailMessageId = intent.getStringExtra(EXTRA_MESSAGE_ID) ?: ""
        val newAccountName = intent.getStringExtra(EXTRA_NEW_ACCOUNT_NAME)

        if (accessToken == null && newAccountName == null) {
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

        viewModel = ViewModelProvider.create(this, ModMailSingleConversationViewModel.Factory(
            mRedditDataRoomDatabase, mOauthRetrofit, accessToken,
            ModMailSingleConversationRepository(mOauthRetrofit, accessToken)))[ModMailSingleConversationViewModel::class]

        newAccountName?.let {
            if (accountName == Account.ANONYMOUS_ACCOUNT || accountName != it) {
                viewModel.setIsSwitchingAccount(true)

                lifecycleScope.launch {
                    val newAccount = viewModel.switchToNewAccount(
                        mRedditDataRoomDatabase,
                        mCurrentAccountSharedPreferences,
                        it
                    )
                    EventBus.getDefault().post(SwitchAccountEvent(this@ModMailSingleConversationActivity.javaClass.getName()))
                    Toast.makeText(this@ModMailSingleConversationActivity, R.string.account_switched, Toast.LENGTH_SHORT).show()

                    newAccount?.let { newAccount ->
                        accessToken = newAccount.accessToken
                        accountName = newAccount.accountName
                    }

                    viewModel.setIsSwitchingAccount(false)

                    if (viewModel.conversation.value == null) {
                        viewModel.fetchConversation(modMailId)
                    }
                }
            }
        }

        val windowInsetsController = WindowInsetsControllerCompat(window, window.decorView)
        windowInsetsController.isAppearanceLightStatusBars = customThemeWrapper.isLightStatusBar

        mTimeFormatPattern = mSharedPreferences.getString(
            SharedPreferencesUtils.TIME_FORMAT_KEY,
            SharedPreferencesUtils.TIME_FORMAT_DEFAULT_VALUE
        ) ?: SharedPreferencesUtils.TIME_FORMAT_DEFAULT_VALUE

        setContent {
            AppTheme(customThemeWrapper.themeType, mSharedPreferences) {
                val scrollBehavior = enterAlwaysScrollBehavior()

                val isSwitchingAccount by viewModel.isSwitchingAccount.collectAsStateWithLifecycle()

                val showConversationInfoSheet = remember { mutableStateOf(false) }
                var isToolbarMenuOpen by remember { mutableStateOf(false) }
                var refreshConversationMessagesTrigger by remember { mutableStateOf(false) }
                val showUserActions = remember { mutableStateOf(false) }
                val showUserInfo = remember { mutableStateOf(false) }

                val loadState by viewModel.loadState.collectAsStateWithLifecycle()

                val conversation by viewModel.conversation.collectAsStateWithLifecycle()
                val modMailUser by viewModel.modMailUser.collectAsStateWithLifecycle()

                val showBanBottomSheet = remember { mutableStateOf(false) }
                val showMuteBottomSheet = remember { mutableStateOf(false) }
                var showConversationActionsBottomSheet by remember { mutableStateOf(false) }

                val markwon = remember {
                    val miscPlugin: MarkwonPlugin = object : AbstractMarkwonPlugin() {
                        override fun beforeSetText(textView: TextView, markdown: Spanned) {
                            if (this@ModMailSingleConversationActivity.contentTypeface != null) {
                                textView.setTypeface(this@ModMailSingleConversationActivity.contentTypeface)
                            }
                            textView.setTextColor(mCustomThemeWrapper.primaryTextColor)
                            textView.highlightColor = android.graphics.Color.TRANSPARENT
                        }

                        override fun configureConfiguration(builder: MarkwonConfiguration.Builder) {
                            builder.linkResolver { view: View?, link: String? ->
                                val intent = Intent(this@ModMailSingleConversationActivity, LinkResolverActivity::class.java)
                                val uri = Uri.parse(link)
                                intent.setData(uri)
                                startActivity(intent)
                            }
                        }

                        override fun configureTheme(builder: MarkwonTheme.Builder) {
                            builder.linkColor(mCustomThemeWrapper.linkColor)
                        }
                    }

                    MarkdownUtils.createDescriptionMarkwon(
                        this@ModMailSingleConversationActivity,
                        miscPlugin
                    ) { textView, url ->
                        val urlMenuBottomSheetFragment = UrlMenuBottomSheetFragment()
                        val bundle = Bundle()
                        bundle.putString(UrlMenuBottomSheetFragment.EXTRA_URL, url)
                        urlMenuBottomSheetFragment.setArguments(bundle)
                        urlMenuBottomSheetFragment.show(
                            supportFragmentManager,
                            urlMenuBottomSheetFragment.tag
                        )
                        return@createDescriptionMarkwon true
                    }
                }

                val scope = rememberCoroutineScope()

                Scaffold(
                    topBar = {
                        ThemedTopAppBar(
                            titleStringResId = R.string.mod_mail_single_conversation_activity_label,
                            isImmersiveInterfaceEnabled = isImmersiveInterfaceEnabled,
                            scrollBehavior = scrollBehavior,
                            windowInsetsController = windowInsetsController,
                            actions = {
                                conversation?.let {
                                    IconButton(onClick = {
                                        showConversationInfoSheet.value = true
                                    }) {
                                        ToolbarIcon(
                                            drawableId = R.drawable.ic_info_preference_day_night_24dp,
                                            contentDescription = stringResource(R.string.content_description_toolbar_conversation_info_icon)
                                        )
                                    }

                                    Box {
                                        IconButton(onClick = {
                                            isToolbarMenuOpen = true
                                        }) {
                                            ToolbarIcon(
                                                drawableId = R.drawable.ic_more_vert_grey_24dp,
                                                contentDescription = stringResource(R.string.content_description_toolbar_menu_icon)
                                            )
                                        }

                                        DropdownMenu(
                                            expanded = isToolbarMenuOpen,
                                            containerColor = Color(LocalAppTheme.current.backgroundColor),
                                            onDismissRequest = { isToolbarMenuOpen = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = {
                                                    PrimaryText(
                                                        R.string.action_refresh_mod_mail_messages_in_conversation
                                                    )
                                                },
                                                onClick = {
                                                    isToolbarMenuOpen = false
                                                    refreshConversationMessagesTrigger = !refreshConversationMessagesTrigger
                                                }
                                            )

                                            DropdownMenuItem(
                                                text = {
                                                    PrimaryText(
                                                        R.string.action_conversation_mod_action
                                                    )
                                                },
                                                onClick = {
                                                    isToolbarMenuOpen = false
                                                    showConversationActionsBottomSheet = true
                                                }
                                            )

                                            modMailUser?.let {
                                                DropdownMenuItem(
                                                    text = {
                                                        PrimaryText(
                                                            R.string.action_user_mod_action
                                                        )
                                                    },
                                                    onClick = {
                                                        isToolbarMenuOpen = false
                                                        showUserActions.value = true
                                                    }
                                                )

                                                DropdownMenuItem(
                                                    text = {
                                                        PrimaryText(
                                                            R.string.action_view_user_info
                                                        )
                                                    },
                                                    onClick = {
                                                        isToolbarMenuOpen = false
                                                        showUserInfo.value = true
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        ) {
                            triggerBackPress()
                        }
                    },
                    containerColor = Color(mCustomThemeWrapper.backgroundColor),
                ) { innerPadding ->
                    if (!isSwitchingAccount) {
                        conversation?.let {
                            ConversationDetailsView(
                                Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                                this,
                                accountName,
                                it,
                                markwon,
                                modMailMessageId,
                                refreshConversationMessagesTrigger,
                                refreshMessagesInConversation = { conversation ->
                                    viewModel.refreshMessagesInConversation(conversation)
                                },
                                sendMessageInConversation = { conversation, content, isAuthorHidden, isInternal ->
                                    viewModel.sendMessage(
                                        conversation,
                                        content,
                                        isAuthorHidden,
                                        isInternal
                                    )
                                }
                            )
                        } ?: run {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                                contentAlignment = Alignment.Center
                            ) {
                                if (loadState is DataLoadState.Loading) {
                                    CustomLoadingIndicator()
                                } else if (loadState is DataLoadState.Error) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        PrimaryText(
                                            stringResource(R.string.load_conversation_failed, (loadState as DataLoadState.Error<*>).message),
                                            textAlign = TextAlign.Center
                                        )

                                        CustomFilledButton(
                                            stringResId = R.string.retry
                                        ) {
                                            viewModel.fetchConversation(modMailId)
                                        }
                                    }
                                }
                            }
                        }

                        if (showConversationInfoSheet.value) {
                            conversation?.let {
                                ConversationInfoSheet(
                                    conversation = it,
                                    showConversationInfo = showConversationInfoSheet
                                )
                            }
                        } else if (showConversationActionsBottomSheet) {
                            CustomModalBottomSheet(onDismissRequest = { showConversationActionsBottomSheet = false }) {
                                conversation?.let {
                                    ConversationActionsSheetContent(
                                        conversation = it,
                                        onToggleArchive = {
                                            scope.launch {
                                                try {
                                                    viewModel.executeModConversationAction(
                                                        it,
                                                        if (it.isArchived) ModConversationAction.UNARCHIVE else ModConversationAction.ARCHIVE,
                                                    )

                                                    Toast.makeText(
                                                        this@ModMailSingleConversationActivity,
                                                        getString(if (it.isArchived) R.string.unarchived else R.string.archived),
                                                        Toast.LENGTH_SHORT
                                                    ).show()

                                                    it.isArchived = !it.isArchived

                                                    refreshConversationMessagesTrigger = !refreshConversationMessagesTrigger
                                                } catch (e: Exception) {
                                                    if (e is CancellationException) {
                                                        throw e
                                                    }

                                                    e.printStackTrace()

                                                    Toast.makeText(this@ModMailSingleConversationActivity, e.message?.let { message ->
                                                        getString(if (it.isArchived) R.string.unarchive_failed_with_reason else R.string.archive_failed_with_reason, message)
                                                    } ?: getString(if (it.isArchived) R.string.unarchive_failed else R.string.archive_failed), Toast.LENGTH_SHORT).show()
                                                }
                                            }

                                            showConversationActionsBottomSheet = false
                                        },
                                        onToggleHighlight = {
                                            scope.launch {
                                                try {
                                                    viewModel.executeModConversationAction(
                                                        it,
                                                        if (it.isHighlighted == true) ModConversationAction.UNHIGHLIGHT else ModConversationAction.HIGHLIGHT
                                                    )

                                                    Toast.makeText(
                                                        this@ModMailSingleConversationActivity,
                                                        getString(if (it.isHighlighted == true) R.string.unhighlighted else R.string.highlighted),
                                                        Toast.LENGTH_SHORT
                                                    ).show()

                                                    it.isHighlighted = it.isHighlighted != true && it.isHighlighted == false

                                                    refreshConversationMessagesTrigger = !refreshConversationMessagesTrigger
                                                } catch (e: Exception) {
                                                    if (e is CancellationException) {
                                                        throw e
                                                    }

                                                    e.printStackTrace()

                                                    Toast.makeText(this@ModMailSingleConversationActivity, e.message?.let { message ->
                                                        getString(if (it.isHighlighted == true) R.string.unhighlight_failed_with_reason else R.string.highlight_failed_with_reason, message)
                                                    } ?: getString(if (it.isHighlighted == true) R.string.unhighlight_failed else R.string.highlight_failed), Toast.LENGTH_SHORT).show()
                                                }
                                            }

                                            showConversationActionsBottomSheet = false
                                        },
                                        onToggleRead = {
                                            scope.launch {
                                                try {
                                                    viewModel.executeModConversationAction(
                                                        it,
                                                        if (it.isRead) ModConversationAction.UNREAD else ModConversationAction.READ
                                                    )

                                                    Toast.makeText(
                                                        this@ModMailSingleConversationActivity,
                                                        getString(if (it.isRead) R.string.unread else R.string.read),
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                } catch (e: Exception) {
                                                    if (e is CancellationException) {
                                                        throw e
                                                    }

                                                    e.printStackTrace()

                                                    Toast.makeText(this@ModMailSingleConversationActivity, e.message?.let { message ->
                                                        getString(if (it.isRead) R.string.unread_failed_with_reason else R.string.read_failed_with_reason, message)
                                                    } ?: getString(if (it.isRead) R.string.unread_failed else R.string.read_failed), Toast.LENGTH_SHORT).show()
                                                }
                                            }

                                            showConversationActionsBottomSheet = false
                                        },
                                        onToggleFilter = {
                                            scope.launch {
                                                try {
                                                    viewModel.executeModConversationAction(
                                                        it,
                                                        if (it.isFiltered) ModConversationAction.UNFILTER else ModConversationAction.FILTER
                                                    )

                                                    Toast.makeText(
                                                        this@ModMailSingleConversationActivity,
                                                        getString(if (it.isFiltered) R.string.unfiltered else R.string.filtered),
                                                        Toast.LENGTH_SHORT
                                                    ).show()

                                                    it.isFiltered = !it.isFiltered

                                                    refreshConversationMessagesTrigger = !refreshConversationMessagesTrigger
                                                } catch (e: Exception) {
                                                    if (e is CancellationException) {
                                                        throw e
                                                    }

                                                    e.printStackTrace()

                                                    Toast.makeText(this@ModMailSingleConversationActivity, e.message?.let { message ->
                                                        getString(if (it.isFiltered) R.string.unfilter_failed_with_reason else R.string.filter_failed_with_reason, message)
                                                    } ?: getString(if (it.isFiltered) R.string.unfilter_failed else R.string.filter_failed), Toast.LENGTH_SHORT).show()
                                                }
                                            }

                                            showConversationActionsBottomSheet = false
                                        }
                                    )
                                }
                            }
                        } else if (showBanBottomSheet.value) {
                            CustomModalBottomSheet(onDismissRequest = { showBanBottomSheet.value = false }) {
                                conversation?.let { conversation ->
                                    modMailUser?.let { modMailUser ->
                                        var isBanningUser by remember { mutableStateOf(false) }

                                        ModMailBanUserSheetContent(
                                            conversation = conversation,
                                            modMailUser = modMailUser,
                                            isBanningUser = isBanningUser
                                        ) { subreddit, isPermanent, duration, reason, message, modNote ->
                                            if (isBanningUser) {
                                                return@ModMailBanUserSheetContent
                                            }

                                            isBanningUser = true

                                            scope.launch {
                                                val durationInt = duration.toInt()

                                                try {
                                                    viewModel.executeUserAction(
                                                        conversation,
                                                        ModUserAction.TEMPBAN(
                                                            subreddit,
                                                            modMailUser.name,
                                                            if (isPermanent) 0 else durationInt,
                                                            message,
                                                            reason,
                                                            modNote
                                                        )
                                                    )

                                                    modMailUser.ban(durationInt, reason, isPermanent)

                                                    Toast.makeText(
                                                        this@ModMailSingleConversationActivity,
                                                        if (isPermanent) getString(R.string.banned_permanently) else getString(R.string.banned_with_duration, durationInt),
                                                        Toast.LENGTH_SHORT
                                                    ).show()

                                                    showBanBottomSheet.value = false
                                                } catch (e: Exception) {
                                                    if (e is CancellationException) {
                                                        throw e
                                                    }

                                                    e.printStackTrace()

                                                    Toast.makeText(this@ModMailSingleConversationActivity, e.message?.let { message ->
                                                        getString(R.string.ban_failed_with_reason, message)
                                                    } ?: getString(R.string.ban_failed), Toast.LENGTH_SHORT).show()
                                                }

                                                isBanningUser = false
                                            }
                                        }
                                    }
                                } ?: run {
                                    ModalBottomSheetLoadingPlaceholder()
                                }
                            }
                        } else if (showMuteBottomSheet.value) {
                            CustomModalBottomSheet(onDismissRequest = { showMuteBottomSheet.value = false }) {
                                conversation?.let { conversation ->
                                    modMailUser?.let { modMailUser ->
                                        var isMutingUser by remember { mutableStateOf(false) }

                                        ModMailMuteUserSheetContent(
                                            modMailUser = modMailUser,
                                            isMutingUser = isMutingUser
                                        ) { durationHour ->
                                            if (isMutingUser) {
                                                return@ModMailMuteUserSheetContent
                                            }

                                            isMutingUser = true

                                            scope.launch {
                                                try {
                                                    if (!viewModel.executeUserAction(
                                                            conversation,
                                                            ModUserAction.MUTE(
                                                                durationHour
                                                            )
                                                        )
                                                    ) {
                                                        modMailUser.mute(durationHour)
                                                    }

                                                    Toast.makeText(
                                                        this@ModMailSingleConversationActivity,
                                                        getString(R.string.muted_with_duration, durationHour / 24),
                                                        Toast.LENGTH_SHORT
                                                    ).show()

                                                    showMuteBottomSheet.value = false
                                                } catch (e: Exception) {
                                                    if (e is CancellationException) {
                                                        throw e
                                                    }

                                                    e.printStackTrace()

                                                    Toast.makeText(this@ModMailSingleConversationActivity, e.message?.let { message ->
                                                        getString(R.string.mute_failed_with_reason, message)
                                                    } ?: getString(R.string.mute_failed), Toast.LENGTH_SHORT).show()
                                                }

                                                isMutingUser = false
                                            }
                                        }
                                    }
                                } ?: run {
                                    ModalBottomSheetLoadingPlaceholder()
                                }
                            }
                        } else if (showUserActions.value) {
                            CustomModalBottomSheet(onDismissRequest = { showUserActions.value = false }) {
                                conversation?.let { conversation ->
                                    modMailUser?.let {
                                        ModMailUserActionsSheetContent(
                                            modMailUser = it,
                                            toggleBan = {
                                                if (!it.isBanned()) {
                                                    showUserActions.value = false
                                                    showBanBottomSheet.value = true
                                                    return@ModMailUserActionsSheetContent
                                                }

                                                scope.launch {
                                                    try {
                                                        if (!viewModel.executeUserAction(
                                                                conversation,
                                                                ModUserAction.UNBAN
                                                            )) {
                                                            it.unban()
                                                        }

                                                        Toast.makeText(
                                                            this@ModMailSingleConversationActivity,
                                                            getString(R.string.unbanned),
                                                            Toast.LENGTH_SHORT
                                                        ).show()

                                                        refreshConversationMessagesTrigger = !refreshConversationMessagesTrigger
                                                    } catch (e: Exception) {
                                                        if (e is CancellationException) {
                                                            throw e
                                                        }

                                                        e.printStackTrace()

                                                        Toast.makeText(this@ModMailSingleConversationActivity, e.message?.let { message ->
                                                            getString(R.string.unban_failed_with_reason, message)
                                                        } ?: getString(R.string.unban_failed), Toast.LENGTH_SHORT).show()
                                                    }
                                                }

                                                showUserActions.value = false
                                            },
                                            toggleMute = {
                                                if (!it.isMuted()) {
                                                    showUserActions.value = false
                                                    showMuteBottomSheet.value = true
                                                    return@ModMailUserActionsSheetContent
                                                }

                                                scope.launch {
                                                    try {
                                                        if (!viewModel.executeUserAction(
                                                                conversation,
                                                                ModUserAction.UNMUTE
                                                            )) {
                                                            it.unmute()
                                                        }

                                                        Toast.makeText(
                                                            this@ModMailSingleConversationActivity,
                                                            getString(R.string.unmuted),
                                                            Toast.LENGTH_SHORT
                                                        ).show()

                                                        refreshConversationMessagesTrigger = !refreshConversationMessagesTrigger
                                                    } catch (e: Exception) {
                                                        if (e is CancellationException) {
                                                            throw e
                                                        }

                                                        e.printStackTrace()

                                                        Toast.makeText(this@ModMailSingleConversationActivity, e.message?.let { message ->
                                                            getString(R.string.unmute_failed_with_reason, message)
                                                        } ?: getString(R.string.unmute_failed), Toast.LENGTH_SHORT).show()
                                                    }
                                                }

                                                showUserActions.value = false
                                            },
                                            toggleApproval = {
                                                scope.launch {
                                                    try {
                                                        if (!viewModel.executeUserAction(
                                                                conversation,
                                                                if (it.isApproved()) ModUserAction.DISAPPROVE else ModUserAction.APPROVE
                                                            )) {
                                                            it.setApproved(!it.isApproved())

                                                            Toast.makeText(
                                                                this@ModMailSingleConversationActivity,
                                                                getString(if (it.isApproved()) R.string.approved else R.string.disapproved),
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        } else {
                                                            // Still the old modMailUser, no new approval info.
                                                            Toast.makeText(
                                                                this@ModMailSingleConversationActivity,
                                                                getString(if (it.isApproved()) R.string.disapproved else R.string.approved),
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        }

                                                        refreshConversationMessagesTrigger = !refreshConversationMessagesTrigger
                                                    } catch (e: Exception) {
                                                        if (e is CancellationException) {
                                                            throw e
                                                        }

                                                        e.printStackTrace()

                                                        Toast.makeText(this@ModMailSingleConversationActivity, e.message?.let { message ->
                                                            getString(if (it.isApproved()) R.string.disapprove_failed_with_reason else R.string.approve_failed_with_reason, message)
                                                        } ?: getString(if (it.isApproved()) R.string.disapprove_failed else R.string.approve_failed), Toast.LENGTH_SHORT).show()
                                                    }
                                                }

                                                showUserActions.value = false
                                            }
                                        )
                                    } ?: run {
                                        ModalBottomSheetLoadingPlaceholder()
                                    }
                                }
                            }
                        } else if (showUserInfo.value) {
                            conversation?.let { conversation ->
                                CustomModalBottomSheet(onDismissRequest = { showUserInfo.value = false }) {
                                    modMailUser?.let { modMailUser ->
                                        val userData by viewModel.userData.collectAsStateWithLifecycle()

                                        val markwonAdapter = remember {
                                            MarkdownUtils.createCustomTablesAdapter(this@ModMailSingleConversationActivity)
                                        }

                                        LaunchedEffect(Unit) {
                                            viewModel.loadUserData(modMailUser.name)
                                        }

                                        ModMailUserInfoSheetContent(
                                            conversation = conversation,
                                            modMailUser = modMailUser,
                                            userData = userData,
                                            markwon = markwon,
                                            markwonAdapter = markwonAdapter,
                                            timeFormatPattern = mTimeFormatPattern,
                                            showUserInfo = showUserInfo
                                        )
                                    } ?: run {
                                        ModalBottomSheetLoadingPlaceholder()
                                    }
                                }
                            }
                        }
                    } else {
                        EmptyPage()
                    }
                }
            }
        }

        if (newAccountName == null && viewModel.conversation.value == null) {
            viewModel.fetchConversation(modMailId)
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
}