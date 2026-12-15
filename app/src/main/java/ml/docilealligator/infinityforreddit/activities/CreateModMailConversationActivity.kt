package ml.docilealligator.infinityforreddit.activities

import android.R.attr.bottom
import android.R.attr.right
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBarDefaults.enterAlwaysScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import com.bumptech.glide.request.RequestOptions
import jp.wasabeef.glide.transformations.RoundedCornersTransformation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ml.docilealligator.infinityforreddit.Infinity
import ml.docilealligator.infinityforreddit.R
import ml.docilealligator.infinityforreddit.activities.ModMailSingleConversationActivity.Companion.startModMailSingleConversationActivity
import ml.docilealligator.infinityforreddit.adapters.MarkdownBottomBarRecyclerViewAdapter
import ml.docilealligator.infinityforreddit.customtheme.CustomThemeWrapper
import ml.docilealligator.infinityforreddit.customviews.LinearLayoutManagerBugFixed
import ml.docilealligator.infinityforreddit.customviews.compose.AppTheme
import ml.docilealligator.infinityforreddit.customviews.compose.CustomCircularWavyProgressIndicator
import ml.docilealligator.infinityforreddit.customviews.compose.CustomHorizontalDivider
import ml.docilealligator.infinityforreddit.customviews.compose.CustomIconButton
import ml.docilealligator.infinityforreddit.customviews.compose.CustomLoadingIndicator
import ml.docilealligator.infinityforreddit.customviews.compose.CustomModalBottomSheet
import ml.docilealligator.infinityforreddit.customviews.compose.CustomPositiveTextButton
import ml.docilealligator.infinityforreddit.customviews.compose.CustomScaffold
import ml.docilealligator.infinityforreddit.customviews.compose.CustomSpinner
import ml.docilealligator.infinityforreddit.customviews.compose.CustomTextField
import ml.docilealligator.infinityforreddit.customviews.compose.defaultTextFieldShape
import ml.docilealligator.infinityforreddit.customviews.compose.LocalTypography
import ml.docilealligator.infinityforreddit.customviews.compose.ObserveKeyboardAnimationEnd
import ml.docilealligator.infinityforreddit.customviews.compose.PrimaryText
import ml.docilealligator.infinityforreddit.customviews.compose.SecondaryText
import ml.docilealligator.infinityforreddit.customviews.compose.SwitchRow
import ml.docilealligator.infinityforreddit.customviews.compose.ToolbarIcon
import ml.docilealligator.infinityforreddit.database.RedditDataRoomDatabase
import ml.docilealligator.infinityforreddit.events.SwitchAccountEvent
import ml.docilealligator.infinityforreddit.extensions.getSelectionStart
import ml.docilealligator.infinityforreddit.extensions.pxToDp
import ml.docilealligator.infinityforreddit.moderation.modmail.Conversation
import ml.docilealligator.infinityforreddit.repositories.CreateModMailConversationRepository
import ml.docilealligator.infinityforreddit.state.ActionState
import ml.docilealligator.infinityforreddit.thing.SelectThingReturnKey
import ml.docilealligator.infinityforreddit.utils.bindEditTextWithItemClickListener
import ml.docilealligator.infinityforreddit.viewmodels.ConversationType
import ml.docilealligator.infinityforreddit.viewmodels.CreateModMailConversationViewModel
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import retrofit2.Retrofit
import javax.inject.Inject
import javax.inject.Named
import kotlin.time.Duration.Companion.seconds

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
    lateinit var viewModel: CreateModMailConversationViewModel

    companion object {
        fun startCreateModMailConversationActivity(context: Context) {
            context.startActivity(Intent(context, CreateModMailConversationActivity::class.java))
        }
    }

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalGlideComposeApi::class)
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

        viewModel = ViewModelProvider.create(this, CreateModMailConversationViewModel.Factory(
            mOauthRetrofit, accessToken!!,
            CreateModMailConversationRepository(mOauthRetrofit, accessToken!!)))[CreateModMailConversationViewModel::class]

        val windowInsetsController = WindowInsetsControllerCompat(window, window.decorView)
        windowInsetsController.isAppearanceLightStatusBars = customThemeWrapper.isLightStatusBar

        setContent {
            AppTheme(customThemeWrapper.themeType, mSharedPreferences) {
                val subreddit by viewModel.subreddit.collectAsStateWithLifecycle()
                val conversationTo by viewModel.conversationTo.collectAsStateWithLifecycle()
                val subject by viewModel.subject.collectAsStateWithLifecycle()
                var bodyTextFieldValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
                    mutableStateOf(TextFieldValue())
                }
                val isAuthorHidden by viewModel.isAuthorHidden.collectAsStateWithLifecycle()
                val conversationType by viewModel.conversationType.collectAsStateWithLifecycle()
                val isStateSpinnerShownState = remember { mutableStateOf(false) }
                var showSelectModeratedSubredditSheet by remember { mutableStateOf(false) }
                val creationState by viewModel.creationState.collectAsStateWithLifecycle()

                val snackbarHostState = remember { SnackbarHostState() }

                var fromTextWidth by remember { mutableIntStateOf(0) }
                var conversationToSpinnerHeight by remember { mutableIntStateOf(0) }
                var markdownToolbarHeight by remember { mutableIntStateOf(0) }

                val adapter = remember {
                    MarkdownBottomBarRecyclerViewAdapter(
                        mCustomThemeWrapper,
                        object : MarkdownBottomBarRecyclerViewAdapter.ItemClickListener {
                            override fun onClick(item: Int) {
                                bindEditTextWithItemClickListener(this@CreateModMailConversationActivity, bodyTextFieldValue, item) {
                                    bodyTextFieldValue = it
                                }
                            }

                            override fun onUploadImage() {

                            }
                        })
                }

                val bodyBringIntoViewRequester = remember { BringIntoViewRequester() }
                var bodyTextLayoutResult by remember {
                    mutableStateOf<TextLayoutResult?>(null)
                }
                var isBodyTextFieldFocused by remember { mutableStateOf(false) }
                val density = LocalDensity.current
                var keyboardIsVisible by remember { mutableStateOf(false) }

                val scope = rememberCoroutineScope()

                fun createModMail() {
                    subreddit?.let {
                        val errorMessage = if (conversationTo.isEmpty()) {
                            getString(R.string.mod_mail_recipient_required)
                        } else if (subject.isEmpty()) {
                            getString(R.string.mod_mail_subject_required)
                        } else {
                            null
                        }
                        errorMessage?.let {
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(it)
                            }
                        } ?: run {
                            viewModel.createModMailConversation(it)
                        }
                    } ?: run {
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(getString(R.string.select_a_subreddit))
                        }
                    }
                }

                val conversationToUserLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                    if (result.resultCode == RESULT_OK) {
                        val returnIntent = result.data
                        returnIntent?.extras?.let { extras ->
                            extras.getString(SelectThingReturnKey.RETURN_EXTRA_SUBREDDIT_OR_USER_NAME)?.let {
                                viewModel.setConversationTo(it)
                            }
                        }
                    }
                }

                val conversationToSubredditLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                    if (result.resultCode == RESULT_OK) {
                        val returnIntent = result.data
                        returnIntent?.extras?.let { extras ->
                            extras.getString(SelectThingReturnKey.RETURN_EXTRA_SUBREDDIT_OR_USER_NAME)?.let {
                                viewModel.setConversationTo(it)
                            }
                        }
                    }
                }

                val markdownPreviewLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                    if (result.resultCode == RESULT_OK) {
                        createModMail()
                    }
                }

                fun scrollToBodyTextField() {
                    bodyTextLayoutResult?.let {
                        val cursorRect = it.getCursorRect(bodyTextFieldValue.getSelectionStart()) // Get Text Field cursor position
                        val expandedRect = Rect(
                            left = cursorRect.left,
                            top = cursorRect.top,
                            right = cursorRect.right,
                            bottom = cursorRect.bottom + with (density) { 24.dp.toPx() }
                        )
                        scope.launch {
                            bodyBringIntoViewRequester.bringIntoView(expandedRect) // Scroll to Text Field cursor position by typing
                        }
                    }
                }

                LaunchedEffect(bodyTextFieldValue.selection, isBodyTextFieldFocused, keyboardIsVisible) {
                    if (isBodyTextFieldFocused && keyboardIsVisible) {
                        scrollToBodyTextField()
                    }
                }

                LaunchedEffect(creationState) {
                    if (creationState is ActionState.Success<Conversation>) {
                        (creationState as ActionState.Success<Conversation>).data.id?.let {
                            startModMailSingleConversationActivity(
                                this@CreateModMailConversationActivity,
                                it
                            )
                        }
                    } else if (creationState is ActionState.Error) {
                        snackbarHostState.showSnackbar((creationState as ActionState.Error).error.getFullErrorMessage(
                            this@CreateModMailConversationActivity,
                            R.string.create_mod_mail_conversation_failed_with_reason
                        ))
                    } else if (creationState is ActionState.Running) {
                        snackbarHostState.showSnackbar(this@CreateModMailConversationActivity.getString(R.string.creating_mod_mail_conversation))
                    }
                }

                ObserveKeyboardAnimationEnd { isVisible ->
                    keyboardIsVisible = isVisible
                }

                CustomScaffold(
                    modifier = Modifier.imePadding(),
                    titleStringResId = R.string.create_mod_mail_conversation_activity_label,
                    isImmersiveInterfaceEnabled = isImmersiveInterfaceEnabled,
                    windowInsetsController = windowInsetsController,
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState)
                    },
                    actions = {
                        IconButton(onClick = {
                            markdownPreviewLauncher.launch(
                                Intent(
                                    this@CreateModMailConversationActivity,
                                    FullMarkdownActivity::class.java
                                ).apply {
                                    putExtra(FullMarkdownActivity.EXTRA_MARKDOWN, bodyTextFieldValue.text)
                                    putExtra(FullMarkdownActivity.EXTRA_SUBMIT, true)
                                })
                        }) {
                            ToolbarIcon(
                                drawableId = R.drawable.ic_preview_day_night_24dp,
                                contentDescription = stringResource(R.string.content_description_preview_button)
                            )
                        }

                        IconButton(onClick = {
                            createModMail()
                        }) {
                            ToolbarIcon(
                                drawableId = R.drawable.ic_send_rounded_24dp,
                                contentDescription = stringResource(R.string.content_description_send_button)
                            )
                        }
                    },
                    triggerBackPress = this::triggerBackPress
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(bottom = markdownToolbarHeight.pxToDp())
                                .align(Alignment.TopStart)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Row {
                                SecondaryText(
                                    R.string.to,
                                    modifier = Modifier
                                        .padding(vertical = 16.dp)
                                        .padding(start = 16.dp)
                                        .width(fromTextWidth.pxToDp())
                                        .height(conversationToSpinnerHeight.pxToDp())
                                        .wrapContentHeight(),
                                    textAlign = TextAlign.End
                                )

                                Column {
                                    CustomSpinner(
                                        modifier = Modifier
                                            .padding(16.dp)
                                            .onGloballyPositioned {
                                                conversationToSpinnerHeight = it.size.height
                                            },
                                        isSpinnerShownState = isStateSpinnerShownState,
                                        spinnerButtonText = conversationType.title,
                                        options = ConversationType.entries,
                                        optionName = { conversationType ->
                                            conversationType.title
                                        }
                                    ) {
                                        viewModel.setConversationType(it)
                                        viewModel.setConversationTo("")
                                        if (it == ConversationType.INTERNAL) {
                                            viewModel.setIsAuthorHidden(false)
                                        }
                                    }

                                    AnimatedVisibility(conversationType != ConversationType.INTERNAL) {
                                        Column {
                                            Row(
                                                modifier = Modifier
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
                                                    singleLine = true,
                                                    shape = defaultTextFieldShape()
                                                ) {
                                                    viewModel.setConversationTo(it)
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
                                                viewModel.setIsAuthorHidden(!isAuthorHidden)
                                            }
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .clickable {
                                        showSelectModeratedSubredditSheet = true
                                    }
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SecondaryText(
                                    R.string.from,
                                    modifier = Modifier
                                        .onGloballyPositioned {
                                            fromTextWidth = it.size.width
                                        }
                                )

                                subreddit?.let {
                                    Spacer(modifier = Modifier.width(16.dp))

                                    GlideImage(
                                        modifier = Modifier
                                            .size(36.dp),
                                        model = it.communityIcon,
                                        failure = placeholder(R.drawable.subreddit_default_icon),
                                        contentDescription = stringResource(R.string.content_description_subreddit_icon)
                                    ) {
                                        it.apply(RequestOptions.bitmapTransform(RoundedCornersTransformation(72, 0)))
                                    }
                                }

                                PrimaryText(
                                    subreddit?.displayName ?: stringResource(R.string.choose_a_subreddit),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 16.dp),
                                )
                            }

                            CustomHorizontalDivider()

                            Spacer(modifier = Modifier.height(16.dp))

                            CustomTextField(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp)
                                    .padding(horizontal = 16.dp),
                                value = subject,
                                placeholder = stringResource(R.string.subject),
                                maxLines = 3,
                                shape = defaultTextFieldShape(),
                                maxChar = 100
                            ) {
                                viewModel.setSubject(it)
                            }

                            CustomTextField(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .bringIntoViewRequester(bodyBringIntoViewRequester)
                                    .padding(bottom = 16.dp)
                                    .padding(horizontal = 16.dp)
                                    .onFocusChanged {
                                        isBodyTextFieldFocused = it.isFocused
                                    },
                                value = bodyTextFieldValue,
                                placeholder = stringResource(R.string.content),
                                minLines = 10,
                                shape = defaultTextFieldShape(),
                                onTextLayout = {
                                    bodyTextLayoutResult = it
                                    scrollToBodyTextField()
                                }
                            ) {
                                bodyTextFieldValue = it
                                viewModel.setBody(it.text)
                            }
                        }

                        AndroidView(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp)
                                .align(Alignment.BottomStart)
                                .onGloballyPositioned {
                                    markdownToolbarHeight = it.size.height
                                },
                            factory = { context ->
                                // Creates view
                                RecyclerView(context).apply {
                                    isNestedScrollingEnabled = false
                                    layoutManager = LinearLayoutManagerBugFixed(
                                        this@CreateModMailConversationActivity,
                                        LinearLayoutManager.HORIZONTAL, true
                                    ).setStackFromEndAndReturnCurrentObject()
                                    this.adapter = adapter
                                }
                            },
                            update = { view ->
                                // View's been inflated or state read in this block has been updated
                                // Add logic here if necessary

                                // As selectedItem is read here, AndroidView will recompose
                                // whenever the state changes
                                // Example of Compose -> View communication
                            }
                        )
                    }

                    if (showSelectModeratedSubredditSheet) {
                        val moderatedSubreddits by viewModel.moderatedSubreddits.collectAsStateWithLifecycle()
                        val isLoadingModeratedSubreddits by viewModel.isLoadingModeratedSubreddits.collectAsStateWithLifecycle()

                        LaunchedEffect(Unit) {
                            if (moderatedSubreddits == null) {
                                viewModel.loadModeratedSubreddits()
                            }
                        }

                        CustomModalBottomSheet(onDismissRequest = { showSelectModeratedSubredditSheet = false }) {
                            LazyColumn(
                                modifier = Modifier.weight(1f)
                            ) {
                                item {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        PrimaryText(
                                            stringResource(R.string.moderated_subreddits),
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(end = 16.dp),
                                            fontSize = LocalTypography.current.fontSize.size18,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Box(
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CustomCircularWavyProgressIndicator(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .alpha(if (isLoadingModeratedSubreddits && moderatedSubreddits != null) 1f else 0f)
                                            )

                                            CustomPositiveTextButton(
                                                stringResId = R.string.refresh,
                                                modifier = Modifier.alpha(if (!isLoadingModeratedSubreddits && moderatedSubreddits != null) 1f else 0f)
                                            ) {
                                                viewModel.loadModeratedSubreddits()
                                            }
                                        }
                                    }
                                }

                                moderatedSubreddits?.let {
                                    items(
                                        count = it.size,
                                        contentType = { _ -> 1 },
                                        key = { index -> index }
                                    ) { index: Int ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    showSelectModeratedSubredditSheet = false
                                                    viewModel.setSubreddit(it[index])
                                                }
                                                .padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            GlideImage(
                                                modifier = Modifier
                                                    .size(36.dp),
                                                model = it[index].communityIcon,
                                                failure = placeholder(R.drawable.subreddit_default_icon),
                                                contentDescription = stringResource(R.string.content_description_subreddit_icon)
                                            ) {
                                                it.apply(RequestOptions.bitmapTransform(RoundedCornersTransformation(72, 0)))
                                            }

                                            PrimaryText(
                                                it[index].name,
                                                modifier = Modifier.padding(horizontal = 16.dp)
                                            )
                                        }
                                    }
                                } ?: run {
                                    if (isLoadingModeratedSubreddits) {
                                        item {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(16.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                CustomLoadingIndicator()
                                            }
                                        }
                                    }
                                }
                            }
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
}

/*
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ScrollOnCursorClick(
    textFieldValue: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier
) {
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val coroutineScope = rememberCoroutineScope()
    var lastLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    fun scrollToSelectionStart(value: TextFieldValue, layout: TextLayoutResult?) {
        val currentLayout = layout ?: return
        val maxIndex = currentLayout.layoutInput.text.length
        val offset = value.selection.start.coerceIn(0, maxIndex)
        val rect = currentLayout.getCursorRect(offset)

        coroutineScope.launch {
            bringIntoViewRequester.bringIntoView(rect)
        }
    }

    TextField(
        value = textFieldValue,
        onValueChange = { newValue ->
            val selectionChanged = newValue.selection.start != textFieldValue.selection.start
            onValueChange(newValue)
            if (selectionChanged || newValue.text != textFieldValue.text) {
                scrollToSelectionStart(newValue, lastLayoutResult)
            }
        },
        onTextLayout = { layoutResult ->
            lastLayoutResult = layoutResult
            scrollToSelectionStart(textFieldValue, layoutResult)
        },
        modifier = modifier
            .bringIntoViewRequester(bringIntoViewRequester)
            .onFocusChanged { focusState ->
                if (focusState.isFocused) {
                    scrollToSelectionStart(textFieldValue, lastLayoutResult)
                }
            }
    )
}*/
