package com.familyhealth.ui.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * FAB for photo capture. Full CameraX integration added in Step 5.
 * For P0 this is a visual placeholder — tap invokes [onPhotoUri] with null.
 */
@Composable
fun PhotoCaptureFAB(
    onPhotoUri: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    ExtendedFloatingActionButton(
        onClick = { onPhotoUri(null) },
        icon = { Icon(Icons.Default.PhotoCamera, contentDescription = "Attach photo") },
        text = { Text("Add Photo") },
        modifier = modifier,
    )
}
