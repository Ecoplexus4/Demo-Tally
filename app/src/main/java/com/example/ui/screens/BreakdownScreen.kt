package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BracketRowSummary
import com.example.data.DemographicSummary
import com.example.ui.theme.CounterSmallStyle
import com.example.ui.theme.CounterStatStyle
import com.example.ui.theme.DemoTallyThemeExtras
import java.util.Locale

@Composable
fun BreakdownScreen(
  summary: DemographicSummary,
  shareTextProvider: () -> String,
  onCopiedMessage: (String) -> Unit,
  onNavigateToTally: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val palette = DemoTallyThemeExtras.palette
  val copiedMsg = stringResource(R.string.breakdown_copied)
  val chooserTitle = stringResource(R.string.share_chooser_title)

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    if (summary.grandTotal == 0) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 480.dp)
          .padding(horizontal = 28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
          modifier = Modifier.size(72.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.BarChart,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(36.dp),
            )
          }
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
          text = stringResource(R.string.breakdown_empty_title),
          style = MaterialTheme.typography.titleLarge,
          textAlign = TextAlign.Center,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = stringResource(R.string.breakdown_empty_body),
          style = MaterialTheme.typography.bodyMedium,
          textAlign = TextAlign.Center,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(22.dp))
        Button(
          onClick = onNavigateToTally,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .height(48.dp)
            .testTag("breakdown_empty_cta"),
        ) {
          Text(text = stringResource(R.string.action_go_to_tally))
        }
      }
      return@Box
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 860.dp),
      contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Quick Share / Copy Row
      item(key = "export_actions") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = {
              val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
              clipboard.setPrimaryClip(ClipData.newPlainText("DemoTally Summary", shareTextProvider()))
              onCopiedMessage(copiedMsg)
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("copy_summary_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = stringResource(R.string.cd_copy_summary),
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = stringResource(R.string.action_copy))
          }
          FilledTonalButton(
            onClick = {
              val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "DemoTally Demographic Summary")
                putExtra(Intent.EXTRA_TEXT, shareTextProvider())
              }
              context.startActivity(Intent.createChooser(sendIntent, chooserTitle))
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("share_summary_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Share,
              contentDescription = stringResource(R.string.cd_share_summary),
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = stringResource(R.string.action_share))
          }
        }
      }

      // 2x2 Key Metrics
      item(key = "stats_grid") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            MetricTile(
              label = stringResource(R.string.breakdown_stat_total),
              value = summary.grandTotal.toString(),
              accentColor = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1f),
            )
            MetricTile(
              label = stringResource(R.string.breakdown_stat_largest),
              value = summary.largestGroupLabel,
              accentColor = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            MetricTile(
              label = stringResource(R.string.breakdown_stat_male),
              value = "${String.format(Locale.US, "%.1f", summary.malePercent)}% (${summary.maleTotal})",
              accentColor = palette.maleAccent,
              modifier = Modifier.weight(1f),
            )
            MetricTile(
              label = stringResource(R.string.breakdown_stat_female),
              value = "${String.format(Locale.US, "%.1f", summary.femalePercent)}% (${summary.femaleTotal})",
              accentColor = palette.femaleAccent,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Mirrored Population Pyramid Card
      item(key = "population_pyramid") {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("population_pyramid_card"),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(R.string.breakdown_pyramid_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                LegendPill(label = stringResource(R.string.gender_male), color = palette.maleAccent)
                LegendPill(label = stringResource(R.string.gender_female), color = palette.femaleAccent)
              }
            }

            // Oldest (65+) at top to youngest (0-4) at bottom — standard demographic pyramid
            val orderedRows = summary.rows.asReversed()
            val maxSingle = summary.maxBracketSingleGender.coerceAtLeast(1)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              orderedRows.forEach { row ->
                PyramidRow(
                  row = row,
                  maxSingle = maxSingle,
                  maleColor = palette.maleAccent,
                  maleTrack = palette.maleTrack,
                  femaleColor = palette.femaleAccent,
                  femaleTrack = palette.femaleTrack,
                )
              }
            }
          }
        }
      }

      // Detailed Breakdown Table
      item(key = "breakdown_table") {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("breakdown_table_card"),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 12.dp),
          ) {
            Text(
              text = stringResource(R.string.breakdown_table_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Table header
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(horizontal = 16.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(R.string.breakdown_col_bracket),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1.2f),
              )
              Text(
                text = stringResource(R.string.breakdown_col_male),
                style = MaterialTheme.typography.labelMedium,
                color = palette.maleAccent,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = stringResource(R.string.breakdown_col_female),
                style = MaterialTheme.typography.labelMedium,
                color = palette.femaleAccent,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = stringResource(R.string.breakdown_col_total),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = stringResource(R.string.breakdown_col_pct),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1.1f),
              )
            }

            summary.rows.forEachIndexed { idx, row ->
              val pct = if (summary.grandTotal == 0) 0f
              else (row.total.toFloat() / summary.grandTotal.toFloat()) * 100f
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = row.bracket.label,
                  style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1.2f),
                )
                Text(
                  text = row.maleCount.toString(),
                  style = CounterSmallStyle,
                  color = if (row.maleCount > 0) palette.maleAccent
                  else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                  textAlign = TextAlign.End,
                  modifier = Modifier.weight(1f),
                )
                Text(
                  text = row.femaleCount.toString(),
                  style = CounterSmallStyle,
                  color = if (row.femaleCount > 0) palette.femaleAccent
                  else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                  textAlign = TextAlign.End,
                  modifier = Modifier.weight(1f),
                )
                Text(
                  text = row.total.toString(),
                  style = CounterSmallStyle.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onSurface,
                  textAlign = TextAlign.End,
                  modifier = Modifier.weight(1f),
                )
                Text(
                  text = "${String.format(Locale.US, "%.1f", pct)}%",
                  style = CounterSmallStyle,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.End,
                  modifier = Modifier.weight(1.1f),
                )
              }
              if (idx < summary.rows.lastIndex) {
                HorizontalDivider(
                  color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                  modifier = Modifier.padding(horizontal = 16.dp),
                )
              }
            }

            // Footer Total row
            HorizontalDivider(
              color = MaterialTheme.colorScheme.outline,
              modifier = Modifier.padding(horizontal = 16.dp),
            )
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(horizontal = 16.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(R.string.label_grand_total),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1.2f),
              )
              Text(
                text = summary.maleTotal.toString(),
                style = CounterSmallStyle.copy(fontWeight = FontWeight.Bold),
                color = palette.maleAccent,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = summary.femaleTotal.toString(),
                style = CounterSmallStyle.copy(fontWeight = FontWeight.Bold),
                color = palette.femaleAccent,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = summary.grandTotal.toString(),
                style = CounterSmallStyle.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = "100%",
                style = CounterSmallStyle.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1.1f),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MetricTile(
  label: String,
  value: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = value,
        style = CounterStatStyle,
        color = accentColor,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun LegendPill(label: String, color: Color) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Box(
      modifier = Modifier
        .size(8.dp)
        .clip(CircleShape)
        .background(color),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun PyramidRow(
  row: BracketRowSummary,
  maxSingle: Int,
  maleColor: Color,
  maleTrack: Color,
  femaleColor: Color,
  femaleTrack: Color,
) {
  val maleFraction by animateFloatAsState(
    targetValue = (row.maleCount.toFloat() / maxSingle.toFloat()).coerceIn(0f, 1f),
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "pyramid_male_${row.bracket.key}",
  )
  val femaleFraction by animateFloatAsState(
    targetValue = (row.femaleCount.toFloat() / maxSingle.toFloat()).coerceIn(0f, 1f),
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "pyramid_female_${row.bracket.key}",
  )

  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    // Male count label
    Text(
      text = row.maleCount.toString(),
      style = CounterSmallStyle.copy(
        fontWeight = if (row.maleCount > 0) FontWeight.Bold else FontWeight.Normal,
      ),
      color = if (row.maleCount > 0) maleColor
      else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
      textAlign = TextAlign.End,
      modifier = Modifier.width(34.dp),
    )

    // Male bar growing leftward from center
    Canvas(
      modifier = Modifier
        .weight(1f)
        .height(16.dp),
    ) {
      val radius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
      drawRoundRect(color = maleTrack.copy(alpha = 0.45f), size = size, cornerRadius = radius)
      val barW = size.width * maleFraction
      if (barW > 0f) {
        drawRoundRect(
          color = maleColor,
          topLeft = Offset(size.width - barW, 0f),
          size = Size(barW, size.height),
          cornerRadius = radius,
        )
      }
    }

    // Center age bracket label
    Text(
      text = row.bracket.label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.Center,
      modifier = Modifier.width(46.dp),
    )

    // Female bar growing rightward from center
    Canvas(
      modifier = Modifier
        .weight(1f)
        .height(16.dp),
    ) {
      val radius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
      drawRoundRect(color = femaleTrack.copy(alpha = 0.45f), size = size, cornerRadius = radius)
      val barW = size.width * femaleFraction
      if (barW > 0f) {
        drawRoundRect(
          color = femaleColor,
          topLeft = Offset.Zero,
          size = Size(barW, size.height),
          cornerRadius = radius,
        )
      }
    }

    // Female count label
    Text(
      text = row.femaleCount.toString(),
      style = CounterSmallStyle.copy(
        fontWeight = if (row.femaleCount > 0) FontWeight.Bold else FontWeight.Normal,
      ),
      color = if (row.femaleCount > 0) femaleColor
      else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
      textAlign = TextAlign.Start,
      modifier = Modifier.width(34.dp),
    )
  }
}
