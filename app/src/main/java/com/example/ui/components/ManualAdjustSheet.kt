package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AgeBracket
import com.example.data.Gender
import com.example.ui.AdjustTab
import com.example.ui.AdjustTarget
import com.example.ui.theme.CounterLargeCardStyle
import com.example.ui.theme.CounterSmallStyle
import com.example.ui.theme.DemoTallyThemeExtras

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ManualAdjustSheet(
  target: AdjustTarget,
  onDismiss: () -> Unit,
  onQuickDelta: (Gender, AgeBracket, Int) -> Unit,
  onApplyManual: (Gender, AgeBracket, AdjustTab, Int, String) -> Unit,
  onResetBracket: (Gender, AgeBracket) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val palette = DemoTallyThemeExtras.palette
  val haptics = LocalHapticFeedback.current

  val isMale = target.gender == Gender.MALE
  val accentColor = if (isMale) palette.maleAccent else palette.femaleAccent
  val containerColor = if (isMale) palette.maleContainer else palette.femaleContainer
  val onContainerColor = if (isMale) palette.maleOnContainer else palette.femaleOnContainer

  var selectedTab by remember(target.gender, target.bracket) { mutableStateOf(target.initialTab) }
  var amountText by remember(target.gender, target.bracket, selectedTab) {
    mutableStateOf(if (selectedTab == AdjustTab.SET) target.currentCount.toString() else "")
  }
  var noteText by remember(target.gender, target.bracket) { mutableStateOf("") }

  val parsedValue = amountText.trim().toIntOrNull()
  val previewCount: Int? = when {
    amountText.isBlank() -> null
    parsedValue == null || parsedValue < 0 -> null
    selectedTab == AdjustTab.ADD -> target.currentCount + parsedValue
    selectedTab == AdjustTab.REMOVE -> target.currentCount - parsedValue
    else -> parsedValue
  }

  val errorRes: Int? = when {
    amountText.isBlank() -> null
    parsedValue == null || parsedValue < 0 -> R.string.adjust_error_invalid
    selectedTab != AdjustTab.SET && parsedValue == 0 -> R.string.adjust_error_zero
    selectedTab == AdjustTab.REMOVE && (target.currentCount - parsedValue) < 0 -> R.string.adjust_error_negative
    else -> null
  }

  val canApply = amountText.isNotBlank() && parsedValue != null && errorRes == null

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 20.dp)
        .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(accentColor),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "${target.gender.label} · ${target.bracket.label}",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.adjust_current_count, target.currentCount),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("adjust_close_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.action_cancel),
          )
        }
      }

      // Live current count banner
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            FilledTonalButton(
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onQuickDelta(target.gender, target.bracket, -1)
              },
              enabled = target.currentCount > 0,
              colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = accentColor,
              ),
              modifier = Modifier
                .height(48.dp)
                .testTag("adjust_minus_one"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = stringResource(
                  R.string.cd_decrement_bracket,
                  target.gender.label,
                  target.bracket.label,
                ),
              )
            }
            Text(
              text = target.currentCount.toString(),
              style = CounterLargeCardStyle,
              color = onContainerColor,
            )
            FilledTonalButton(
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onQuickDelta(target.gender, target.bracket, 1)
              },
              colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = accentColor,
                contentColor = if (isMale) palette.maleOnAccent else palette.femaleOnAccent,
              ),
              modifier = Modifier
                .height(48.dp)
                .testTag("adjust_plus_one"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(
                  R.string.cd_increment_bracket,
                  target.gender.label,
                  target.bracket.label,
                ),
              )
            }
          }

          if (target.currentCount > 0) {
            TextButton(
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onResetBracket(target.gender, target.bracket)
              },
              modifier = Modifier.testTag("adjust_reset_bracket_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.RestartAlt,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(text = stringResource(R.string.action_reset))
            }
          }
        }
      }

      // Quick adjustment chips
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(R.string.adjust_quick_steps),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val steps = listOf(-10, -5, 5, 10, 25)
          steps.forEach { delta ->
            val enabled = delta > 0 || target.currentCount > 0
            val label = if (delta > 0) "+$delta" else "$delta"
            OutlinedButton(
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onQuickDelta(target.gender, target.bracket, delta)
              },
              enabled = enabled,
              border = BorderStroke(
                width = 1.dp,
                color = if (enabled) {
                  if (delta > 0) accentColor.copy(alpha = 0.45f)
                  else MaterialTheme.colorScheme.outline
                } else {
                  MaterialTheme.colorScheme.outlineVariant
                },
              ),
              modifier = Modifier
                .height(48.dp)
                .testTag("adjust_quick_${if (delta > 0) "plus_$delta" else "minus_${-delta}"}"),
            ) {
              Text(
                text = label,
                style = CounterSmallStyle.copy(fontWeight = FontWeight.Bold),
                color = if (enabled) {
                  if (delta > 0) accentColor else MaterialTheme.colorScheme.onSurface
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                },
              )
            }
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      // Manual Mode Tabs
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        AdjustTab.entries.forEachIndexed { index, tab ->
          val label = when (tab) {
            AdjustTab.ADD -> stringResource(R.string.adjust_mode_add)
            AdjustTab.REMOVE -> stringResource(R.string.adjust_mode_remove)
            AdjustTab.SET -> stringResource(R.string.adjust_mode_set)
          }
          val icon = when (tab) {
            AdjustTab.ADD -> Icons.Rounded.Add
            AdjustTab.REMOVE -> Icons.Rounded.Remove
            AdjustTab.SET -> Icons.Rounded.Edit
          }
          SegmentedButton(
            selected = selectedTab == tab,
            onClick = { selectedTab = tab },
            shape = SegmentedButtonDefaults.itemShape(index = index, count = AdjustTab.entries.size),
            icon = {
              Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            modifier = Modifier.testTag("adjust_tab_${tab.name.lowercase()}"),
          ) {
            Text(text = label, maxLines = 1)
          }
        }
      }

      // Amount input
      OutlinedTextField(
        value = amountText,
        onValueChange = { input ->
          if (input.length <= 7 && input.all { it.isDigit() }) {
            amountText = input
          }
        },
        label = {
          Text(
            text = if (selectedTab == AdjustTab.SET) {
              stringResource(R.string.adjust_exact_label)
            } else {
              stringResource(R.string.adjust_amount_label)
            }
          )
        },
        singleLine = true,
        isError = errorRes != null,
        supportingText = {
          when {
            errorRes != null -> Text(text = stringResource(errorRes))
            previewCount != null -> Text(
              text = stringResource(R.string.adjust_preview_result, previewCount.coerceAtLeast(0)),
              color = accentColor,
            )
          }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("adjust_amount_input"),
      )

      // Optional note
      OutlinedTextField(
        value = noteText,
        onValueChange = { if (it.length <= 60) noteText = it },
        label = { Text(text = stringResource(R.string.adjust_note_label)) },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("adjust_note_input"),
      )

      // Apply button
      Button(
        onClick = {
          val value = parsedValue ?: return@Button
          haptics.performHapticFeedback(HapticFeedbackType.LongPress)
          onApplyManual(target.gender, target.bracket, selectedTab, value, noteText)
        },
        enabled = canApply,
        colors = ButtonDefaults.buttonColors(
          containerColor = accentColor,
          contentColor = if (isMale) palette.maleOnAccent else palette.femaleOnAccent,
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("adjust_apply_button"),
      ) {
        Text(
          text = if (previewCount != null && canApply) {
            "${stringResource(R.string.action_apply)} (${previewCount.coerceAtLeast(0)})"
          } else {
            stringResource(R.string.action_apply)
          },
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}
