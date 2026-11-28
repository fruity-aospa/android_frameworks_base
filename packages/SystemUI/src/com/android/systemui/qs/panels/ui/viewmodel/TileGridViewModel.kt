/*
 * Copyright (C) 2024 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.systemui.qs.panels.ui.viewmodel

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import com.android.systemui.lifecycle.HydratedActivatable
import com.android.systemui.qs.panels.domain.interactor.GridLayoutTypeInteractor
import com.android.systemui.qs.panels.shared.model.GridLayoutType
import com.android.systemui.qs.panels.shared.model.InfiniteGridLayoutType
import com.android.systemui.qs.panels.ui.compose.GridLayout
import com.android.systemui.qs.pipeline.domain.interactor.CurrentTilesInteractor
import com.android.systemui.shade.domain.interactor.ShadeModeInteractor
import com.android.systemui.shade.shared.model.ShadeMode
import com.android.systemui.shared.settings.data.repository.SystemSettingsRepository
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import javax.inject.Named
import kotlinx.coroutines.flow.map

class TileGridViewModel
@AssistedInject
constructor(
    gridLayoutTypeInteractor: GridLayoutTypeInteractor,
    gridLayoutMap: Map<GridLayoutType, @JvmSuppressWildcards GridLayout>,
    tilesInteractor: CurrentTilesInteractor,
    shadeModeInteractor: ShadeModeInteractor,
    @Named("Default") defaultGridLayout: GridLayout,
    val systemSettings: SystemSettingsRepository,
) : HydratedActivatable() {

    private val initialGridLayout =
        if (shadeModeInteractor.shadeMode.value is ShadeMode.Dual) {
            gridLayoutMap[InfiniteGridLayoutType] ?: defaultGridLayout
        } else {
            defaultGridLayout
        }

    val gridLayout by
        gridLayoutTypeInteractor.layout
            .map { gridLayoutMap[it] ?: defaultGridLayout }
            .hydratedStateOf(initialValue = initialGridLayout)

    private val tileModels by tilesInteractor.currentTiles.hydratedStateOf()

    val tileViewModels: List<TileViewModel> by derivedStateOf {
        tileModels.map { TileViewModel(it.tile, it.spec, it.expandable) }
    }

    @AssistedFactory
    interface Factory {
        fun create(): TileGridViewModel
    }
}
