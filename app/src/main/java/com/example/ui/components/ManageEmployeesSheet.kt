package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Employee
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PointageTheme
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageEmployeesSheet(
  employees: List<Employee>,
  onAddEmployee: (name: String, rawBaseSalary: String) -> Unit,
  onUpdateEmployee: (id: String, name: String, rawBaseSalary: String) -> Unit,
  onDeleteEmployee: (id: String) -> Unit,
  onDismiss: () -> Unit,
) {
  val ext = PointageTheme.extendedColors
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var newName by rememberSaveable { mutableStateOf("") }
  var newBaseSalary by rememberSaveable { mutableStateOf(Employee.DEFAULT_BASE_SALARY.toString()) }

  var editingEmployee by remember { mutableStateOf<Employee?>(null) }
  var editName by remember { mutableStateOf("") }
  var editBaseSalary by remember { mutableStateOf("") }

  var pendingDeleteEmployee by remember { mutableStateOf<Employee?>(null) }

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
          imageVector = Icons.Outlined.ManageAccounts,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
        Text(
          text = stringResource(R.string.manage_employees_title),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      Spacer(modifier = Modifier.height(4.dp))

      Text(
        text = stringResource(R.string.manage_employees_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = ext.muted,
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Add new employee card
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.line),
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          OutlinedTextField(
            value = newName,
            onValueChange = { newName = it },
            label = { Text(stringResource(R.string.new_employee_name_label)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
              capitalization = KeyboardCapitalization.Words,
              imeAction = ImeAction.Next,
            ),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = ext.line,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("new_employee_name_input"),
          )

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = newBaseSalary,
              onValueChange = { input -> newBaseSalary = input.filter { it.isDigit() } },
              label = { Text(stringResource(R.string.new_employee_salary_label)) },
              singleLine = true,
              textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
              keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
              ),
              keyboardActions = KeyboardActions(
                onDone = {
                  if (newName.isNotBlank()) {
                    onAddEmployee(newName, newBaseSalary)
                    newName = ""
                    newBaseSalary = Employee.DEFAULT_BASE_SALARY.toString()
                  }
                }
              ),
              shape = RoundedCornerShape(10.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = ext.line,
              ),
              modifier = Modifier
                .weight(1f)
                .testTag("new_employee_salary_input"),
            )

            Button(
              onClick = {
                onAddEmployee(newName, newBaseSalary)
                newName = ""
                newBaseSalary = Employee.DEFAULT_BASE_SALARY.toString()
              },
              enabled = newName.isNotBlank(),
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
              modifier = Modifier
                .heightIn(min = 52.dp)
                .testTag("add_employee_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.PersonAdd,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.btn_add_employee),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Employee list
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 320.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.line),
      ) {
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
          items(employees, key = { it.id }) { emp ->
            val isEditing = editingEmployee?.id == emp.id
            Column(modifier = Modifier.fillMaxWidth()) {
              if (isEditing) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text(stringResource(R.string.new_employee_name_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                      capitalization = KeyboardCapitalization.Words,
                      imeAction = ImeAction.Next,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                  )
                  OutlinedTextField(
                    value = editBaseSalary,
                    onValueChange = { input -> editBaseSalary = input.filter { it.isDigit() } },
                    label = { Text(stringResource(R.string.new_employee_salary_label)) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                  )
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    OutlinedButton(
                      onClick = { editingEmployee = null },
                      shape = RoundedCornerShape(10.dp),
                      modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                      Text(stringResource(R.string.btn_cancel))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                      onClick = {
                        onUpdateEmployee(emp.id, editName, editBaseSalary)
                        editingEmployee = null
                      },
                      enabled = editName.isNotBlank(),
                      shape = RoundedCornerShape(10.dp),
                      modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                      Text(stringResource(R.string.btn_save))
                    }
                  }
                }
              } else {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = emp.name,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.SemiBold,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = "Base : ${Formatters.formatDinar(emp.baseSalary)} / jour",
                      style = MaterialTheme.typography.bodyMedium,
                      color = ext.muted,
                    )
                  }

                  IconButton(
                    onClick = {
                      editingEmployee = emp
                      editName = emp.name
                      editBaseSalary = emp.baseSalary.toString()
                    },
                    modifier = Modifier
                      .size(48.dp)
                      .testTag("edit_employee_${emp.id}"),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Edit,
                      contentDescription = stringResource(R.string.edit_employee_desc),
                      tint = MaterialTheme.colorScheme.primary,
                    )
                  }

                  IconButton(
                    onClick = { pendingDeleteEmployee = emp },
                    enabled = employees.size > 1,
                    modifier = Modifier
                      .size(48.dp)
                      .testTag("delete_employee_${emp.id}"),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.DeleteOutline,
                      contentDescription = stringResource(R.string.delete_employee_desc),
                      tint =
                        if (employees.size > 1) ext.warn
                        else ext.muted.copy(alpha = 0.4f),
                    )
                  }
                }
              }
              HorizontalDivider(color = ext.line, thickness = 1.dp)
            }
          }
        }
      }
    }
  }

  pendingDeleteEmployee?.let { target ->
    AlertDialog(
      onDismissRequest = { pendingDeleteEmployee = null },
      title = {
        Text(text = stringResource(R.string.delete_employee_confirm_title, target.name))
      },
      text = {
        Text(text = stringResource(R.string.delete_employee_confirm_body))
      },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteEmployee(target.id)
            pendingDeleteEmployee = null
          },
          colors = ButtonDefaults.textButtonColors(contentColor = ext.warn),
        ) {
          Text(stringResource(R.string.btn_delete))
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingDeleteEmployee = null }) {
          Text(stringResource(R.string.btn_cancel))
        }
      },
    )
  }
}
