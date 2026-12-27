package com.northfield.mintloupe

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.mintloupe.ui.MintLoupeUiState
import com.northfield.mintloupe.ui.MintLoupeViewModel
import com.northfield.mintloupe.ui.MintRoute
import com.northfield.mintloupe.ui.screens.AlbumLedgerScreen
import com.northfield.mintloupe.ui.screens.BullionVarietyScreen
import com.northfield.mintloupe.ui.screens.GradeStudioScreen
import com.northfield.mintloupe.ui.screens.LoupeScreen
import com.northfield.mintloupe.ui.screens.SettingsPaywallSheet
import com.northfield.mintloupe.ui.theme.MintLoupeTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MintLoupeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.navigateToRouteName(intent?.getStringExtra(EXTRA_ROUTE))

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val snackbarMsg by viewModel.snackbar.collectAsStateWithLifecycle()

            MintLoupeTheme(useDynamicColor = uiState.preferences.useDynamicColor) {
                MintLoupeRootShell(
                    state = uiState,
                    snackbarMessage = snackbarMsg,
                    viewModel = viewModel,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.navigateToRouteName(intent.getStringExtra(EXTRA_ROUTE))
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshOnResume()
    }

    companion object {
        const val EXTRA_ROUTE = "route"
    }
}

@Composable
fun MintLoupeRootShell(
    state: MintLoupeUiState,
    snackbarMessage: String?,
    viewModel: MintLoupeViewModel,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            snackbarHostState.showSnackbar(snackbarMessage)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            StudioInstrumentTopBar(
                state = state,
                onOpenSettings = { viewModel.openSettingsSheet(true) },
            )
        },
        bottomBar = {
            SheldonLadderDock(
                activeRoute = state.workbench.activeRoute,
                onSelectRoute = viewModel::navigateTo,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (state.workbench.activeRoute) {
                MintRoute.LOUPE -> LoupeScreen(state = state, viewModel = viewModel)
                MintRoute.GRADE -> GradeStudioScreen(state = state, viewModel = viewModel)
                MintRoute.BULLION -> BullionVarietyScreen(state = state, viewModel = viewModel)
                MintRoute.ALBUM -> AlbumLedgerScreen(state = state, viewModel = viewModel)
            }
        }
    }

    if (state.workbench.showSettingsSheet) {
        SettingsPaywallSheet(
            state = state,
            viewModel = viewModel,
            onDismiss = { viewModel.openSettingsSheet(false) },
        )
    }
}

@Composable
private fun StudioInstrumentTopBar(
    state: MintLoupeUiState,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = state.selectedSeries.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val badgeText = when {
                        state.billing.hasPlayProEntitlement -> stringResource(R.string.badge_pro_active)
                        state.billing.debugProPreview -> stringResource(R.string.badge_pro_preview)
                        else -> stringResource(R.string.badge_free)
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (state.isProActive) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier
                            .clickable(onClick = onOpenSettings)
                            .testTag("badge_tier"),
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (state.isProActive) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("btn_settings"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.cd_open_settings),
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
        }
    }
}

private data class DockItem(
    val route: MintRoute,
    val labelRes: Int,
    val icon: ImageVector,
    val tag: String,
)

@Composable
private fun SheldonLadderDock(
    activeRoute: MintRoute,
    onSelectRoute: (MintRoute) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val items = listOf(
        DockItem(MintRoute.LOUPE, R.string.nav_loupe, Icons.Default.Search, "nav_loupe"),
        DockItem(MintRoute.GRADE, R.string.nav_grade, Icons.Default.Tune, "nav_grade"),
        DockItem(MintRoute.BULLION, R.string.nav_bullion, Icons.Default.AccountBalance, "nav_bullion"),
        DockItem(MintRoute.ALBUM, R.string.nav_album, Icons.Default.CollectionsBookmark, "nav_album"),
    )

    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    val selected = item.route == activeRoute
                    val bgColor = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                    val contentColor = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(bgColor)
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectRoute(item.route)
                            }
                            .padding(vertical = 8.dp)
                            .testTag(item.tag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = stringResource(item.labelRes),
                            tint = contentColor,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = stringResource(item.labelRes),
                            style = MaterialTheme.typography.labelMedium,
                            color = contentColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
