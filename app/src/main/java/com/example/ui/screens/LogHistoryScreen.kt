package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Gender
import com.example.data.LogEntry
import com.example.data.LogSource
import com.example.ui.LogFilter
import com.example.ui.theme.CounterSmallStyle
import com.example.ui.theme.DemoTallyThemeExtras
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LogHistoryScreen(
  logs: List<LogEntry>,
  allLogsCount: Int,
  activeFilter: LogFilter,
  onFilterSelected: (LogFilter) -> Unit,
  onUndoEntry: (Long) -> Unit,
  onRequestClearLog: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = DemoTallyThemeExtras.palette
  val timeFormatter = remember { SimpleDateFormat("h:mm:ss a", Locale.getDefault()) }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 860.dp),
    ) {
      // Filter row + clear log action
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 12.dp, end = 8.dp, top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        LazyRow(
          modifier = Modifier.weight(1f),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          contentPadding = PaddingValues(end = 8.dp),
        ) {
          items(LogFilter.entries) { filter ->
            val label = when (filter) {
              LogFilter.ALL -> stringResource(R.string.log_filter_all)
              LogFilter.MALE -> stringResource(R.string.gender_male)
              LogFilter.FEMALE -> stringResource(R.string.gender_female)
              LogFilter.MANUAL -> stringResource(R.string.log_filter_manual)
            }
            FilterChip(
              selected = activeFilter == filter,
              onClick = { onFilterSelected(filter) },
              label = { Text(text = label) },
              modifier = Modifier.testTag("log_filter_${filter.name.lowercase()}"),
            )
          }
        }
        if (allLogsCount > 0) {
          TextButton(
            onClick = onRequestClearLog,
            modifier = Modifier.testTag("clear_log_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = stringResource(R.string.action_clear_log))
          }
        }
      }

      if (logs.isEmpty()) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
          verticalArrangement = Arrangement.Center,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.size(68.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(34.dp),
              )
            }
          }
          Spacer(modifier = Modifier.height(16.dp))
          Text(
            text = stringResource(R.string.log_empty_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.log_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 28.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(items = logs, key = { it.id }) { entry ->
            val dotColor = when (entry.gender) {
              Gender.MALE -> palette.maleAccent
              Gender.FEMALE -> palette.femaleAccent
              null -> MaterialTheme.colorScheme.error
            }
            val sourceLabel = when (entry.source) {
              LogSource.TAP -> stringResource(R.string.log_source_tap)
              LogSource.MANUAL_ADD -> stringResource(R.string.log_source_manual_add)
              LogSource.MANUAL_REMOVE -> stringResource(R.string.log_source_manual_remove)
              LogSource.SET_EXACT -> stringResource(R.string.log_source_set_exact)
              LogSource.RESET_BRACKET -> stringResource(R.string.log_source_reset_bracket)
              LogSource.RESET_ALL -> stringResource(R.string.log_source_reset_all)
              LogSource.UNDO -> stringResource(R.string.log_source_undo)
            }
            val title = if (entry.gender != null && entry.bracket != null) {
              "${entry.gender.label} · ${entry.bracket.label}"
            } else {
              stringResource(R.string.action_reset_all)
            }
            val deltaText = when {
              entry.delta > 0 -> "+${entry.delta}"
              entry.delta < 0 -> "${entry.delta}"
              else -> "0"
            }
            val deltaBg = when {
              entry.delta > 0 -> MaterialTheme.colorScheme.primaryContainer
              entry.delta < 0 -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
              else -> MaterialTheme.colorScheme.surfaceContainerHigh
            }
            val deltaFg = when {
              entry.delta > 0 -> MaterialTheme.colorScheme.onPrimaryContainer
              entry.delta < 0 -> MaterialTheme.colorScheme.error
              else -> MaterialTheme.colorScheme.onSurfaceVariant
            }

            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("log_entry_${entry.id}"),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Text(
                      text = title,
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Surface(
                      shape = RoundedCornerShape(6.dp),
                      color = deltaBg,
                    ) {
                      Text(
                        text = deltaText,
                        style = CounterSmallStyle.copy(fontWeight = FontWeight.Bold),
                        color = deltaFg,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                      )
                    }
                  }
                  Text(
                    text = buildString {
                      append(sourceLabel)
                      append(" • ")
                      append("${entry.previousCount} → ${entry.newCount}")
                      append(" • ")
                      append(timeFormatter.format(Date(entry.timestamp)))
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  if (entry.note.isNotBlank()) {
                    Text(
                      text = entry.note,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    )
                  }
                }
                if (entry.canUndo) {
                  IconButton(
                    onClick = { onUndoEntry(entry.id) },
                    modifier = Modifier.testTag("log_undo_${entry.id}"),
                  ) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Rounded.Undo,
                      contentDescription = stringResource(R.string.cd_undo_last),
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                } else {
                  Spacer(modifier = Modifier.width(8.dp))
                }
              }
            }
          }
        }
      }
    }
  }
}
