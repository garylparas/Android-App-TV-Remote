package com.example.tvremote.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Input
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvremote.domain.model.RemoteButton

@Composable
fun RemoteControlButton(
    button: RemoteButton,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    isCircular: Boolean = false,
    backgroundColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    val haptic = LocalHapticFeedback.current

    Button(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        },
        modifier = modifier.size(size),
        shape = if (isCircular) CircleShape else RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(4.dp)
    ) {
        val icon = getIconForButton(button)
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = button.displayName,
                modifier = Modifier.size(size * 0.4f)
            )
        } else {
            Text(
                text = button.displayName,
                fontSize = when {
                    button.displayName.length <= 2 -> 18.sp
                    button.displayName.length <= 4 -> 14.sp
                    else -> 11.sp
                },
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PowerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    RemoteControlButton(
        button = RemoteButton.POWER,
        onClick = onClick,
        modifier = modifier,
        size = 72.dp,
        isCircular = true,
        backgroundColor = MaterialTheme.colorScheme.error,
        contentColor = MaterialTheme.colorScheme.onError
    )
}

@Composable
fun NavigationButton(
    button: RemoteButton,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp
) {
    RemoteControlButton(
        button = button,
        onClick = onClick,
        modifier = modifier,
        size = size,
        isCircular = true,
        backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    )
}

@Composable
fun OkButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    RemoteControlButton(
        button = RemoteButton.OK,
        onClick = onClick,
        modifier = modifier,
        size = 72.dp,
        isCircular = true,
        backgroundColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    )
}

@Composable
fun NumberButton(
    number: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val button = when (number) {
        0 -> RemoteButton.NUM_0
        1 -> RemoteButton.NUM_1
        2 -> RemoteButton.NUM_2
        3 -> RemoteButton.NUM_3
        4 -> RemoteButton.NUM_4
        5 -> RemoteButton.NUM_5
        6 -> RemoteButton.NUM_6
        7 -> RemoteButton.NUM_7
        8 -> RemoteButton.NUM_8
        9 -> RemoteButton.NUM_9
        else -> RemoteButton.NUM_0
    }

    RemoteControlButton(
        button = button,
        onClick = onClick,
        modifier = modifier,
        size = 56.dp,
        isCircular = true,
        backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

private fun getIconForButton(button: RemoteButton): ImageVector? {
    return when (button) {
        RemoteButton.POWER -> Icons.Default.PowerSettingsNew
        RemoteButton.VOLUME_UP -> Icons.AutoMirrored.Filled.VolumeUp
        RemoteButton.VOLUME_DOWN -> Icons.Default.VolumeDown
        RemoteButton.MUTE -> Icons.AutoMirrored.Filled.VolumeOff
        RemoteButton.CHANNEL_UP -> Icons.Default.KeyboardArrowUp
        RemoteButton.CHANNEL_DOWN -> Icons.Default.KeyboardArrowDown
        RemoteButton.UP -> Icons.Default.ArrowUpward
        RemoteButton.DOWN -> Icons.Default.ArrowDownward
        RemoteButton.LEFT -> Icons.AutoMirrored.Filled.ArrowBack
        RemoteButton.RIGHT -> Icons.AutoMirrored.Filled.ArrowForward
        RemoteButton.OK -> Icons.Default.CheckCircle
        RemoteButton.MENU -> Icons.Default.Menu
        RemoteButton.HOME -> Icons.Default.Home
        RemoteButton.BACK -> Icons.AutoMirrored.Filled.ArrowBack
        RemoteButton.EXIT -> Icons.Default.Close
        RemoteButton.SOURCE -> Icons.Default.Input
        RemoteButton.INFO -> Icons.Default.Info
        else -> null
    }
}
