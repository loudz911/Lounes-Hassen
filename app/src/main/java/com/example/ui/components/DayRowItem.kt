package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AttendanceCode
import com.example.model.DayRecord
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PointageTheme
import com.example.util.Formatters

@Composable
fun DayRowItem(
  record: DayRecord,
  isAdvancePanelOpen: Boolean,
  onToggleCode: (AttendanceCode) -> Unit,
  onToggleAdvancePanel: () -> Unit,
  onSaveAdvance: (String) -> Unit,
  onClearAdvance: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = PointageTheme.extendedColors
  val dayNumText = "%02d".format(record.day)

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // Date column
      Column(
        modifier = Modifier.width(44.dp),
        horizontalAlignment = Alignment.Start,
      ) {
        Text(
          text = dayNumText,
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 16.sp,
          lineHeight = 18.sp,
          color =
            if (record.isToday) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onBackground,
          textDecoration = if (record.isToday) TextDecoration.Underline else TextDecoration.None,
        )
        Text(
          text = record.dayOfWeekLabel,
          style = MaterialTheme.typography.labelSmall,
          color = ext.muted,
        )
      }

      // 4 code buttons (T, DM, JD, NT)
      Row(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        AttendanceCode.entries.forEach { item ->
          val isSelected = record.code == item
          val bgColor =
            if (isSelected) ext.containerFor(item) else MaterialTheme.colorScheme.surface
          val fgColor =
            if (isSelected) ext.onContainerFor(item) else MaterialTheme.colorScheme.onSurface
          val border =
            if (isSelected) BorderStroke(1.dp, ext.containerFor(item))
            else BorderStroke(1.dp, ext.line)

          Surface(
            onClick = { onToggleCode(item) },
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .semantics {
                selected = isSelected
                contentDescription = "${item.label} pour le ${record.longDateLabel}"
              }
              .testTag("code_button_${record.day}_${item.code}"),
            shape = RoundedCornerShape(10.dp),
            color = bgColor,
            border = border,
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = item.code,
                style = MaterialTheme.typography.labelLarge,
                color = fgColor,
                maxLines = 1,
              )
            }
          }
        }
      }

      // Advance button (+ or compact amount)
      val hasAdvance = record.advance != null && record.advance > 0
      val advLabel = Formatters.formatAdvanceBadge(record.advance)
      val advDescription =
        if (hasAdvance) {
          "Avance du ${record.longDateLabel} : ${record.advance} dinars, modifier"
        } else {
          "Ajouter une avance le ${record.longDateLabel}"
        }
      val primaryColor = MaterialTheme.colorScheme.primary
      val lineColor = ext.line

      if (hasAdvance) {
        Surface(
          onClick = onToggleAdvancePanel,
          modifier = Modifier
            .width(56.dp)
            .heightIn(min = 48.dp)
            .semantics { contentDescription = advDescription }
            .testTag("advance_button_${record.day}"),
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.5.dp, primaryColor),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 3.dp),
          ) {
            Text(
              text = advLabel,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Clip,
            )
          }
        }
      } else {
        val shape = RoundedCornerShape(10.dp)
        Box(
          modifier = Modifier
            .width(56.dp)
            .heightIn(min = 48.dp)
            .clip(shape)
            .drawBehind {
              val strokeWidth = 1.2.dp.toPx()
              val corner = 10.dp.toPx()
              drawRoundRect(
                color = lineColor,
                style = Stroke(
                  width = strokeWidth,
                  pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                ),
                cornerRadius = CornerRadius(corner, corner),
              )
            }
            .clickable(role = Role.Button, onClick = onToggleAdvancePanel)
            .semantics { contentDescription = advDescription }
            .testTag("advance_button_${record.day}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = advLabel,
            style = MaterialTheme.typography.labelMedium,
            color = ext.muted,
            maxLines = 1,
          )
        }
      }
    }

    // Inline expandable advance editor
    AnimatedVisibility(
      visible = isAdvancePanelOpen,
      enter = expandVertically() + fadeIn(),
      exit = shrinkVertically() + fadeOut(),
    ) {
      AdvanceEditorPanel(
        day = record.day,
        longDateLabel = record.longDateLabel,
        initialAdvance = record.advance,
        onSave = onSaveAdvance,
        onClear = onClearAdvance,
      )
    }

    HorizontalDivider(color = ext.line, thickness = 1.dp)
  }
}

@Composable
private fun AdvanceEditorPanel(
  day: Int,
  longDateLabel: String,
  initialAdvance: Int?,
  onSave: (String) -> Unit,
  onClear: () -> Unit,
) {
  val ext = PointageTheme.extendedColors
  var textValue by remember(day, initialAdvance) {
    mutableStateOf(initialAdvance?.toString().orEmpty())
  }
  val focusRequester = remember { FocusRequester() }

  LaunchedEffect(day) {
    focusRequester.requestFocus()
  }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 4.dp, bottom = 10.dp),
  ) {
    Text(
      text = "Avance du $longDateLabel (DA)",
      style = MaterialTheme.typography.bodyMedium,
      color = ext.muted,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedTextField(
        value = textValue,
        onValueChange = { input ->
          textValue = input.filter { it.isDigit() }
        },
        placeholder = {
          Text(
            text = "0",
            style = MaterialTheme.typography.labelMedium,
            color = ext.muted,
          )
        },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
        keyboardOptions = KeyboardOptions(
          keyboardType = KeyboardType.Number,
          imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(
          onDone = { onSave(textValue) }
        ),
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = MaterialTheme.colorScheme.surface,
          unfocusedContainerColor = MaterialTheme.colorScheme.surface,
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = ext.line,
        ),
        modifier = Modifier
          .weight(1f)
          .focusRequester(focusRequester)
          .testTag("advance_input_$day"),
      )

      Button(
        onClick = { onSave(textValue) },
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("advance_save_$day"),
      ) {
        Text(
          text = stringResource(R.string.btn_validate),
          style = MaterialTheme.typography.labelLarge,
        )
      }

      OutlinedButton(
        onClick = onClear,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, ext.line),
        colors = ButtonDefaults.outlinedButtonColors(
          containerColor = MaterialTheme.colorScheme.surface,
          contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("advance_clear_$day"),
      ) {
        Text(
          text = stringResource(R.string.btn_clear),
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}
