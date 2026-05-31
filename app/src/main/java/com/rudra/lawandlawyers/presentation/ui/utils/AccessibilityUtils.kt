package com.rudra.lawandlawyers.presentation.ui.utils

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun AccessibleIcon(
    imageVector: ImageVector,
    description: String,
    modifier: Modifier = Modifier,
    tint: androidx.compose.ui.graphics.Color = androidx.compose.material3.LocalContentColor.current
) {
    Icon(
        imageVector = imageVector,
        contentDescription = description,
        modifier = modifier.semantics { contentDescription = description },
        tint = tint
    )
}

@Composable
fun AccessibleIconButton(
    onClick: () -> Unit,
    imageVector: ImageVector,
    description: String,
    modifier: Modifier = Modifier,
    tint: androidx.compose.ui.graphics.Color = androidx.compose.material3.LocalContentColor.current,
    iconSize: Dp = 24.dp
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            imageVector = imageVector,
            contentDescription = description,
            modifier = Modifier.size(iconSize).semantics { contentDescription = description },
            tint = tint
        )
    }
}
