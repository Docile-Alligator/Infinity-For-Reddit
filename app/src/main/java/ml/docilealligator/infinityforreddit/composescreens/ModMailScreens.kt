package ml.docilealligator.infinityforreddit.composescreens

import android.app.Activity.RESULT_OK
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults.LoadingIndicator
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.core.text.isDigitsOnly
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import com.bumptech.glide.request.RequestOptions
import io.noties.markwon.Markwon
import jp.wasabeef.glide.transformations.RoundedCornersTransformation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ml.docilealligator.infinityforreddit.R
import ml.docilealligator.infinityforreddit.activities.BaseActivity
import ml.docilealligator.infinityforreddit.activities.FullMarkdownActivity
import ml.docilealligator.infinityforreddit.activities.LinkResolverActivity
import ml.docilealligator.infinityforreddit.activities.ViewSubredditDetailActivity
import ml.docilealligator.infinityforreddit.activities.ViewUserDetailActivity
import ml.docilealligator.infinityforreddit.adapters.MarkdownBottomBarRecyclerViewAdapter
import ml.docilealligator.infinityforreddit.customviews.LinearLayoutManagerBugFixed
import ml.docilealligator.infinityforreddit.customviews.compose.CustomCircularWavyProgressIndicator
import ml.docilealligator.infinityforreddit.customviews.compose.CustomFilledButton
import ml.docilealligator.infinityforreddit.customviews.compose.CustomHorizontalDivider
import ml.docilealligator.infinityforreddit.customviews.compose.CustomIconButton
import ml.docilealligator.infinityforreddit.customviews.compose.CustomModalBottomSheet
import ml.docilealligator.infinityforreddit.customviews.compose.CustomSpinner
import ml.docilealligator.infinityforreddit.customviews.compose.CustomTextButton
import ml.docilealligator.infinityforreddit.customviews.compose.CustomTextField
import ml.docilealligator.infinityforreddit.customviews.compose.FilledLoadingButton
import ml.docilealligator.infinityforreddit.customviews.compose.IconTextRowButton
import ml.docilealligator.infinityforreddit.customviews.compose.LocalAppTheme
import ml.docilealligator.infinityforreddit.customviews.compose.LocalTypography
import ml.docilealligator.infinityforreddit.customviews.compose.PrimaryIcon
import ml.docilealligator.infinityforreddit.customviews.compose.PrimaryText
import ml.docilealligator.infinityforreddit.customviews.compose.SecondaryText
import ml.docilealligator.infinityforreddit.customviews.compose.SendMessageIconButton
import ml.docilealligator.infinityforreddit.customviews.compose.SubredditText
import ml.docilealligator.infinityforreddit.customviews.compose.UserText
import ml.docilealligator.infinityforreddit.customviews.compose.shimmer.ShimmerContainer
import ml.docilealligator.infinityforreddit.customviews.compose.shimmer.ShimmerSurface
import ml.docilealligator.infinityforreddit.markdown.CustomMarkwonAdapter
import ml.docilealligator.infinityforreddit.markdown.MarkdownUtils
import ml.docilealligator.infinityforreddit.moderation.modmail.Conversation
import ml.docilealligator.infinityforreddit.moderation.modmail.ModAction
import ml.docilealligator.infinityforreddit.moderation.modmail.ModMailRecentComment
import ml.docilealligator.infinityforreddit.moderation.modmail.ModMailUser
import ml.docilealligator.infinityforreddit.moderation.modmail.ModMessage
import ml.docilealligator.infinityforreddit.moderation.modmail.RecentConvo
import ml.docilealligator.infinityforreddit.state.DataLoadState
import ml.docilealligator.infinityforreddit.user.UserData
import ml.docilealligator.infinityforreddit.utils.Utils
import ml.docilealligator.infinityforreddit.utils.bindEditTextWithItemClickListener
import ml.docilealligator.infinityforreddit.utils.getFormattedTime
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ConversationDetailsView(
    modifier: Modifier = Modifier,
    activity: BaseActivity,
    accountName: String,
    conversation: Conversation,
    markwon: Markwon,
    modMailItemIdToScrollTo: String?,
    refreshConversationMessagesTrigger: Boolean,
    refreshMessagesInConversation: suspend (conversation: Conversation) -> Unit,
    sendMessageInConversation: suspend (
        conversation: Conversation,
        content: String,
        isAuthorHidden: Boolean,
        isInternal: Boolean
    ) -> Unit
) {
    val pullToRefreshState: PullToRefreshState = rememberPullToRefreshState()
    var refreshState by remember { mutableStateOf<DataLoadState<Unit>>(DataLoadState.Idle) }
    var newMessageTextFieldValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }
    var roleMenuExpanded by remember { mutableStateOf(false) }
    // Reply as subreddit if true
    var isAuthorHidden by remember { mutableStateOf(true) }
    // Reply as mods only if true
    var isInternal by remember { mutableStateOf(false) }
    var isSendingMessage by remember { mutableStateOf(false) }
    val lazyColumnScrollState = rememberLazyListState()

    var isInitial by remember { mutableStateOf(true) }

    var processedModMailItemIdToScrollTo by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    var highlightedModMailItemId by remember {
        mutableStateOf<String?>(null)
    }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val adapter = remember {
        MarkdownBottomBarRecyclerViewAdapter(
            activity.customThemeWrapper,
            object : MarkdownBottomBarRecyclerViewAdapter.ItemClickListener {
                override fun onClick(item: Int) {
                    bindEditTextWithItemClickListener(activity, newMessageTextFieldValue, item) {
                        newMessageTextFieldValue = it
                    }
                }

                override fun onUploadImage() {

                }
            })
    }

    suspend fun refresh() {
        if (refreshState != DataLoadState.Loading) {
            refreshState = DataLoadState.Loading

            try {
                refreshMessagesInConversation(conversation)
                refreshState = DataLoadState.Success(Unit)
            } catch (e: Exception) {
                refreshState = DataLoadState.Error(e.message ?: context.getString(R.string.refresh_conversation_failed))
            }
        }
    }

    fun sendMessage() {
        if (!isSendingMessage) {
            isSendingMessage = true

            scope.launch {
                try {
                    sendMessageInConversation(
                        conversation,
                        newMessageTextFieldValue.text,
                        isAuthorHidden,
                        isInternal
                    )
                } catch (e: Exception) {
                    if (e !is CancellationException) {
                        Toast.makeText(context, e.message?.let {
                            context.getString(R.string.could_not_send_message_with_reason, it)
                        } ?: context.getString(R.string.could_not_send_message), Toast.LENGTH_SHORT).show()

                        e.printStackTrace()
                    } else {
                        throw e
                    }
                }

                newMessageTextFieldValue = newMessageTextFieldValue.copy(
                    text = ""
                )

                isSendingMessage = false

                refresh()
            }
        }
    }

    val markdownPreviewLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            sendMessage()
        }
    }

    if (!conversation.isUpdated) {
        LaunchedEffect(conversation.id) {
            refresh()
        }
    }

    LaunchedEffect(conversation.modMailItems.size) {
        lazyColumnScrollState.animateScrollToItem(conversation.modMailItems.size - 1)
    }

    LaunchedEffect(refreshConversationMessagesTrigger) {
        if (isInitial) {
            isInitial = false
            return@LaunchedEffect
        }

        refresh()
    }

    LaunchedEffect(modMailItemIdToScrollTo, conversation.modMailItems) {
        if (modMailItemIdToScrollTo == null) {
            return@LaunchedEffect
        }

        if (modMailItemIdToScrollTo == processedModMailItemIdToScrollTo) {
            return@LaunchedEffect
        }

        val index = conversation.modMailItems.indexOfFirst {
            it.id == modMailItemIdToScrollTo
        }

        if (index < 0) {
            return@LaunchedEffect
        }

        processedModMailItemIdToScrollTo = modMailItemIdToScrollTo

        lazyColumnScrollState.scrollToItem(index)

        highlightedModMailItemId = modMailItemIdToScrollTo

        delay(2.seconds)

        if (highlightedModMailItemId == modMailItemIdToScrollTo) {
            highlightedModMailItemId = null
        }
    }

    Column(
        modifier = modifier
    ) {
        PullToRefreshBox(
            modifier = Modifier.weight(1f),
            isRefreshing = refreshState == DataLoadState.Loading,
            onRefresh = {
                scope.launch {
                    refresh()
                }
            },
            state = pullToRefreshState,
            indicator = {
                LoadingIndicator(
                    modifier = Modifier.align(Alignment.TopCenter),
                    isRefreshing = refreshState == DataLoadState.Loading,
                    state = pullToRefreshState,
                    containerColor = Color(LocalAppTheme.current.circularProgressBarBackground),
                    color = Color(LocalAppTheme.current.colorAccent),
                    elevation = 4.dp
                )
            }
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .clipToBounds(),
                state = lazyColumnScrollState
            ) {
                items(count = conversation.modMailItems.size, key = { index -> conversation.modMailItems[index].id ?: index }) { index: Int ->
                    when (conversation.modMailItems[index]) {
                        is ModMessage -> {
                            MessageView(
                                conversation,
                                conversation.modMailItems[index] as ModMessage,
                                markwon,
                                highlightedModMailItemId == conversation.modMailItems[index].id
                            )
                        }
                        is ModAction -> {
                            ModActionView(
                                conversation,
                                conversation.modMailItems[index] as ModAction,
                                highlightedModMailItemId == conversation.modMailItems[index].id
                            )
                        }
                    }
                }
            }
        }

        Row (
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    CustomTextButton(
                        text = if (isInternal) {
                            stringResource(R.string.mods_only)
                        } else if (isAuthorHidden) {
                            conversation.owner?.displayName?.let {
                                stringResource(R.string.mod_mail_reply_as, "r/$it")
                            } ?: stringResource(R.string.mod_mail_reply_as_subreddit)
                        } else {
                            stringResource(
                                R.string.mod_mail_reply_as,
                                "u/$accountName"
                            )
                        },
                        textColor = Color(if (isInternal) {
                            LocalAppTheme.current.primaryTextColor
                        } else if (isAuthorHidden) {
                            LocalAppTheme.current.subreddit
                        } else {
                            LocalAppTheme.current.username
                        }),
                    ) {
                        roleMenuExpanded = true
                    }

                    DropdownMenu(
                        expanded = roleMenuExpanded,
                        containerColor = Color(LocalAppTheme.current.backgroundColor),
                        onDismissRequest = { roleMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                SubredditText(
                                    conversation.owner?.displayName?.let {
                                        stringResource(R.string.mod_mail_reply_as, "r/$it")
                                    } ?: stringResource(R.string.mod_mail_reply_as_subreddit)
                                )
                            },
                            onClick = {
                                isAuthorHidden = true
                                isInternal = false

                                roleMenuExpanded = false
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                UserText(
                                    stringResource(R.string.mod_mail_reply_as, "u/$accountName")
                                )
                            },
                            onClick = {
                                isAuthorHidden = false
                                isInternal = false

                                roleMenuExpanded = false
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                PrimaryText(
                                    R.string.mods_only
                                )
                            },
                            onClick = {
                                isAuthorHidden = false
                                isInternal = true

                                roleMenuExpanded = false
                            }
                        )
                    }
                }
            }

            CustomIconButton(
                drawableId = R.drawable.ic_preview_day_night_24dp,
                contentDescription = stringResource(R.string.content_description_preview_button)
            ) {
                markdownPreviewLauncher.launch(
                    Intent(
                        context,
                        FullMarkdownActivity::class.java
                    ).apply {
                        putExtra(FullMarkdownActivity.EXTRA_MARKDOWN, newMessageTextFieldValue.text)
                        putExtra(FullMarkdownActivity.EXTRA_SUBMIT, true)
                    })
            }
        }

        CustomTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .padding(horizontal = 16.dp),
            value = newMessageTextFieldValue,
            placeholder = stringResource(R.string.new_mod_mail_message_hint),
            maxLines = 3,
            trailingIcon = {
                if (isSendingMessage) {
                    CustomCircularWavyProgressIndicator(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(28.dp)
                    )
                } else {
                    SendMessageIconButton(
                        modifier = Modifier
                            .padding(end = 8.dp)
                    ) {
                        sendMessage()
                    }
                }
            },
            shape = RoundedCornerShape(16.dp)
        ) {
            if (!isSendingMessage) {
                newMessageTextFieldValue = it
            }
        }

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            factory = { context ->
                // Creates view
                RecyclerView(context).apply {
                    isNestedScrollingEnabled = false
                    layoutManager = LinearLayoutManagerBugFixed(
                        context,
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
}

@Composable
fun MessageView(
    conversation: Conversation,
    message: ModMessage,
    markwon: Markwon,
    isHighlighted: Boolean
) {
    val context = LocalContext.current

    val markwonAdapter = remember {
        MarkdownUtils.createCustomTablesAdapter(context as BaseActivity)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isHighlighted) Color(LocalAppTheme.current.unreadMessageBackgroundColor) else Color.Transparent)
            .padding(top = 16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            message.author?.name?.let {
                Column(
                    modifier = Modifier
                        .weight(1f)
                ) {
                    UserText(
                        it,
                        modifier = Modifier
                            .clickable {
                                if (it != "[deleted]") {
                                    context.startActivity(
                                        Intent(
                                            context,
                                            ViewUserDetailActivity::class.java
                                        ).apply {
                                            putExtra(
                                                ViewUserDetailActivity.EXTRA_USER_NAME_KEY,
                                                it
                                            )
                                        }
                                    )
                                }
                            }
                            .padding(horizontal = 16.dp)
                    )

                    if (message.author?.isHidden == true) {
                        SubredditText(
                            "As r/${conversation.owner?.displayName}",
                            modifier = Modifier
                                .clickable {
                                    context.startActivity(
                                        Intent(
                                            context,
                                            ViewSubredditDetailActivity::class.java
                                        ).apply {
                                            putExtra(
                                                ViewSubredditDetailActivity.EXTRA_SUBREDDIT_NAME_KEY,
                                                conversation.owner?.displayName
                                            )
                                        }
                                    )
                                }
                                .padding(horizontal = 16.dp),
                            fontSize = LocalTypography.current.fontSize.size12
                        )
                    }
                }
            } ?: run {
                Spacer(modifier = Modifier.weight(1f))
            }

            if (message.isInternal == true) {
                PrimaryText(
                    R.string.mods_only,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    textAlign = TextAlign.Center
                )
            }

            if (message.dateUTC > 0) {
                SecondaryText(
                    Utils.getElapsedTime(context, message.dateUTC),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    textAlign = TextAlign.End
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
        }

        message.bodyMarkdown?.let {
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                factory = { context ->
                    markwonAdapter.setMarkdown(markwon, it)
                    // Creates view
                    RecyclerView(context).apply {
                        isNestedScrollingEnabled = false
                        layoutManager = LinearLayoutManagerBugFixed(context)
                        adapter = markwonAdapter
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

        CustomHorizontalDivider(modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
fun ModActionView(
    conversation: Conversation,
    modAction: ModAction,
    isHighlighted: Boolean
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isHighlighted) Color(LocalAppTheme.current.unreadMessageBackgroundColor) else Color.Transparent)
            .padding(top = 16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            modAction.author?.name?.let {
                Column(
                    modifier = Modifier
                        .weight(1f)
                ) {
                    UserText(
                        it,
                        modifier = Modifier
                            .clickable {
                                if (it != "[deleted]") {
                                    context.startActivity(
                                        Intent(
                                            context,
                                            ViewUserDetailActivity::class.java
                                        ).apply {
                                            putExtra(
                                                ViewUserDetailActivity.EXTRA_USER_NAME_KEY,
                                                it
                                            )
                                        }
                                    )
                                }
                            }
                            .padding(horizontal = 16.dp)
                    )

                    if (modAction.author.isHidden == true) {
                        SubredditText(
                            "As r/${conversation.owner?.displayName}",
                            modifier = Modifier
                                .clickable {
                                    context.startActivity(
                                        Intent(
                                            context,
                                            ViewSubredditDetailActivity::class.java
                                        ).apply {
                                            putExtra(
                                                ViewSubredditDetailActivity.EXTRA_SUBREDDIT_NAME_KEY,
                                                conversation.owner?.displayName
                                            )
                                        }
                                    )
                                }
                                .padding(horizontal = 16.dp),
                            fontSize = LocalTypography.current.fontSize.size12
                        )
                    }
                }
            } ?: run {
                Spacer(modifier = Modifier.weight(1f))
            }

            if (modAction.dateUTC > 0) {
                SecondaryText(
                    Utils.getElapsedTime(context, modAction.dateUTC),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    textAlign = TextAlign.End
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
        }

        PrimaryText(
            stringResource(modAction.actionType.partialStringResId, modAction.author?.name?.let {"u/$it"} ?: stringResource(R.string.mod_action_unknown_user)),
            modifier = Modifier.padding(16.dp),
            fontWeight = FontWeight.Bold
        )

        CustomHorizontalDivider(modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
fun ModMailUserActionsSheetContent(
    modMailUser: ModMailUser,
    toggleBan: () -> Unit,
    toggleMute: () -> Unit,
    toggleApproval: () -> Unit
) {
    UserText(
        "u/${modMailUser.name}",
        modifier = Modifier.padding(16.dp),
        fontSize = LocalTypography.current.fontSize.size18,
        fontWeight = FontWeight.Bold
    )

    IconTextRowButton(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(if (modMailUser.isBanned()) R.string.unban else R.string.ban),
        drawableResource = if (modMailUser.isBanned()) R.drawable.ic_unlock_24dp else R.drawable.ic_ban_rounded_24dp
    ) {
        toggleBan()
    }

    IconTextRowButton(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(if (modMailUser.isMuted()) R.string.unmute else R.string.mute),
        drawableResource = if (modMailUser.isMuted()) R.drawable.ic_unmute_24dp else R.drawable.ic_mute_24dp
    ) {
        toggleMute()
    }

    IconTextRowButton(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(if (modMailUser.isApproved()) R.string.remove_from_approved_users else R.string.approve),
        drawableResource = if (modMailUser.isApproved()) R.drawable.ic_unapprove_rounded_24dp else R.drawable.ic_approve_rounded_24dp
    ) {
        toggleApproval()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModMailBanUserSheetContent(
    conversation: Conversation,
    modMailUser: ModMailUser,
    isBanningUser: Boolean,
    onBanUser: (subreddit: String, isPermanent: Boolean, duration: String, reason: String, message: String, modNote: String) -> Unit
) {
    conversation.owner?.displayName?.let { subreddit ->
        var reason by remember { mutableStateOf("") }
        var isPermanent by remember { mutableStateOf(false) }
        var duration by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }
        var modNote by remember { mutableStateOf("") }

        Column {
            PrimaryText(
                stringResource(R.string.ban_user, "u/${modMailUser.name}"),
                modifier = Modifier.padding(16.dp),
                fontSize = LocalTypography.current.fontSize.size18,
                fontWeight = FontWeight.Bold
            )

            CustomTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                value = reason,
                placeholder = stringResource(R.string.ban_reason_hint),
                maxLines = 3,
                shape = RoundedCornerShape(16.dp)
            ) {
                reason = it
            }

            AnimatedVisibility(!isPermanent) {
                CustomTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    value = duration,
                    placeholder = stringResource(R.string.ban_duration_hint),
                    maxLines = 1,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                ) {
                    if (it.isDigitsOnly()) {
                        duration = it
                    }
                }
            }

            Row(
                modifier = Modifier
                    .clickable {
                        isPermanent = !isPermanent
                    }
                    .padding(start = 20.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PrimaryText(
                    stringResource(R.string.perma_ban),
                    modifier = Modifier.padding(end = 16.dp)
                )

                Spacer(modifier = Modifier.weight(1f))

                Checkbox(
                    checked = isPermanent,
                    onCheckedChange = { isPermanent = it }
                )
            }

            CustomTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                value = message,
                placeholder = stringResource(R.string.message),
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(16.dp)
            ) {
                message = it
            }

            CustomTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .padding(horizontal = 16.dp),
                value = modNote,
                placeholder = stringResource(R.string.mod_note_hint),
                maxLines = 3,
                shape = RoundedCornerShape(16.dp)
            ) {
                modNote = it
            }

            SecondaryText(
                stringResource(R.string.mod_note_description),
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .padding(horizontal = 20.dp)
            )
        }

        FilledLoadingButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .padding(horizontal = 16.dp),
            stringResId = R.string.ban,
            isLoading = isBanningUser
        ) {
            onBanUser(
                subreddit,
                isPermanent,
                duration,
                reason,
                message,
                modNote
            )
        }
    } ?: run {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            PrimaryText(
                R.string.unknown_subreddit_try_again_later,
                modifier = Modifier.padding(32.dp),
                fontSize = LocalTypography.current.fontSize.size18
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModMailMuteUserSheetContent(
    modMailUser: ModMailUser,
    isMutingUser: Boolean,
    onMuteUser: (durationHour: Int) -> Unit
) {
    val context = LocalContext.current
    var duration by remember { mutableStateOf(context.getString(R.string.mute_duration_3_days)) }
    var durationHour by remember { mutableIntStateOf(72) }
    val muteDurations = stringArrayResource(R.array.mute_user_durations)
    val isDurationSpinnerShown = remember { mutableStateOf(false) }

    Column {
        PrimaryText(
            stringResource(R.string.mute_user, "u/${modMailUser.name}"),
            modifier = Modifier.padding(16.dp),
            fontSize = LocalTypography.current.fontSize.size18,
            fontWeight = FontWeight.Bold
        )

        CustomSpinner(
            modifier = Modifier
                .padding(horizontal = 16.dp),
            isSpinnerShownState = isDurationSpinnerShown,
            options = muteDurations,
            spinnerButtonText = duration,
            optionName = {
                it
            }
        ) {
            duration = it
            durationHour = when (it) {
                context.getString(R.string.mute_duration_3_days) -> 72
                context.getString(R.string.mute_duration_7_days) -> 168
                context.getString(R.string.mute_duration_28_days) -> 672
                else -> 72
            }
        }
    }

    FilledLoadingButton(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        stringResId = R.string.mute,
        isLoading = isMutingUser
    ) {
        onMuteUser(durationHour)
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun ModMailUserInfoSheetContent(
    conversation: Conversation,
    modMailUser: ModMailUser,
    userData: UserData?,
    markwon: Markwon,
    markwonAdapter: CustomMarkwonAdapter,
    timeFormatPattern: String,
    showUserInfo: MutableState<Boolean>
) {
    val context = LocalContext.current

    val recentConvos = modMailUser.recentConvos.entries.toList().sortedByDescending { it.value.dateUTC }
    val recentComments = modMailUser.recentComments.entries.toList().sortedByDescending { it.value.dateUTC }

    LazyColumn {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                userData?.let { userData ->
                    GlideImage(
                        modifier = Modifier
                            .size(72.dp),
                        model = userData.iconUrl,
                        failure = placeholder(R.drawable.subreddit_default_icon),
                        contentDescription = stringResource(R.string.content_description_user_avatar)
                    ) {
                        it.apply(RequestOptions.bitmapTransform(RoundedCornersTransformation(144, 0)))
                    }

                    UserText(
                        "u/${modMailUser.name}",
                        modifier = Modifier.padding(16.dp),
                        fontSize = LocalTypography.current.fontSize.size18,
                        fontWeight = FontWeight.Bold
                    )

                    CustomFilledButton(
                        stringResId = R.string.view_profile
                    ) {
                        context.startActivity(Intent(context, ViewUserDetailActivity::class.java).apply {
                            putExtra(ViewUserDetailActivity.EXTRA_USER_NAME_KEY, modMailUser.name)
                        })
                        showUserInfo.value = false
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Column {
                            PrimaryText(
                                R.string.post_karma,
                                fontWeight = FontWeight.Bold
                            )

                            PrimaryText(
                                userData.linkKarma.toString()
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        Column {
                            PrimaryText(
                                R.string.comment_karma,
                                fontWeight = FontWeight.Bold
                            )

                            PrimaryText(
                                userData.commentKarma.toString()
                            )
                        }
                    }
                } ?: run {
                    ShimmerSurface {
                        ShimmerContainer(
                            modifier = Modifier
                                .fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .size(72.dp)
                                        .fillMaxWidth()
                                        .height(16.dp)
                                        .background(Color.Gray)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            UserText(
                                "u/${modMailUser.name}",
                                modifier = Modifier.padding(16.dp),
                                fontSize = LocalTypography.current.fontSize.size18,
                                fontWeight = FontWeight.Bold
                            )

                            CustomFilledButton(
                                stringResId = R.string.view_profile
                            ) {
                                context.startActivity(Intent(context, ViewUserDetailActivity::class.java).apply {
                                    putExtra(ViewUserDetailActivity.EXTRA_USER_NAME_KEY, modMailUser.name)
                                })
                            }
                        }

                        ShimmerContainer(
                            modifier = Modifier
                                .fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(0.25f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .fillMaxWidth()
                                            .height(18.dp)
                                            .background(Color.Gray)
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .fillMaxWidth()
                                            .height(18.dp)
                                            .background(Color.Gray)
                                    )
                                }

                                Spacer(modifier = Modifier.weight(0.5f))

                                Column(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .weight(0.25f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .fillMaxWidth()
                                            .height(18.dp)
                                            .background(Color.Gray)
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .fillMaxWidth()
                                            .height(18.dp)
                                            .background(Color.Gray)
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .padding(horizontal = 16.dp)
                ) {
                    conversation.owner?.let { owner ->
                        owner.displayName?.let { subreddit ->
                            if (owner.type.equals("subreddit")) {
                                PrimaryText(
                                    stringResource(R.string.subreddit_activity, subreddit),
                                    modifier = Modifier
                                        .padding(bottom = 8.dp),
                                    fontSize = LocalTypography.current.fontSize.size20
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PrimaryIcon(
                            modifier = Modifier.size(24.dp),
                            drawableId = if (modMailUser.isApproved()) R.drawable.ic_approved_user_rounded_24dp else R.drawable.ic_disapproved_user_rounded_24dp,
                            contentDescription = stringResource(R.string.content_description_approval_info_icon)
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        PrimaryText(
                            if (modMailUser.isApproved()) R.string.approved_user else R.string.not_approved_user
                        )
                    }

                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PrimaryIcon(
                            modifier = Modifier.size(24.dp),
                            drawableId = if (modMailUser.isBanned()) R.drawable.ic_ban_rounded_24dp else R.drawable.ic_check_circle_day_night_24dp,
                            contentDescription = stringResource(R.string.content_description_ban_info_icon)
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        if (modMailUser.isBanned()) {
                            val bannedUntil = remember { getFormattedTime(modMailUser.banStatus.endDateUTC, timeFormatPattern) }

                            Column {
                                PrimaryText(
                                    R.string.banned_user
                                )

                                PrimaryText(
                                    if (modMailUser.banStatus.isPermanent) {
                                        stringResource(R.string.permanent)
                                    } else {
                                        stringResource(R.string.banned_until, bannedUntil)
                                    }
                                )

                                PrimaryText(
                                    stringResource(R.string.ban_reason, modMailUser.banStatus.reason)
                                )
                            }
                        } else {
                            PrimaryText(
                                R.string.not_banned_user
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PrimaryIcon(
                            modifier = Modifier.size(24.dp),
                            drawableId = if (modMailUser.isMuted()) R.drawable.ic_mute_24dp else R.drawable.ic_unmute_24dp,
                            contentDescription = stringResource(R.string.content_description_mute_info_icon)
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            if (modMailUser.isMuted()) {
                                PrimaryText(
                                    R.string.muted_user
                                )

                                modMailUser.muteStatus.endDate?.let {
                                    val mutedUntil = remember { getFormattedTime(modMailUser.muteStatus.endDateUTC, timeFormatPattern) }

                                    PrimaryText(
                                        stringResource(R.string.muted_until, mutedUntil)
                                    )
                                }
                            } else {
                                PrimaryText(
                                    R.string.not_muted_user
                                )
                            }

                            PrimaryText(
                                stringResource(R.string.mute_count_info, modMailUser.muteStatus.muteCount)
                            )
                        }
                    }
                }
            }
        }

        if (recentConvos.isNotEmpty()) {
            item {
                PrimaryText(
                    R.string.recent_conversations,
                    modifier = Modifier
                        .padding(top = 32.dp, bottom = 4.dp)
                        .padding(horizontal = 16.dp),
                    fontSize = LocalTypography.current.fontSize.size20
                )
            }

            items(
                count = recentConvos.size,
                contentType = { _ -> 1 },
                key = { index -> recentConvos[index].value.id }
            ) { index: Int ->
                RecentConvoView(recentConvos[index].value) {
                    context.startActivity(Intent(context,
                        LinkResolverActivity::class.java).apply {
                        setData(recentConvos[index].value.permalink.toUri())
                    })
                }
            }
        }

        if (recentComments.isNotEmpty()) {
            item {
                PrimaryText(
                    R.string.recent_comments,
                    modifier = Modifier
                        .padding(top = 32.dp, bottom = 4.dp)
                        .padding(horizontal = 16.dp),
                    fontSize = LocalTypography.current.fontSize.size20
                )
            }

            items(
                count = recentComments.size,
                contentType = { _ -> 1 },
                key = { index -> recentComments[index].key }
            ) { index: Int ->
                RecentCommentView(recentComments[index].value, markwon, markwonAdapter) {
                    context.startActivity(
                        Intent(context, LinkResolverActivity::class.java).apply {
                            setData(recentComments[index].value.permalink.toUri())
                        }
                    )
                }
            }
        }

        if (modMailUser.recentConvos.isNotEmpty() || modMailUser.recentComments.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun RecentConvoView(
    recentConvo: RecentConvo,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val dateElapsedString = remember { Utils.getElapsedTime(context, recentConvo.dateUTC) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(vertical = 4.dp)
            .background(
                Color(LocalAppTheme.current.filledCardViewBackgroundColor),
                shape = RoundedCornerShape(16.dp)
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable {
                onClick()
            }
            .padding(16.dp),
    ) {
        SecondaryText(
            stringResource(R.string.last_updated_with_time, dateElapsedString),
            modifier = Modifier
                .padding(bottom = 4.dp),
            fontSize = LocalTypography.current.fontSize.size12
        )

        PrimaryText(
            recentConvo.subject,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun RecentCommentView(
    recentComment: ModMailRecentComment,
    markwon: Markwon,
    markwonAdapter: CustomMarkwonAdapter,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val dateElapsedString = remember { Utils.getElapsedTime(context, recentComment.dateUTC) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(vertical = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color(LocalAppTheme.current.filledCardViewBackgroundColor),
                    shape = RoundedCornerShape(16.dp)
                )
                .clip(RoundedCornerShape(16.dp))
                .padding(vertical = 16.dp),
        ) {
            SecondaryText(
                dateElapsedString,
                modifier = Modifier
                    .padding(bottom = 4.dp)
                    .padding(horizontal = 16.dp),
                fontSize = LocalTypography.current.fontSize.size12
            )

            PrimaryText(
                recentComment.title,
                modifier = Modifier.padding(horizontal = 16.dp),
                fontWeight = FontWeight.Bold
            )

            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                factory = { context ->
                    markwonAdapter.setMarkdown(markwon, recentComment.comment)
                    // Creates view
                    RecyclerView(context).apply {
                        isNestedScrollingEnabled = false
                        layoutManager = LinearLayoutManagerBugFixed(context)
                        adapter = markwonAdapter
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

        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(16.dp))
                .clickable {
                    onClick()
                }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationInfoSheet(
    conversation: Conversation,
    showConversationInfo: MutableState<Boolean>
) {
    CustomModalBottomSheet(onDismissRequest = { showConversationInfo.value = false }) {
        conversation.subject?.let {
            PrimaryText(
                R.string.subject,
                modifier = Modifier
                    .padding(top = 16.dp)
                    .padding(horizontal = 16.dp),
                fontSize = LocalTypography.current.fontSize.size18,
                fontWeight = FontWeight.Bold
            )

            SecondaryText(
                it,
                modifier = Modifier
                    .padding(16.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationActionsSheet(
    conversation: Conversation,
    onDismissRequest: () -> Unit,
    onToggleArchive: () -> Unit,
    onToggleHighlight: () -> Unit,
    onToggleRead: () -> Unit,
    onToggleFilter: () -> Unit
) {
    CustomModalBottomSheet(onDismissRequest = onDismissRequest) {
        conversation.subject?.let { subject ->
            PrimaryText(
                subject,
                modifier = Modifier.padding(16.dp),
                fontSize = LocalTypography.current.fontSize.size18,
                fontWeight = FontWeight.Bold
            )
        }

        IconTextRowButton(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(if (conversation.isArchived) R.string.unarchive else R.string.archive),
            drawableResource = if (conversation.isArchived) R.drawable.ic_unarchive_rounded_24dp else R.drawable.ic_archive_rounded_24dp
        ) {
            onToggleArchive()
        }

        IconTextRowButton(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(if (conversation.isHighlighted == true) R.string.unhighlight else R.string.highlight),
            drawableResource = if (conversation.isHighlighted == true) R.drawable.ic_unhighlight_rounded_24dp else R.drawable.ic_highlight_rounded_24dp
        ) {
            onToggleHighlight()
        }

        IconTextRowButton(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(if (conversation.isRead) R.string.unread else R.string.read),
            drawableResource = if (conversation.isRead) R.drawable.ic_unread_rounded_24dp else R.drawable.ic_read_rounded_24dp
        ) {
            onToggleRead()
        }

        IconTextRowButton(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(if (conversation.isFiltered) R.string.unfilter else R.string.filter),
            drawableResource = if (conversation.isFiltered) R.drawable.ic_unfilter_rounded_24dp else R.drawable.ic_filter_day_night_24dp
        ) {
            onToggleFilter()
        }
    }
}