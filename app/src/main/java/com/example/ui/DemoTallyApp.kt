package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.ClearLogDialog
import com.example.ui.components.ManualAdjustSheet
import com.example.ui.components.ResetAllDialog
import com.example.ui.screens.BreakdownScreen
import com.example.ui.screens.LogHistoryScreen
import com.example.ui.screens.TallyDashboardScreen
import kotlinx.coroutines.launch

enum class AppTab(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  TALLY("tally", R.string.nav_tally, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
  BREAKDOWN("breakdown", R.string.nav_breakdown, Icons.Rounded.BarChart, Icons.Outlined.BarChart),
  LOG("log", R.string.nav_log, Icons.Rounded.History, Icons.Outlined.History),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoTallyApp(
  viewModel: TallyViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var activeTab by rememberSaveable { mutableStateOf(AppTab.TALLY) }
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  LaunchedEffect(viewModel) {
    viewModel.feedback.collect { feedback ->
      when (feedback) {
        is TallyFeedback.Message -> {
          snackbarHostState.currentSnackbarData?.dismiss()
          snackbarHostState.showSnackbar(
            message = feedback.text,
            duration = SnackbarDuration.Short,
          )
        }
      }
    }
  }

  // Return to main Tally dashboard when pressing system Back from secondary tabs
  if (activeTab != AppTab.TALLY) {
    BackHandler { activeTab = AppTab.TALLY }
  }

  val topBarTitle = when (activeTab) {
    AppTab.TALLY -> stringResource(R.string.app_name)
    AppTab.BREAKDOWN -> stringResource(R.string.breakdown_title)
    AppTab.LOG -> stringResource(R.string.log_title)
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useRail) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surface,
          header = {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier
                .padding(top = 12.dp, bottom = 8.dp)
                .size(40.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.Groups,
                  contentDescription = stringResource(R.string.app_name),
                  tint = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
          },
          modifier = Modifier.fillMaxHeight(),
        ) {
          AppTab.entries.forEach { tab ->
            val selected = activeTab == tab
            NavigationRailItem(
              selected = selected,
              onClick = { activeTab = tab },
              icon = {
                Icon(
                  imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = stringResource(tab.labelRes),
                )
              },
              label = { Text(text = stringResource(tab.labelRes)) },
              modifier = Modifier.testTag("nav_${tab.route}"),
            )
          }
        }
      }

      Scaffold(
        modifier = Modifier.weight(1f),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
          CenterAlignedTopAppBar(
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
              scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
            title = {
              Row(verticalAlignment = Alignment.CenterVertically) {
                if (activeTab == AppTab.TALLY && !useRail) {
                  Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(17.dp),
                      )
                    }
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                  text = topBarTitle,
                  style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                )
              }
            },
          )
        },
        bottomBar = {
          if (!useRail) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              tonalElevation = 2.dp,
            ) {
              AppTab.entries.forEach { tab ->
                val selected = activeTab == tab
                NavigationBarItem(
                  selected = selected,
                  onClick = { activeTab = tab },
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = stringResource(tab.labelRes),
                    )
                  },
                  label = { Text(text = stringResource(tab.labelRes)) },
                  modifier = Modifier.testTag("nav_${tab.route}"),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          when (activeTab) {
            AppTab.TALLY -> TallyDashboardScreen(
              uiState = uiState,
              onModeSelected = viewModel::setDashboardMode,
              onIncrement = viewModel::increment,
              onDecrement = viewModel::decrement,
              onOpenAdjust = viewModel::openAdjustSheet,
              onUndoLast = viewModel::undoLast,
              onRequestResetAll = viewModel::requestResetAll,
            )

            AppTab.BREAKDOWN -> BreakdownScreen(
              summary = uiState.summary,
              shareTextProvider = viewModel::buildShareText,
              onCopiedMessage = { message ->
                scope.launch {
                  snackbarHostState.currentSnackbarData?.dismiss()
                  snackbarHostState.showSnackbar(
                    message = message,
                    duration = SnackbarDuration.Short,
                  )
                }
              },
              onNavigateToTally = { activeTab = AppTab.TALLY },
            )

            AppTab.LOG -> LogHistoryScreen(
              logs = uiState.filteredLogs,
              allLogsCount = uiState.logs.size,
              activeFilter = uiState.logFilter,
              onFilterSelected = viewModel::setLogFilter,
              onUndoEntry = viewModel::undoLogEntry,
              onRequestClearLog = viewModel::requestClearLog,
            )
          }
        }
      }
    }
  }

  uiState.adjustTarget?.let { target ->
    ManualAdjustSheet(
      target = target,
      onDismiss = viewModel::dismissAdjustSheet,
      onQuickDelta = viewModel::applyQuickDelta,
      onApplyManual = viewModel::applyManualAdjustment,
      onResetBracket = viewModel::resetBracket,
    )
  }

  if (uiState.showResetAllDialog) {
    ResetAllDialog(
      currentTotal = uiState.summary.grandTotal,
      onConfirm = viewModel::confirmResetAll,
      onDismiss = viewModel::dismissResetAll,
    )
  }

  if (uiState.showClearLogDialog) {
    ClearLogDialog(
      onConfirm = viewModel::confirmClearLog,
      onDismiss = viewModel::dismissClearLog,
    )
  }
}
