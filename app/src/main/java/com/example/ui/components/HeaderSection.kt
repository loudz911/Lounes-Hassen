package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Employee
import com.example.model.EmployeeTotals
import com.example.model.SaveStatus
import com.example.model.ThemeMode
import com.example.ui.theme.PointageTheme
import com.example.util.Formatters
import com.example.util.MonthYear

@Composable
fun HeaderSection(
  monthYear: MonthYear,
  employees: List<Employee>,
  selectedEmployeeId: String,
  totalsByEmployee: Map<String, EmployeeTotals>,
  saveStatus: SaveStatus,
  themeMode: ThemeMode,
  onPrevMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onSelectEmployee: (String) -> Unit,
  onCycleTheme: () -> Unit,
  onManageEmployees: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = PointageTheme.extendedColors

  Surface(
    modifier = modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.background,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .statusBarsPadding(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 640.dp)
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            onClick = onPrevMonth,
            modifier = Modifier
              .size(48.dp)
              .testTag("prev_month_button"),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.line),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
              contentDescription = stringResource(R.string.prev_month_desc),
              tint = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(11.dp),
            )
          }

          Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = Formatters.monthTitle(monthYear),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onBackground,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            val statusText =
              when (saveStatus) {
                SaveStatus.SAVED -> stringResource(R.string.saved_on_phone)
                SaveStatus.ERROR -> stringResource(R.string.save_failed)
                SaveStatus.IDLE -> ""
              }
            val statusColor =
              if (saveStatus == SaveStatus.ERROR) ext.warn else ext.muted
            Text(
              text = statusText,
              style = MaterialTheme.typography.labelSmall,
              color = statusColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Surface(
            onClick = onCycleTheme,
            modifier = Modifier
              .size(48.dp)
              .testTag("theme_toggle_button"),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.line),
          ) {
            val themeIcon =
              when (themeMode) {
                ThemeMode.SYSTEM -> Icons.Outlined.BrightnessAuto
                ThemeMode.LIGHT -> Icons.Outlined.LightMode
                ThemeMode.DARK -> Icons.Outlined.DarkMode
              }
            Icon(
              imageVector = themeIcon,
              contentDescription = stringResource(R.string.theme_toggle_desc),
              tint = ext.muted,
              modifier = Modifier.padding(12.dp),
            )
          }

          Surface(
            onClick = onNextMonth,
            modifier = Modifier
              .size(48.dp)
              .testTag("next_month_button"),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.line),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = stringResource(R.string.next_month_desc),
              tint = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(11.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (employees.size <= 2) {
            Row(
              modifier = Modifier.weight(1f),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              employees.forEach { emp ->
                EmployeeTabCard(
                  employee = emp,
                  totals = totalsByEmployee[emp.id] ?: EmployeeTotals(),
                  isSelected = emp.id == selectedEmployeeId,
                  onClick = { onSelectEmployee(emp.id) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          } else {
            LazyRow(
              modifier = Modifier.weight(1f),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              items(employees, key = { it.id }) { emp ->
                EmployeeTabCard(
                  employee = emp,
                  totals = totalsByEmployee[emp.id] ?: EmployeeTotals(),
                  isSelected = emp.id == selectedEmployeeId,
                  onClick = { onSelectEmployee(emp.id) },
                  modifier = Modifier.widthIn(min = 148.dp),
                )
              }
            }
          }

          Surface(
            onClick = onManageEmployees,
            modifier = Modifier
              .width(54.dp)
              .heightIn(min = 54.dp)
              .testTag("manage_employees_button"),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.line),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Outlined.ManageAccounts,
                contentDescription = stringResource(R.string.manage_employees_desc),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
              )
            }
          }
        }
      }
      HorizontalDivider(color = ext.line, thickness = 1.dp)
    }
  }
}

@Composable
private fun EmployeeTabCard(
  employee: Employee,
  totals: EmployeeTotals,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = PointageTheme.extendedColors
  val borderStroke =
    if (isSelected) {
      BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    } else {
      BorderStroke(1.dp, ext.line)
    }

  Surface(
    onClick = onClick,
    modifier = modifier
      .heightIn(min = 54.dp)
      .semantics { selected = isSelected }
      .testTag("employee_tab_${employee.id}"),
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surface,
    border = borderStroke,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = employee.name,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "Reste ${Formatters.formatDinar(totals.remaining)}",
        style = MaterialTheme.typography.labelMedium,
        color = if (totals.remaining < 0) ext.warn else ext.muted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
