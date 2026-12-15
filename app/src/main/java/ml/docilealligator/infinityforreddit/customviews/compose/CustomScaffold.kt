package ml.docilealligator.infinityforreddit.customviews.compose

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults.enterAlwaysScrollBehavior
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowInsetsControllerCompat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomScaffold(
    modifier: Modifier = Modifier,
    titleStringResId: Int,
    isImmersiveInterfaceEnabled: Boolean,
    scrollBehavior: TopAppBarScrollBehavior = enterAlwaysScrollBehavior(),
    windowInsetsController: WindowInsetsControllerCompat,
    triggerBackPress: () -> Unit,
    floatingActionButton: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    contentWindowInsets: WindowInsets,
    content: @Composable (innerPadding: PaddingValues) -> Unit
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            ThemedTopAppBar(
                titleStringResId = titleStringResId,
                isImmersiveInterfaceEnabled = isImmersiveInterfaceEnabled,
                scrollBehavior = scrollBehavior,
                windowInsetsController = windowInsetsController,
                actions = actions
            ) {
                triggerBackPress()
            }
        },
        containerColor = Color(LocalAppTheme.current.backgroundColor),
        floatingActionButton = floatingActionButton,
        snackbarHost = snackbarHost,
        contentWindowInsets = contentWindowInsets
    ) { innerPadding ->
        content(innerPadding)
    }
}