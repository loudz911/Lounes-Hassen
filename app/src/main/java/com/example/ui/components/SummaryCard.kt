package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AttendanceCode
import com.example.model.Employee
import com.example.model.EmployeeTotals
import com.example.ui.theme.PointageTheme
import com.example.util.Formatters

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SummaryCard(
  employee: Employee,
  totals: EmployeeTotals,
  onOpenAiAssistant: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = PointageTheme.extendedColors
  val isNegative = totals.remaining < 0

  Column(modifier = modifier.fillMaxWidth()) {
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, ext.line),
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${employee.name} · ${stringResource(R.string.reste_a_payer_suffix)}",
              style = MaterialTheme.typography.bodyMedium,
              color = ext.muted,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = Formatters.formatDinar(totals.remaining),
              style = MaterialTheme.typography.headlineLarge,
              color = if (isNegative) ext.warn else MaterialTheme.colorScheme.onSurface,
            )
          }

          Spacer(modifier = Modifier.width(8.dp))

          OutlinedButton(
            onClick = onOpenAiAssistant,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            colors = ButtonDefaults.outlinedButtonColors(
              containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
              contentColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("open_ai_assistant_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.AutoAwesome,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.ai_assistant_button),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.monthly_salary),
            style = MaterialTheme.typography.bodyLarge,
            color = ext.muted,
          )
          Text(
            text = Formatters.formatDinar(totals.salary),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.total_advances),
            style = MaterialTheme.typography.bodyLarge,
            color = ext.muted,
          )
          val advText =
            if (totals.advances > 0) "−\u00A0${Formatters.formatDinar(totals.advances)}"
            else Formatters.formatDinar(0)
          Text(
            text = advText,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          CountChip(
            label = "T × ${totals.tCount}",
            accentDotColor = ext.codeT,
            hasItems = totals.tCount > 0,
          )
          CountChip(
            label = "DM × ${totals.dmCount}",
            accentDotColor = ext.codeDM,
            hasItems = totals.dmCount > 0,
          )
          CountChip(
            label = "JD × ${totals.jdCount}",
            accentDotColor = ext.codeJD,
            hasItems = totals.jdCount > 0,
          )
          CountChip(
            label = "NT × ${totals.ntCount}",
            accentDotColor = ext.codeNT,
            hasItems = totals.ntCount > 0,
          )
          CountChip(
            label = "${stringResource(R.string.non_pointes)} × ${totals.noneCount}",
            accentDotColor = null,
            hasItems = false,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Text(
      text =
        "Tarifs par jour : " +
          AttendanceCode.entries.joinToString(" · ") {
            "${it.code} ${Formatters.formatDinar(employee.rateFor(it))}"
          },
      style = MaterialTheme.typography.bodyMedium,
      color = ext.muted,
      modifier = Modifier.padding(horizontal = 2.dp),
    )
  }
}

@Composable
private fun CountChip(
  label: String,
  accentDotColor: androidx.compose.ui.graphics.Color?,
  hasItems: Boolean,
) {
  val ext = PointageTheme.extendedColors
  val borderColor = if (hasItems && accentDotColor != null) accentDotColor else ext.line

  Surface(
    shape = RoundedCornerShape(999.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, borderColor),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color =
        if (hasItems && accentDotColor != null) accentDotColor
        else MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
    )
  }
}
