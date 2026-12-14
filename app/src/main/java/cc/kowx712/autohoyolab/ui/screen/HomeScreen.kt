package cc.kowx712.autohoyolab.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cc.kowx712.autohoyolab.R
import cc.kowx712.autohoyolab.data.model.HoyoGame
import cc.kowx712.autohoyolab.data.model.HoyoGameRole
import cc.kowx712.autohoyolab.notification.CheckInNotifier
import cc.kowx712.autohoyolab.ui.component.ExpressiveMenu
import cc.kowx712.autohoyolab.ui.component.ExpressiveScaffold
import cc.kowx712.autohoyolab.ui.component.defaultSegmentedColors
import cc.kowx712.autohoyolab.ui.component.defaultSegmentedShape
import cc.kowx712.autohoyolab.ui.component.dialog.LogoutConfirmationDialog
import cc.kowx712.autohoyolab.ui.component.expressiveTopAppBarColors
import cc.kowx712.autohoyolab.ui.component.trackPressPosition
import cc.kowx712.autohoyolab.ui.viewmodel.AccountState
import cc.kowx712.autohoyolab.ui.viewmodel.HomeViewModel
import cc.kowx712.autohoyolab.worker.AlarmScheduler
import cc.kowx712.autohoyolab.worker.CheckInWork
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToLogs: () -> Unit,
    onNavigateToSetup: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val pullToRefreshState = rememberPullToRefreshState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    val accountInfo by viewModel.accountInfo.collectAsStateWithLifecycle()
    val gameRoles by viewModel.gameRoles.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val isLoadingGames by viewModel.isLoadingGames.collectAsStateWithLifecycle()
    val lastLogs by viewModel.lastLogs.collectAsStateWithLifecycle()
    val selectedProfiles by viewModel.selectedProfiles.collectAsStateWithLifecycle()
    val disabledGames by viewModel.disabledGames.collectAsStateWithLifecycle()
    val isCheckInActive by viewModel.isCheckInRunning.collectAsStateWithLifecycle()

    var showLogoutDialog by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadAccountInfo()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    ExpressiveScaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.home_title)) },
                actions = {
                    IconButton(onClick = onNavigateToLogs) {
                        Icon(Icons.Default.History, stringResource(R.string.content_desc_view_logs))
                    }
                },
                colors = expressiveTopAppBarColors(),
                scrollBehavior = scrollBehavior,
            )
        },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal)
    ) { padding ->
        PullToRefreshBox(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.loadAccountInfo(force = true) },
            state = pullToRefreshState,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    modifier = Modifier.align(Alignment.TopCenter),
                    isRefreshing = isRefreshing,
                    state = pullToRefreshState,
                )
            },
        ) {
            val navBars = WindowInsets.navigationBars.asPaddingValues()
            val captionBar = WindowInsets.captionBar.asPaddingValues()

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 16.dp + navBars.calculateBottomPadding() + captionBar.calculateBottomPadding()
                ),
            ) {
                // Account Status Card
                item {
                    AccountStatusCard(
                        accountState = accountInfo,
                        onNavigateToSetup = onNavigateToSetup,
                        onRefreshClick = { viewModel.loadAccountInfo(force = true) },
                        onRunNowClick = {
                            CheckInWork.enqueue(context)
                            CheckInNotifier(context).showManualCheckInStarted()
                        },
                        runNowEnabled = !isCheckInActive,
                        onLogoutClick = {
                            showLogoutDialog = true
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Games List
                if (gameRoles.isNullOrEmpty()) {
                    if (isLoadingGames) {
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    stringResource(R.string.home_loading_games),
                                    style = MaterialTheme.typography.titleMediumEmphasized,
                                )
                                Spacer(Modifier.height(8.dp))
                                LinearWavyProgressIndicator(
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    } else if (accountInfo is AccountState.Success) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        stringResource(R.string.home_no_games_found),
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Text(
                            stringResource(R.string.home_games),
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
                        )
                    }

                    // Group roles by gameId so each game is shown once; servers are picked in a menu
                    val gamesById = gameRoles!!.groupBy { it.first.id }
                    val uniqueGames = gamesById.values.map { it.first() }

                    itemsIndexed(uniqueGames) { index, (game, _) ->
                        val gameId = game.id
                        val profiles = gamesById[gameId].orEmpty()
                        val selectedGameUid = selectedProfiles[gameId]
                        val isDisabled = gameId in disabledGames
                        val selectedRole = profiles
                            .firstOrNull { it.second.gameUid == selectedGameUid }
                            ?.second
                            ?: profiles.first().second

                        Box(
                            modifier = Modifier.padding(
                                top = if (index == 0) 0.dp else ListItemDefaults.SegmentedGap
                            )
                        ) {
                            GameRoleCard(
                                role = selectedRole,
                                profiles = profiles.map { it.second },
                                isDisabled = isDisabled,
                                index = index,
                                count = uniqueGames.size,
                                lastLog = lastLogs[gameId],
                                onSelectProfile = { selected ->
                                    viewModel.selectProfile(gameId, selected.gameUid, selected.region)
                                },
                                onDisable = {
                                    viewModel.disableGame(gameId, selectedRole.gameUid, selectedRole.region)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        LogoutConfirmationDialog(
            onDismiss = { showLogoutDialog = false },
            onConfirm = {
                showLogoutDialog = false
                viewModel.logout()
                AlarmScheduler.cancelAlarm(context)
                onLogout()
            }
        )
    }
}

@Composable
fun AccountStatusCard(
    accountState: AccountState,
    onNavigateToSetup: () -> Unit,
    onRefreshClick: () -> Unit,
    onRunNowClick: () -> Unit,
    runNowEnabled: Boolean,
    onLogoutClick: () -> Unit
) {
    when (accountState) {
        is AccountState.Loading -> {
            ListItem(
                content = { LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
            )
        }

        is AccountState.NoCookie -> {
            ListItem(
                content = { Text(stringResource(R.string.account_status_no_login)) },
                supportingContent = { Text(stringResource(R.string.account_status_tap_to_login)) },
                leadingContent = {
                    Icon(
                        Icons.Filled.Error,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    supportingContentColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape),
                onClick = onNavigateToSetup
            )
        }

        is AccountState.Expired -> {
            ListItem(
                content = { Text(stringResource(R.string.account_status_cookie_expired)) },
                supportingContent = { Text(stringResource(R.string.account_status_tap_to_login)) },
                leadingContent = {
                    Icon(
                        Icons.Filled.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    supportingContentColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape),
                onClick = onNavigateToSetup
            )
        }

        is AccountState.Error -> {
            ListItem(
                content = { Text(stringResource(R.string.account_status_error_loading)) },
                supportingContent = { Text(accountState.message) },
                leadingContent = {
                    Icon(
                        Icons.AutoMirrored.Filled.Help,
                        contentDescription = null
                    )
                },
                trailingContent = {
                    FilledIconButton(
                        onClick = onRefreshClick,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = null,
                        )
                    }
                },
                colors = ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    supportingContentColor = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
            )
        }

        is AccountState.Success -> {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ListItem(
                    content = { Text(accountState.accountName) },
                    supportingContent = {
                        if (accountState.expiresAt > 0) {
                            Text(stringResource(R.string.label_expires_in, calculateDaysRemaining(accountState.expiresAt)))
                        }
                    },
                    leadingContent = {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    },
                    colors = ListItemDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        supportingContentColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                ) {
                    // Account info rows
                    val infoItems = buildList {
                        add(Triple(Icons.Filled.Email, stringResource(R.string.label_email), accountState.email))
                        add(
                            Triple(
                                Icons.Filled.SportsEsports,
                                stringResource(R.string.label_games),
                                stringResource(R.string.label_games_found_format, accountState.gameCount)
                            )
                        )
                        add(
                            Triple(
                                Icons.Filled.DoneAll,
                                stringResource(R.string.label_last_validated),
                                formatDate(accountState.validatedAt)
                            )
                        )
                    }

                    infoItems.forEachIndexed { index, (icon, label, value) ->
                        SegmentedListItem(
                            shapes = defaultSegmentedShape(index = index, count = infoItems.size),
                            colors = defaultSegmentedColors(),
                            leadingContent = { Icon(icon, contentDescription = null) },
                            content = { Text(label) },
                            supportingContent = { Text(value) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SplitButtonDefaults.Spacing)
                ) {
                    SplitButtonDefaults.LeadingButton(
                        onClick = onRunNowClick,
                        enabled = runNowEnabled,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                        Text(
                            stringResource(
                                if (runNowEnabled) R.string.button_run_checkin_now
                                else R.string.button_run_checkin_running
                            )
                        )
                    }
                    SplitButtonDefaults.TrailingButton(
                        onClick = onLogoutClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                        ),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                        Text(stringResource(R.string.button_logout))
                    }
                }
            }
        }
    }
}

@Composable
fun GameRoleCard(
    role: HoyoGameRole,
    profiles: List<HoyoGameRole>,
    isDisabled: Boolean,
    index: Int,
    count: Int,
    lastLog: String?,
    onSelectProfile: (HoyoGameRole) -> Unit,
    onDisable: () -> Unit,
) {
    val game = HoyoGame.fromGameBiz(role.gameBiz)
    val gameIconRes = game?.imageResId ?: R.drawable.img_hoyolab
    val haptic = LocalHapticFeedback.current
    val safeIndex = profiles.indexOfFirst { it.gameUid == role.gameUid }.coerceAtLeast(0)
    val menuItemCount = profiles.size + 1

    var expanded by remember { mutableStateOf(false) }
    var pressOffset by remember { mutableStateOf(IntOffset.Zero) }

    Box {
        SegmentedListItem(
            modifier = Modifier.trackPressPosition {
                pressOffset = IntOffset(it.x.toInt(), it.y.toInt())
            },
            onClick = { expanded = true },
            shapes = defaultSegmentedShape(index = index, count = count),
            colors = defaultSegmentedColors(),
            verticalAlignment = Alignment.CenterVertically,
            leadingContent = {
                Image(
                    painter = painterResource(id = gameIconRes),
                    contentDescription = game?.displayName,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(MaterialTheme.shapes.medium),
                    contentScale = ContentScale.Crop
                )
            },
            trailingContent = {
                Text(
                    text = if (isDisabled) stringResource(R.string.home_game_disabled) else role.regionName,
                    color = if (isDisabled) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    style = MaterialTheme.typography.labelMediumEmphasized,
                )
            },
            supportingContent = {
                Column {
                    Text(
                        text = "${role.nickname} • Lv.${role.level} • ${role.gameUid}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    if (lastLog != null) {
                        Text(
                            text = "Last check-in: $lastLog",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            },
            content = {
                Text(game?.displayName ?: "Unknown Game")
            }
        )

        ExpressiveMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            anchorOffset = pressOffset,
        ) {
            SelectableDropdownMenuItem(
                text = { Text(stringResource(R.string.home_game_disabled)) },
                selected = isDisabled,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                    onDisable()
                    expanded = false
                },
                shapes = MenuDefaults.itemShape(index = 0, count = menuItemCount),
                selectedLeadingIcon = {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = null,
                        modifier = Modifier.size(MenuDefaults.LeadingIconSize),
                    )
                },
            )

            profiles.forEachIndexed { itemIndex, profile ->
                SelectableDropdownMenuItem(
                    text = { Text(profile.regionName) },
                    selected = !isDisabled && itemIndex == safeIndex,
                    onClick = {
                        if (itemIndex in profiles.indices) {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onSelectProfile(profiles[itemIndex])
                        }
                        expanded = false
                    },
                    shapes = MenuDefaults.itemShape(index = itemIndex + 1, count = menuItemCount),
                    selectedLeadingIcon = {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(MenuDefaults.LeadingIconSize),
                        )
                    },
                )
            }
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@Composable
fun calculateDaysRemaining(expiresAt: Long): String {
    if (expiresAt <= 0) {
        return stringResource(R.string.expires_unknown)
    }

    val currentTime = System.currentTimeMillis()
    val remainingMs = expiresAt - currentTime

    if (remainingMs <= 0) {
        return stringResource(R.string.expires_expired)
    }

    val days = remainingMs / (1000 * 60 * 60 * 24)
    return when {
        days > 1 -> stringResource(R.string.expires_days, days)
        days == 1L -> stringResource(R.string.expires_one_day)
        else -> {
            val hours = remainingMs / (1000 * 60 * 60)
            if (hours > 1) stringResource(R.string.expires_hours, hours) else stringResource(R.string.expires_less_than_hour)
        }
    }
}
