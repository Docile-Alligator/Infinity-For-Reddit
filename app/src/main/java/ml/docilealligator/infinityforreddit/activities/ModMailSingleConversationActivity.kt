package ml.docilealligator.infinityforreddit.activities

import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.core.view.WindowInsetsControllerCompat
import ml.docilealligator.infinityforreddit.Infinity
import ml.docilealligator.infinityforreddit.R
import ml.docilealligator.infinityforreddit.composescreens.ConversationDetailsView
import ml.docilealligator.infinityforreddit.customtheme.CustomThemeWrapper
import ml.docilealligator.infinityforreddit.customviews.compose.AppTheme
import ml.docilealligator.infinityforreddit.customviews.compose.CustomSpinner
import ml.docilealligator.infinityforreddit.customviews.compose.LocalAppTheme
import ml.docilealligator.infinityforreddit.customviews.compose.PrimaryText
import ml.docilealligator.infinityforreddit.customviews.compose.ThemedTopAppBar
import ml.docilealligator.infinityforreddit.customviews.compose.ToolbarIcon
import ml.docilealligator.infinityforreddit.database.RedditDataRoomDatabase
import ml.docilealligator.infinityforreddit.viewmodels.ModMailState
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

    override fun onCreate(savedInstanceState: Bundle?) {
        (application as Infinity).appComponent.inject(this)

        super.onCreate(savedInstanceState)

        if (accessToken == null) {
            Toast.makeText(this, R.string.login_first, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (isImmersiveInterfaceRespectForcedEdgeToEdge()) {
                enableEdgeToEdge()
            }
        }

        val windowInsetsController = WindowInsetsControllerCompat(window, window.decorView)
        windowInsetsController.isAppearanceLightStatusBars = customThemeWrapper.isLightStatusBar

        setContent {
            AppTheme(customThemeWrapper.themeType, mSharedPreferences) {
                /*Scaffold(
                    topBar = {
                        ThemedTopAppBar(
                            titleStringResId = R.string.mod_mail_activity_label,
                            isImmersiveInterfaceEnabled = isImmersiveInterfaceEnabled,
                            scrollBehavior = scrollBehavior,
                            windowInsetsController = windowInsetsController,
                            actions = {
                                CustomSpinner(
                                    isSpinnerShownState = isStateSpinnerShownState,
                                    spinnerButtonText = state.title,
                                    options = ModMailState.entries,
                                    optionName = { state ->
                                        state.title
                                    }
                                ) { state ->
                                    conversationViewModel.switchState(state)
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
                                        if (getNavigator(selectedTabIndex).scaffoldValue.get(ListDetailPaneScaffoldRole.List) != PaneAdaptedValue.Hidden) {
                                            DropdownMenuItem(
                                                text = {
                                                    PrimaryText(
                                                        R.string.action_refresh_mod_mail_conversations
                                                    )
                                                },
                                                onClick = {
                                                    isToolbarMenuOpen = false
                                                    refreshConversationsTriggers[selectedTabIndex].value = !refreshConversationsTriggers[selectedTabIndex].value
                                                }
                                            )
                                        }

                                        DropdownMenuItem(
                                            text = {
                                                PrimaryText(
                                                    R.string.action_select_subreddits
                                                )
                                            },
                                            onClick = {
                                                isToolbarMenuOpen = false
                                                showSelectSubredditsSheet = true
                                            }
                                        )

                                        if (getNavigator(selectedTabIndex).currentDestination?.contentKey != null) {
                                            DropdownMenuItem(
                                                text = {
                                                    PrimaryText(
                                                        R.string.action_refresh_mod_mail_messages_in_conversation
                                                    )
                                                },
                                                onClick = {
                                                    isToolbarMenuOpen = false
                                                    refreshConversationMessagesTriggers[selectedTabIndex].value = !refreshConversationMessagesTriggers[selectedTabIndex].value
                                                }
                                            )

                                            DropdownMenuItem(
                                                text = {
                                                    PrimaryText(
                                                        R.string.action_user_mod_action
                                                    )
                                                },
                                                onClick = {
                                                    isToolbarMenuOpen = false
                                                    showUserActions[selectedTabIndex].value = true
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
                                                    showUserInfoStates[selectedTabIndex].value = true
                                                }
                                            )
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
                    Column(
                        modifier = Modifier
                            .padding(
                                top = innerPadding.calculateTopPadding()
                            )
                            .fillMaxSize()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(mCustomThemeWrapper.tabLayoutWithCollapsedCollapsingToolbarTabBackground))
                                .padding(
                                    PaddingValues(
                                        start = innerPadding.calculateStartPadding(
                                            LocalLayoutDirection.current
                                        ),
                                        end = innerPadding.calculateEndPadding(
                                            LocalLayoutDirection.current
                                        )
                                    )
                                ),
                        ) {

                        }
                    }

                    *//*ConversationDetailsView(
                        accountName,
                        it,
                        markwon,
                        refreshConversationMessagesTrigger.value,
                        refreshMessagesInConversation = { conversation ->
                            conversationViewModel.refreshMessagesInConversation(conversation, getRepository(page))
                        },
                        sendMessageInConversation = { conversation, content, isAuthorHidden, isInternal ->
                            conversationViewModel.sendMessage(
                                conversation,
                                content,
                                isAuthorHidden,
                                isInternal,
                                getRepository(page)
                            )
                        }
                    )*//*
                }*/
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
}