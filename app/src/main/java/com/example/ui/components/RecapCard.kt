package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Employee
import com.example.model.EmployeeTotals
import com.example.ui.theme.PointageTheme
import com.example.util.Formatters

@Composable
fun RecapSection(
  employees: List<Employee>,
  totalsByEmployee: Map<String, EmployeeTotals>,
  onExportClick: () -> Unit,
  onImportClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = PointageTheme.extendedColors
  val totalSalary = employees.sumOf { totalsByEmployee[it.id]?.salary ?: 0 }
  val totalAdvances = employees.sumOf { totalsByEmployee[it.id]?.advances ?: 0 }
  val totalRemaining = employees.sumOf { totalsByEmployee[it.id]?.remaining ?: 0 }

  Column(modifier = modifier.fillMaxWidth()) {
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, ext.line),
    ) {
      Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
        // Header row
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Spacer(modifier = Modifier.weight(1.1f))
          Text(
            text = stringResource(R.string.table_salary),
            style = MaterialTheme.typography.labelSmall,
            color = ext.muted,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.weight(1f),
          )
          Text(
            text = stringResource(R.string.table_advances),
            style = MaterialTheme.typography.labelSmall,
            color = ext.muted,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.weight(1f),
          )
          Text(
            text = stringResource(R.string.table_remaining),
            style = MaterialTheme.typography.labelSmall,
            color = ext.muted,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.weight(1f),
          )
        }
        HorizontalDivider(color = ext.line, thickness = 1.dp)

        // Employee rows
        employees.forEach { emp ->
          val t = totalsByEmployee[emp.id] ?: EmployeeTotals()
          RecapRow(
            label = emp.name,
            salary = t.salary,
            advances = t.advances,
            remaining = t.remaining,
            isTotal = false,
          )
          HorizontalDivider(color = ext.line, thickness = 1.dp)
        }

        // Grand total row
        RecapRow(
          label = stringResource(R.string.table_total),
          salary = totalSalary,
          advances = totalAdvances,
          remaining = totalRemaining,
          isTotal = true,
        )
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Text(
      text = stringResource(R.string.legend_hint),
      style = MaterialTheme.typography.bodyMedium,
      color = ext.muted,
      modifier = Modifier.padding(horizontal = 2.dp),
    )

    Spacer(modifier = Modifier.height(20.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedButton(
        onClick = onExportClick,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, ext.line),
        colors = ButtonDefaults.outlinedButtonColors(
          containerColor = MaterialTheme.colorScheme.surface,
          contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp)
          .testTag("export_backup_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.Download,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.btn_export),
          style = MaterialTheme.typography.labelLarge,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      OutlinedButton(
        onClick = onImportClick,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, ext.line),
        colors = ButtonDefaults.outlinedButtonColors(
          containerColor = MaterialTheme.colorScheme.surface,
          contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp)
          .testTag("import_backup_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.FolderOpen,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.btn_import),
          style = MaterialTheme.typography.labelLarge,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun RecapRow(
  label: String,
  salary: Int,
  advances: Int,
  remaining: Int,
  isTotal: Boolean,
) {
  val ext = PointageTheme.extendedColors
  val weight = if (isTotal) FontWeight.Bold else FontWeight.SemiBold
  val numWeight = if (isTotal) FontWeight.Bold else FontWeight.Medium

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 11.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyLarge,
      fontWeight = weight,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1.1f),
    )
    Text(
      text = Formatters.formatInt(salary),
      style = MaterialTheme.typography.labelMedium,
      fontWeight = numWeight,
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.End,
      maxLines = 1,
      modifier = Modifier.weight(1f),
    )
    Text(
      text = Formatters.formatInt(advances),
      style = MaterialTheme.typography.labelMedium,
      fontWeight = numWeight,
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.End,
      maxLines = 1,
      modifier = Modifier.weight(1f),
    )
    Text(
      text = Formatters.formatInt(remaining),
      style = MaterialTheme.typography.labelMedium,
      fontWeight = numWeight,
      color = if (remaining < 0) ext.warn else MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.End,
      maxLines = 1,
      modifier = Modifier.weight(1f),
    )
  }
}
