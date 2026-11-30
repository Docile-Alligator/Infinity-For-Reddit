package ml.docilealligator.infinityforreddit.composescreens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.recyclerview.widget.RecyclerView
import io.noties.markwon.Markwon
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import ml.docilealligator.infinityforreddit.R
import ml.docilealligator.infinityforreddit.activities.BaseActivity
import ml.docilealligator.infinityforreddit.activities.ViewSubredditDetailActivity
import ml.docilealligator.infinityforreddit.activities.ViewUserDetailActivity
import ml.docilealligator.infinityforreddit.customviews.LinearLayoutManagerBugFixed
import ml.docilealligator.infinityforreddit.customviews.compose.CustomCircularWavyProgressIndicator
import ml.docilealligator.infinityforreddit.customviews.compose.CustomHorizontalDivider
import ml.docilealligator.infinityforreddit.customviews.compose.CustomModalBottomSheet
import ml.docilealligator.infinityforreddit.customviews.compose.CustomTextButton
import ml.docilealligator.infinityforreddit.customviews.compose.CustomTextField
import ml.docilealligator.infinityforreddit.customviews.compose.IconTextRowButton
import ml.docilealligator.infinityforreddit.customviews.compose.LocalAppTheme
import ml.docilealligator.infinityforreddit.customviews.compose.LocalTypography
import ml.docilealligator.infinityforreddit.customviews.compose.PrimaryText
import ml.docilealligator.infinityforreddit.customviews.compose.SecondaryText
import ml.docilealligator.infinityforreddit.customviews.compose.SendMessageIconButton
import ml.docilealligator.infinityforreddit.customviews.compose.SubredditText
import ml.docilealligator.infinityforreddit.customviews.compose.UserText
import ml.docilealligator.infinityforreddit.markdown.MarkdownUtils
import ml.docilealligator.infinityforreddit.moderation.modmail.Conversation
import ml.docilealligator.infinityforreddit.moderation.modmail.ModAction
import ml.docilealligator.infinityforreddit.moderation.modmail.ModActionType
import ml.docilealligator.infinityforreddit.moderation.modmail.ModMailUser
import ml.docilealligator.infinityforreddit.moderation.modmail.ModMessage
import ml.docilealligator.infinityforreddit.state.DataLoadState
import ml.docilealligator.infinityforreddit.utils.Utils
import ml.docilealligator.infinityforreddit.viewmodels.ModUserAction

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ConversationDetailsView(
    modifier: Modifier = Modifier,
    accountName: String,
    conversation: Conversation,
    markwon: Markwon,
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
    var newMessage by remember {
        mutableStateOf("")
    }
    var roleMenuExpanded by remember { mutableStateOf(false) }
    // Reply as subreddit if true
    var isAuthorHidden by remember { mutableStateOf(true) }
    // Reply as mods only if true
    var isInternal by remember { mutableStateOf(false) }
    var isSendingMessage by remember { mutableStateOf(false) }
    val lazyColumnScrollState = rememberLazyListState()

    var isInitial by remember { mutableStateOf(true) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    suspend fun refresh() {
        if (refreshState != DataLoadState.Loading) {
            refreshState = DataLoadState.Loading

            try {
                //conversationViewModel.refreshMessagesInConversation(conversation, getRepository(page))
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
                    /*conversationViewModel.sendMessage(
                        conversation,
                        newMessage,
                        isAuthorHidden,
                        isInternal,
                        getRepository(page)
                    )*/

                    sendMessageInConversation(
                        conversation,
                        newMessage,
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

                newMessage = ""

                isSendingMessage = false

                refresh()
            }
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
                                markwon
                            )
                        }
                        is ModAction -> {
                            ModActionView(
                                conversation,
                                conversation.modMailItems[index] as ModAction
                            )
                        }
                    }
                }
            }
        }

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

        CustomTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(WindowInsets.navigationBars.asPaddingValues())
                .padding(bottom = 16.dp)
                .padding(horizontal = 16.dp),
            value = newMessage,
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
                newMessage = it
            }
        }
    }
}

@Composable
fun MessageView(conversation: Conversation, message: ModMessage, markwon: Markwon) {
    val context = LocalContext.current

    val markwonAdapter = remember {
        MarkdownUtils.createCustomTablesAdapter(context as BaseActivity)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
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
fun ModActionView(conversation: Conversation, modAction: ModAction) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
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
            stringResource(when (modAction.actionType) {
                ModActionType.HIGHLIGHT -> R.string.mod_action_highlighted_by
                ModActionType.UN_HIGHLIGHT -> R.string.mod_action_unhighlighted_by
                ModActionType.ARCHIVE -> R.string.mod_action_archived_by
                ModActionType.UN_ARCHIVE -> R.string.mod_action_unarchived_by
                ModActionType.REPORTED_TO_ADMINS -> R.string.mod_action_reported_to_admins_by
                ModActionType.MUTE -> R.string.mod_action_muted_by
                ModActionType.UN_MUTE -> R.string.mod_action_unmuted_by
                ModActionType.BANNED -> R.string.mod_action_banned_by
                ModActionType.UNBANNED -> R.string.mod_action_unbanned_by
                ModActionType.APPROVED -> R.string.mod_action_approved_by
                ModActionType.DISAPPROVED -> R.string.mod_action_disapproved_by
                ModActionType.FILTERED -> R.string.mod_action_filtered_by
                ModActionType.UNFILTERED -> R.string.mod_action_unfiltered_by
                ModActionType.UNKNOWN -> R.string.mod_action_unknown_action_by
            }, modAction.author?.name?.let {"u/$it"} ?: stringResource(R.string.mod_action_unknown_user)),
            modifier = Modifier.padding(16.dp),
            fontWeight = FontWeight.Bold
        )

        CustomHorizontalDivider(modifier = Modifier.padding(top = 12.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModMailUserActionsSheet(
    modMailUser: ModMailUser,
    showUserActions: MutableState<Boolean>,
    toggleBan: () -> Unit,
    toggleMute: () -> Unit,
    toggleApproval: () -> Unit
) {
    val context = LocalContext.current
    CustomModalBottomSheet(onDismissRequest = { showUserActions.value = false }) {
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
            /*if (!modMailUser.isBanned()) {
                showUserActions.value = false
                showBanBottomSheet = true
                return@IconTextRowButton
            }

            scope.launch {
                try {
                    if (!conversationViewModel.executeUserAction(
                            conversation,
                            ModUserAction.UNBAN,
                            getRepository(page)
                        )) {
                        modMailUser.unban()
                    }

                    Toast.makeText(
                        this@ModMailActivity,
                        getString(R.string.unbanned),
                        Toast.LENGTH_SHORT
                    ).show()

                    refreshConversationMessagesTrigger.value = !refreshConversationMessagesTrigger.value
                } catch (e: Exception) {
                    if (e is CancellationException) {
                        throw e
                    }

                    e.printStackTrace()

                    Toast.makeText(this@ModMailActivity, e.message?.let { message ->
                        getString(R.string.unban_failed_with_reason, message)
                    } ?: getString(R.string.unban_failed), Toast.LENGTH_SHORT).show()
                }
            }

            showUserActions.value = false*/
            toggleBan()
        }

        IconTextRowButton(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(if (modMailUser.isMuted()) R.string.unmute else R.string.mute),
            drawableResource = if (modMailUser.isMuted()) R.drawable.ic_unmute_24dp else R.drawable.ic_mute_24dp
        ) {
            /*if (!modMailUser.isMuted()) {
                showUserActions.value = false
                showMuteBottomSheet = true
                return@IconTextRowButton
            }

            scope.launch {
                try {
                    if (!conversationViewModel.executeUserAction(
                            conversation,
                            ModUserAction.UNMUTE,
                            getRepository(page)
                        )) {
                        modMailUser.unmute()
                    }

                    Toast.makeText(
                        this@ModMailActivity,
                        getString(R.string.unmuted),
                        Toast.LENGTH_SHORT
                    ).show()

                    refreshConversationMessagesTrigger.value = !refreshConversationMessagesTrigger.value
                } catch (e: Exception) {
                    if (e is CancellationException) {
                        throw e
                    }

                    e.printStackTrace()

                    Toast.makeText(this@ModMailActivity, e.message?.let { message ->
                        getString(R.string.unmute_failed_with_reason, message)
                    } ?: getString(R.string.unmute_failed), Toast.LENGTH_SHORT).show()
                }
            }

            showUserActions.value = false*/
            toggleMute()
        }

        IconTextRowButton(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(if (modMailUser.isApproved()) R.string.remove_from_approved_users else R.string.approve),
            drawableResource = if (modMailUser.isApproved()) R.drawable.ic_unapprove_rounded_24dp else R.drawable.ic_approve_rounded_24dp
        ) {
            /*scope.launch {
                try {
                    if (!conversationViewModel.executeUserAction(
                            conversation,
                            if (modMailUser.isApproved()) ModUserAction.DISAPPROVE else ModUserAction.APPROVE,
                            getRepository(page)
                        )) {
                        modMailUser.setApproved(!modMailUser.isApproved())

                        Toast.makeText(
                            this@ModMailActivity,
                            getString(if (modMailUser.isApproved()) R.string.approved else R.string.disapproved),
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        // Still the old modMailUser, no new approval info.
                        Toast.makeText(
                            this@ModMailActivity,
                            getString(if (modMailUser.isApproved()) R.string.disapproved else R.string.approved),
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    refreshConversationMessagesTrigger.value = !refreshConversationMessagesTrigger.value
                } catch (e: Exception) {
                    if (e is CancellationException) {
                        throw e
                    }

                    e.printStackTrace()

                    Toast.makeText(this@ModMailActivity, e.message?.let { message ->
                        getString(if (modMailUser.isApproved()) R.string.disapprove_failed_with_reason else R.string.approve_failed_with_reason, message)
                    } ?: getString(if (modMailUser.isApproved()) R.string.disapprove_failed else R.string.approve_failed), Toast.LENGTH_SHORT).show()
                }
            }

            showUserActions.value = false*/
            toggleApproval()
        }
    }
}