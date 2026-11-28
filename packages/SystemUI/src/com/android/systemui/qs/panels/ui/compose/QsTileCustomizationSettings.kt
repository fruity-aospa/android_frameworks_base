/*
 * Copyright (C) 2026 Yet Another AOSP Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.systemui.qs.panels.ui.compose

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android.systemui.qs.panels.ui.compose.infinitegrid.LocalCircularQsTileSize
import com.android.systemui.qs.panels.ui.compose.infinitegrid.LocalFillQsWithAccent
import com.android.systemui.qs.panels.ui.compose.infinitegrid.LocalUseCircularQsTileShapes
import com.android.systemui.res.R
import com.android.systemui.shared.settings.data.repository.SystemSettingsRepository

internal val LocalQsTileHorizontalSpacing = compositionLocalOf { 0 }
internal val LocalQsTileVerticalSpacing = compositionLocalOf { 0 }

@Composable
@ReadOnlyComposable
internal fun qsTileHorizontalSpacing(): Dp {
    val customDp = LocalQsTileHorizontalSpacing.current
    return if (customDp > 0) customDp.dp else dimensionResource(R.dimen.qs_tile_margin_horizontal)
}

@Composable
@ReadOnlyComposable
internal fun qsTileVerticalSpacing(): Dp {
    val customDp = LocalQsTileVerticalSpacing.current
    return if (customDp > 0) customDp.dp else dimensionResource(R.dimen.qs_tile_margin_vertical)
}

/** Shares the current user's QS tile customizations across expanded, compact and edit grids. */
@Composable
internal fun QsCustomizationSettings(
    settings: SystemSettingsRepository,
    content: @Composable () -> Unit,
) {
    val circularEnabled by
        remember(settings) { settings.boolSetting(Settings.System.QS_TILES_CIRCULAR, false) }
            .collectAsStateWithLifecycle(false)
    val circularSize by
        remember(settings) { settings.intSetting(Settings.System.QS_TILES_CIRCULAR_SIZE, 72) }
            .collectAsStateWithLifecycle(72)
    val accentFill by
        remember(settings) { settings.boolSetting(Settings.System.QS_TILE_ACCENT_FILL, false) }
            .collectAsStateWithLifecycle(false)
    val horizontalSpacing by
        remember(settings) { settings.intSetting(Settings.System.QS_TILE_SPACING_H, 0) }
            .collectAsStateWithLifecycle(0)
    val verticalSpacing by
        remember(settings) { settings.intSetting(Settings.System.QS_TILE_SPACING_V, 0) }
            .collectAsStateWithLifecycle(0)

    CompositionLocalProvider(
        LocalUseCircularQsTileShapes provides circularEnabled,
        LocalCircularQsTileSize provides circularSize.coerceIn(72, 80),
        LocalFillQsWithAccent provides accentFill,
        LocalQsTileHorizontalSpacing provides horizontalSpacing.coerceIn(0, 24),
        LocalQsTileVerticalSpacing provides verticalSpacing.coerceIn(0, 24),
        content = content,
    )
}
