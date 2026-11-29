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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.AiAssistantState
import com.example.ui.theme.PointageTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiAssistantSheet(
  aiState: AiAssistantState,
  selectedEmployeeName: String,
  onAskQuestion: (String) -> Unit,
  onCopied: () -> Unit,
  onDismiss: () -> Unit,
) {
  val ext = PointageTheme.extendedColors
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var promptInput by rememberSaveable { mutableStateOf("") }
  val clipboardManager = LocalClipboardManager.current

  val summaryPrompt =
    "Fais un bilan clair et synthétique des présences, salaires, avances et restes à payer pour ce mois."
  val whatsappPrompt =
    "Rédige un message WhatsApp court, poli et précis pour $selectedEmployeeName récapitulant ses jours travaillés, ses avances et son reste à payer ce mois-ci."
  val advancesPrompt =
    "Analyse les avances prises par les deux employés ce mois-ci, signale tout solde négatif ou avance élevée, et indique la trésorerie totale restante à prévoir."

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.background,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 16.dp)
        .padding(bottom = 20.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.AutoAwesome,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
        Text(
          text = stringResource(R.string.ai_sheet_title),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      Spacer(modifier = Modifier.height(4.dp))

      Text(
        text = stringResource(R.string.ai_sheet_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = ext.muted,
      )

      Spacer(modifier = Modifier.height(12.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        AssistChip(
          onClick = { onAskQuestion(summaryPrompt) },
          label = { Text(stringResource(R.string.ai_chip_summary)) },
          colors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurface,
          ),
          border = BorderStroke(1.dp, ext.line),
          modifier = Modifier.testTag("ai_chip_summary"),
        )
        AssistChip(
          onClick = { onAskQuestion(whatsappPrompt) },
          label = { Text(stringResource(R.string.ai_chip_whatsapp)) },
          colors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurface,
          ),
          border = BorderStroke(1.dp, ext.line),
          modifier = Modifier.testTag("ai_chip_whatsapp"),
        )
        AssistChip(
          onClick = { onAskQuestion(advancesPrompt) },
          label = { Text(stringResource(R.string.ai_chip_advances)) },
          colors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurface,
          ),
          border = BorderStroke(1.dp, ext.line),
          modifier = Modifier.testTag("ai_chip_advances"),
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = promptInput,
          onValueChange = { promptInput = it },
          placeholder = {
            Text(
              text = stringResource(R.string.ai_prompt_placeholder),
              style = MaterialTheme.typography.bodyMedium,
              color = ext.muted,
            )
          },
          maxLines = 3,
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
          keyboardActions = KeyboardActions(
            onSend = {
              val trimmed = promptInput.trim()
              if (trimmed.isNotEmpty() && aiState !is AiAssistantState.Loading) {
                onAskQuestion(trimmed)
              }
            }
          ),
          shape = RoundedCornerShape(12.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = ext.line,
          ),
          modifier = Modifier
            .weight(1f)
            .testTag("ai_prompt_input"),
        )

        FilledIconButton(
          onClick = {
            val trimmed = promptInput.trim()
            if (trimmed.isNotEmpty()) {
              onAskQuestion(trimmed)
            }
          },
          enabled = promptInput.isNotBlank() && aiState !is AiAssistantState.Loading,
          colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
          modifier = Modifier
            .size(50.dp)
            .testTag("ai_send_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Send,
            contentDescription = stringResource(R.string.ai_send_desc),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      when (aiState) {
        AiAssistantState.Idle -> Unit

        AiAssistantState.Loading -> {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.line),
          ) {
            Row(
              modifier = Modifier.padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.5.dp,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "Analyse en cours…",
                style = MaterialTheme.typography.bodyLarge,
                color = ext.muted,
              )
            }
          }
        }

        is AiAssistantState.Streaming,
        is AiAssistantState.Success -> {
          val text =
            when (aiState) {
              is AiAssistantState.Streaming -> aiState.text
              is AiAssistantState.Success -> aiState.text
              else -> ""
            }
          val isFinished = aiState is AiAssistantState.Success
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 80.dp, max = 320.dp),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.line),
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Column(
                modifier = Modifier
                  .weight(1f, fill = false)
                  .verticalScroll(rememberScrollState()),
              ) {
                Text(
                  text = text,
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              if (isFinished) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.End,
                ) {
                  TextButton(
                    onClick = {
                      clipboardManager.setText(AnnotatedString(text))
                      onCopied()
                    },
                    modifier = Modifier.testTag("ai_copy_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.ContentCopy,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.ai_copy_response))
                  }
                }
              }
            }
          }
        }

        is AiAssistantState.Error -> {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.warn),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = ext.warn,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = aiState.message,
                style = MaterialTheme.typography.bodyMedium,
                color = ext.warn,
              )
            }
          }
        }
      }
    }
  }
}
