package com.dede.android_eggs.settings_ui.basic

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp

@Composable
fun SwitchPref(
    state: MutableState<Boolean>,
    leadingIcon: ImageVector,
    title: String,
    desc: String? = null,
    onCheckedChange: (checked: Boolean) -> Unit = {},
) {
    var boolState by state
    SettingPref(
        leadingIcon = leadingIcon,
        title = title,
        desc = desc,
        trailingContent = {
            Switch(
                checked = boolState,
                modifier = Modifier
                    .padding(end = 12.dp)
                    .clearAndSetSemantics {},
                onCheckedChange = null,
            )
        },
        rowModifier = Modifier.toggleable(
            value = boolState,
            role = Role.Switch,
            onValueChange = {
                boolState = it
                onCheckedChange(it)
            },
        ),
    )
}

@Composable
fun SwitchIntPref(
    state: MutableIntState,
    leadingIcon: ImageVector,
    title: String,
    desc: String? = null,
    onCheckedChange: (value: Int) -> Unit = {},
) {
    var intState by state
    val checked = intState == SettingPrefUtil.ON
    SettingPref(
        leadingIcon = leadingIcon,
        title = title,
        desc = desc,
        trailingContent = {
            Switch(
                checked = checked,
                modifier = Modifier
                    .padding(end = 12.dp)
                    .clearAndSetSemantics {},
                onCheckedChange = null,
            )
        },
        rowModifier = Modifier.toggleable(
            value = checked,
            role = Role.Switch,
            onValueChange = {
                val newValue = if (it) SettingPrefUtil.ON else SettingPrefUtil.OFF
                intState = newValue
                onCheckedChange(newValue)
            },
        ),
    )
}