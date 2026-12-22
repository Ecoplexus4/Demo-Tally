package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AgeBracket
import com.example.data.BracketTally
import com.example.data.DemographicSummary
import com.example.data.Gender
import com.example.ui.DashboardMode
import com.example.ui.TallyUiState
import com.example.ui.theme.CounterCardStyle
import com.example.ui.theme.CounterHeroStyle
import com.example.ui.theme.CounterLargeCardStyle
import com.example.ui.theme.CounterSmallStyle
import com.example.ui.theme.DemoTallyThemeExtras
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun TallyDashboardScreen(
  uiState: TallyUiState,
  onModeSelected: (DashboardMode) -> Unit,
  onIncrement: (Gender, AgeBracket) -> Unit,
  onDecrement: (Gender, AgeBracket) -> Unit,
  onOpenAdjust: (Gender, AgeBracket, Int) -> Unit,
  onUndoLast: () -> Unit,
  onRequestResetAll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = DemoTallyThemeExtras.palette
  val maleMap = remember(uiState.maleCounts) { uiState.maleCounts.associateBy { it.bracket } }
  val femaleMap = remember(uiState.femaleCounts) { uiState.femaleCounts.associateBy { it.bracket } }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 860.dp),
      contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Hero summary banner
      item(key = "hero_summary") {
        HeroSummaryCard(
          summary = uiState.summary,
          canUndo = uiState.canUndoLast,
          onUndo = onUndoLast,
          onResetAll = onRequestResetAll,
        )
      }

      // View mode switcher
      item(key = "mode_switcher") {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          SingleChoiceSegmentedButtonRow(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("dashboard_mode_selector"),
          ) {
            DashboardMode.entries.forEachIndexed { index, mode ->
              val label = when (mode) {
                DashboardMode.BOTH -> stringResource(R.string.mode_both)
                DashboardMode.MALE -> stringResource(R.string.mode_male)
                DashboardMode.FEMALE -> stringResource(R.string.mode_female)
              }
              SegmentedButton(
                selected = uiState.dashboardMode == mode,
                onClick = { onModeSelected(mode) },
                shape = SegmentedButtonDefaults.itemShape(
                  index = index,
                  count = DashboardMode.entries.size,
                ),
                colors = SegmentedButtonDefaults.colors(
                  activeContainerColor = when (mode) {
                    DashboardMode.MALE -> palette.maleContainer
                    DashboardMode.FEMALE -> palette.femaleContainer
                    DashboardMode.BOTH -> MaterialTheme.colorScheme.primaryContainer
                  },
                  activeContentColor = when (mode) {
                    DashboardMode.MALE -> palette.maleOnContainer
                    DashboardMode.FEMALE -> palette.femaleOnContainer
                    DashboardMode.BOTH -> MaterialTheme.colorScheme.onPrimaryContainer
                  },
                ),
                modifier = Modifier.testTag("mode_tab_${mode.name.lowercase()}"),
              ) {
                Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
            }
          }

          Text(
            text = stringResource(R.string.hint_tap_to_count),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
          )
        }
      }

      when (uiState.dashboardMode) {
        DashboardMode.BOTH -> {
          // Sticky-like column headers
          item(key = "dual_header") {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              GenderColumnHeader(
                gender = Gender.MALE,
                total = uiState.summary.maleTotal,
                accentColor = palette.maleAccent,
                containerColor = palette.maleContainer,
                onContainerColor = palette.maleOnContainer,
                modifier = Modifier.weight(1f),
              )
              GenderColumnHeader(
                gender = Gender.FEMALE,
                total = uiState.summary.femaleTotal,
                accentColor = palette.femaleAccent,
                containerColor = palette.femaleContainer,
                onContainerColor = palette.femaleOnContainer,
                modifier = Modifier.weight(1f),
              )
            }
          }

          items(
            items = AgeBracket.entries,
            key = { "dual_${it.key}" },
          ) { bracket ->
            val maleTally = maleMap[bracket] ?: BracketTally(
              id = BracketTally.idFor(Gender.MALE, bracket),
              gender = Gender.MALE,
              bracket = bracket,
              count = 0,
              updatedAt = 0L,
            )
            val femaleTally = femaleMap[bracket] ?: BracketTally(
              id = BracketTally.idFor(Gender.FEMALE, bracket),
              gender = Gender.FEMALE,
              bracket = bracket,
              count = 0,
              updatedAt = 0L,
            )
            val maxSingle = maxOf(uiState.summary.maxBracketSingleGender, 1)

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              CompactTallyCard(
                tally = maleTally,
                shareFraction = if (uiState.summary.maxBracketSingleGender == 0) 0f
                else maleTally.count.toFloat() / maxSingle.toFloat(),
                accentColor = palette.maleAccent,
                trackColor = palette.maleTrack,
                borderColor = palette.maleBorder,
                onIncrement = { onIncrement(Gender.MALE, bracket) },
                onDecrement = { onDecrement(Gender.MALE, bracket) },
                onOpenAdjust = { onOpenAdjust(Gender.MALE, bracket, maleTally.count) },
                modifier = Modifier.weight(1f),
              )
              CompactTallyCard(
                tally = femaleTally,
                shareFraction = if (uiState.summary.maxBracketSingleGender == 0) 0f
                else femaleTally.count.toFloat() / maxSingle.toFloat(),
                accentColor = palette.femaleAccent,
                trackColor = palette.femaleTrack,
                borderColor = palette.femaleBorder,
                onIncrement = { onIncrement(Gender.FEMALE, bracket) },
                onDecrement = { onDecrement(Gender.FEMALE, bracket) },
                onOpenAdjust = { onOpenAdjust(Gender.FEMALE, bracket, femaleTally.count) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        DashboardMode.MALE -> {
          item(key = "single_male_header") {
            GenderColumnHeader(
              gender = Gender.MALE,
              total = uiState.summary.maleTotal,
              accentColor = palette.maleAccent,
              containerColor = palette.maleContainer,
              onContainerColor = palette.maleOnContainer,
              modifier = Modifier.fillMaxWidth(),
            )
          }

          items(
            items = AgeBracket.entries,
            key = { "male_${it.key}" },
          ) { bracket ->
            val tally = maleMap[bracket] ?: BracketTally(
              id = BracketTally.idFor(Gender.MALE, bracket),
              gender = Gender.MALE,
              bracket = bracket,
              count = 0,
              updatedAt = 0L,
            )
            val share = if (uiState.summary.maleTotal == 0) 0f
            else tally.count.toFloat() / uiState.summary.maleTotal.toFloat()
            ExpandedTallyCard(
              tally = tally,
              shareFraction = share,
              accentColor = palette.maleAccent,
              onAccentColor = palette.maleOnAccent,
              containerColor = palette.maleContainer,
              trackColor = palette.maleTrack,
              borderColor = palette.maleBorder,
              onIncrement = { onIncrement(Gender.MALE, bracket) },
              onDecrement = { onDecrement(Gender.MALE, bracket) },
              onOpenAdjust = { onOpenAdjust(Gender.MALE, bracket, tally.count) },
            )
          }
        }

        DashboardMode.FEMALE -> {
          item(key = "single_female_header") {
            GenderColumnHeader(
              gender = Gender.FEMALE,
              total = uiState.summary.femaleTotal,
              accentColor = palette.femaleAccent,
              containerColor = palette.femaleContainer,
              onContainerColor = palette.femaleOnContainer,
              modifier = Modifier.fillMaxWidth(),
            )
          }

          items(
            items = AgeBracket.entries,
            key = { "female_${it.key}" },
          ) { bracket ->
            val tally = femaleMap[bracket] ?: BracketTally(
              id = BracketTally.idFor(Gender.FEMALE, bracket),
              gender = Gender.FEMALE,
              bracket = bracket,
              count = 0,
              updatedAt = 0L,
            )
            val share = if (uiState.summary.femaleTotal == 0) 0f
            else tally.count.toFloat() / uiState.summary.femaleTotal.toFloat()
            ExpandedTallyCard(
              tally = tally,
              shareFraction = share,
              accentColor = palette.femaleAccent,
              onAccentColor = palette.femaleOnAccent,
              containerColor = palette.femaleContainer,
              trackColor = palette.femaleTrack,
              borderColor = palette.femaleBorder,
              onIncrement = { onIncrement(Gender.FEMALE, bracket) },
              onDecrement = { onDecrement(Gender.FEMALE, bracket) },
              onOpenAdjust = { onOpenAdjust(Gender.FEMALE, bracket, tally.count) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HeroSummaryCard(
  summary: DemographicSummary,
  canUndo: Boolean,
  onUndo: () -> Unit,
  onResetAll: () -> Unit,
) {
  val palette = DemoTallyThemeExtras.palette
  val primaryTint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
  val cardSurface = MaterialTheme.colorScheme.surface

  val animatedMaleRatio by animateFloatAsState(
    targetValue = if (summary.grandTotal == 0) 0.5f
    else summary.maleTotal.toFloat() / summary.grandTotal.toFloat(),
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "male_split_ratio",
  )

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = cardSurface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 1.dp,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("hero_summary_card"),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.linearGradient(
            colors = listOf(primaryTint, cardSurface, cardSurface),
          )
        )
        .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Top row: Total count + quick Undo/Reset actions
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text(
              text = stringResource(R.string.label_total_counted).uppercase(Locale.getDefault()),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AnimatedContent(
              targetState = summary.grandTotal,
              transitionSpec = {
                (slideInVertically { -it / 3 } + fadeIn()) togetherWith
                  (slideOutVertically { it / 3 } + fadeOut())
              },
              label = "grand_total_roll",
            ) { total ->
              Text(
                text = total.toString(),
                style = CounterHeroStyle,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("grand_total_value"),
              )
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            FilledTonalIconButton(
              onClick = onUndo,
              enabled = canUndo,
              colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
              ),
              modifier = Modifier.testTag("undo_last_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Undo,
                contentDescription = stringResource(R.string.cd_undo_last),
              )
            }
            FilledTonalIconButton(
              onClick = onResetAll,
              enabled = summary.grandTotal > 0,
              colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                contentColor = MaterialTheme.colorScheme.error,
              ),
              modifier = Modifier.testTag("reset_all_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.RestartAlt,
                contentDescription = stringResource(R.string.cd_reset_all),
              )
            }
          }
        }

        // Proportional Male vs Female split bar
        val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
        val maleColor = palette.maleAccent
        val femaleColor = palette.femaleAccent
        val hasData = summary.grandTotal > 0

        Canvas(
          modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(5.dp)),
        ) {
          drawRoundRect(
            color = trackColor,
            size = size,
            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
          )
          if (hasData) {
            val gap = if (animatedMaleRatio in 0.01f..0.99f) 3.dp.toPx() else 0f
            val maleWidth = ((size.width - gap) * animatedMaleRatio).coerceAtLeast(0f)
            val femaleStart = maleWidth + gap
            val femaleWidth = (size.width - femaleStart).coerceAtLeast(0f)
            if (maleWidth > 0f) {
              drawRect(
                color = maleColor,
                topLeft = Offset.Zero,
                size = Size(maleWidth, size.height),
              )
            }
            if (femaleWidth > 0f) {
              drawRect(
                color = femaleColor,
                topLeft = Offset(femaleStart, 0f),
                size = Size(femaleWidth, size.height),
              )
            }
          }
        }

        // Male & Female summary readout
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          GenderLegendStat(
            label = stringResource(R.string.gender_male),
            count = summary.maleTotal,
            percent = summary.malePercent,
            dotColor = palette.maleAccent,
            testTag = "hero_male_total",
          )
          GenderLegendStat(
            label = stringResource(R.string.gender_female),
            count = summary.femaleTotal,
            percent = summary.femalePercent,
            dotColor = palette.femaleAccent,
            alignEnd = true,
            testTag = "hero_female_total",
          )
        }
      }
    }
  }
}

@Composable
private fun GenderLegendStat(
  label: String,
  count: Int,
  percent: Float,
  dotColor: Color,
  alignEnd: Boolean = false,
  testTag: String,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    modifier = Modifier.testTag(testTag),
  ) {
    if (!alignEnd) {
      Box(
        modifier = Modifier
          .size(8.dp)
          .clip(CircleShape)
          .background(dotColor),
      )
    }
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = count.toString(),
      style = CounterSmallStyle.copy(fontWeight = FontWeight.Bold),
      color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
      text = "(${String.format(Locale.US, "%.0f", percent)}%)",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (alignEnd) {
      Box(
        modifier = Modifier
          .size(8.dp)
          .clip(CircleShape)
          .background(dotColor),
      )
    }
  }
}

@Composable
private fun GenderColumnHeader(
  gender: Gender,
  total: Int,
  accentColor: Color,
  containerColor: Color,
  onContainerColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = containerColor,
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = if (gender == Gender.MALE) Icons.Rounded.Male else Icons.Rounded.Female,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = gender.label,
          style = MaterialTheme.typography.titleSmall,
          color = onContainerColor,
        )
      }
      Text(
        text = total.toString(),
        style = CounterSmallStyle.copy(fontWeight = FontWeight.Bold),
        color = accentColor,
      )
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CompactTallyCard(
  tally: BracketTally,
  shareFraction: Float,
  accentColor: Color,
  trackColor: Color,
  borderColor: Color,
  onIncrement: () -> Unit,
  onDecrement: () -> Unit,
  onOpenAdjust: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current
  var pulse by remember { mutableStateOf(false) }

  LaunchedEffect(pulse) {
    if (pulse) {
      delay(90)
      pulse = false
    }
  }

  val scale by animateFloatAsState(
    targetValue = if (pulse) 0.96f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessHigh),
    label = "compact_card_scale",
  )
  val animatedShare by animateFloatAsState(
    targetValue = shareFraction.coerceIn(0f, 1f),
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "compact_bar_share",
  )

  val tagPrefix = "${tally.gender.dbKey.lowercase()}_${tally.bracket.key}"

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      width = if (tally.count > 0) 1.25.dp else 1.dp,
      color = if (tally.count > 0) borderColor else MaterialTheme.colorScheme.outlineVariant,
    ),
    tonalElevation = if (tally.count > 0) 1.dp else 0.dp,
    modifier = modifier
      .scale(scale)
      .clip(RoundedCornerShape(16.dp))
      .combinedClickable(
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          pulse = true
          onIncrement()
        },
        onLongClick = {
          haptics.performHapticFeedback(HapticFeedbackType.LongPress)
          onOpenAdjust()
        },
        onClickLabel = stringResource(
          R.string.cd_increment_bracket,
          tally.gender.label,
          tally.bracket.label,
        ),
      )
      .testTag("tally_card_$tagPrefix"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Top row: age bracket label + tune icon button (48dp touch target)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 12.dp, top = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = tally.bracket.label,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
        )
        IconButton(
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onOpenAdjust()
          },
          modifier = Modifier.testTag("adjust_btn_$tagPrefix"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Tune,
            contentDescription = stringResource(
              R.string.cd_adjust_bracket,
              tally.gender.label,
              tally.bracket.label,
            ),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      // Bottom row: -1 button (48dp touch target) + crisp count
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(end = 12.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onDecrement()
          },
          enabled = tally.count > 0,
          modifier = Modifier.testTag("dec_btn_$tagPrefix"),
        ) {
          Box(
            modifier = Modifier
              .size(28.dp)
              .clip(CircleShape)
              .background(
                if (tally.count > 0) MaterialTheme.colorScheme.surfaceContainerHigh
                else MaterialTheme.colorScheme.surfaceContainerLow
              ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Remove,
              contentDescription = stringResource(
                R.string.cd_decrement_bracket,
                tally.gender.label,
                tally.bracket.label,
              ),
              tint = if (tally.count > 0) MaterialTheme.colorScheme.onSurface
              else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
              modifier = Modifier.size(16.dp),
            )
          }
        }

        Text(
          text = tally.count.toString(),
          style = CounterCardStyle,
          color = if (tally.count > 0) accentColor
          else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
          maxLines = 1,
          modifier = Modifier.testTag("count_val_$tagPrefix"),
        )
      }

      // Slim proportional share bar at bottom edge
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(4.dp)
          .background(trackColor.copy(alpha = 0.45f)),
      ) {
        if (animatedShare > 0f) {
          Box(
            modifier = Modifier
              .fillMaxWidth(animatedShare)
              .height(4.dp)
              .background(accentColor),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExpandedTallyCard(
  tally: BracketTally,
  shareFraction: Float,
  accentColor: Color,
  onAccentColor: Color,
  containerColor: Color,
  trackColor: Color,
  borderColor: Color,
  onIncrement: () -> Unit,
  onDecrement: () -> Unit,
  onOpenAdjust: () -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  var pulse by remember { mutableStateOf(false) }

  LaunchedEffect(pulse) {
    if (pulse) {
      delay(90)
      pulse = false
    }
  }

  val scale by animateFloatAsState(
    targetValue = if (pulse) 0.985f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessHigh),
    label = "expanded_card_scale",
  )
  val animatedShare by animateFloatAsState(
    targetValue = shareFraction.coerceIn(0f, 1f),
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "expanded_bar_share",
  )

  val tagPrefix = "${tally.gender.dbKey.lowercase()}_${tally.bracket.key}"

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      width = if (tally.count > 0) 1.25.dp else 1.dp,
      color = if (tally.count > 0) borderColor else MaterialTheme.colorScheme.outlineVariant,
    ),
    tonalElevation = if (tally.count > 0) 1.dp else 0.dp,
    modifier = Modifier
      .fillMaxWidth()
      .scale(scale)
      .clip(RoundedCornerShape(18.dp))
      .combinedClickable(
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          pulse = true
          onIncrement()
        },
        onLongClick = {
          haptics.performHapticFeedback(HapticFeedbackType.LongPress)
          onOpenAdjust()
        },
      )
      .testTag("expanded_card_$tagPrefix"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Bracket badge
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = containerColor,
        ) {
          Text(
            text = tally.bracket.label,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = accentColor,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = tally.count.toString(),
            style = CounterLargeCardStyle,
            color = if (tally.count > 0) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
          )
          Text(
            text = "${String.format(Locale.US, "%.1f", shareFraction * 100f)}% of ${tally.gender.label}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        // Manual Adjust button
        IconButton(
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onOpenAdjust()
          },
          modifier = Modifier.testTag("expanded_adjust_$tagPrefix"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Tune,
            contentDescription = stringResource(
              R.string.cd_adjust_bracket,
              tally.gender.label,
              tally.bracket.label,
            ),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        // Decrement button
        FilledTonalIconButton(
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onDecrement()
          },
          enabled = tally.count > 0,
          colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
          ),
          modifier = Modifier.testTag("expanded_dec_$tagPrefix"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Remove,
            contentDescription = stringResource(
              R.string.cd_decrement_bracket,
              tally.gender.label,
              tally.bracket.label,
            ),
          )
        }

        Spacer(modifier = Modifier.width(4.dp))

        // Primary Increment button
        FilledTonalIconButton(
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            pulse = true
            onIncrement()
          },
          colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = accentColor,
            contentColor = onAccentColor,
          ),
          modifier = Modifier.testTag("expanded_inc_$tagPrefix"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = stringResource(
              R.string.cd_increment_bracket,
              tally.gender.label,
              tally.bracket.label,
            ),
          )
        }
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(5.dp)
          .background(trackColor.copy(alpha = 0.45f)),
      ) {
        if (animatedShare > 0f) {
          Box(
            modifier = Modifier
              .fillMaxWidth(animatedShare)
              .height(5.dp)
              .background(accentColor),
          )
        }
      }
    }
  }
}
