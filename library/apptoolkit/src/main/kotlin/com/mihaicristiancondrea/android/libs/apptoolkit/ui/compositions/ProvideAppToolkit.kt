/*
 * Copyright (©) 2026 Mihai-Cristian Condrea
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.mihaicristiancondrea.android.libs.apptoolkit.ui.compositions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.rememberTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.usecases.RequestInAppReviewUseCase
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.ui.compositions.LocalRequestInAppReview
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.ui.compositions.rememberRequestInAppReview
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.repositories.InAppUpdateRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.compositions.LocalInAppUpdateRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.compositions.rememberInAppUpdateRepository

/**
 * Provides App Toolkit's root composition locals ([LocalTelemetry], [LocalInAppUpdateRepository],
 * and [LocalRequestInAppReview]) to [content].
 *
 * Call this once at the activity composition root around `AppTheme`, `InAppUpdateEffect`,
 * `InAppReviewEffect`, and `ShellHost`. By default each binding keeps any value already provided by
 * an outer composition, or resolves it from Koin when available. Previews and partial Koin graphs
 * without review or update bindings remain safe: telemetry falls back to `NoOpTelemetryRepository`
 * and optional integrations resolve to null.
 *
 * @param telemetryRepository The telemetry repository for [LocalTelemetry].
 * @param inAppUpdateRepository The update repository for [LocalInAppUpdateRepository], or null.
 * @param requestInAppReview The review use case for [LocalRequestInAppReview], or null.
 * @param content The application composition wrapped by these bindings.
 */
@Composable
fun ProvideAppToolkit(
    telemetryRepository: TelemetryRepository = rememberTelemetry(),
    inAppUpdateRepository: InAppUpdateRepository? = rememberInAppUpdateRepository(),
    requestInAppReview: RequestInAppReviewUseCase? = rememberRequestInAppReview(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalTelemetry provides telemetryRepository,
        LocalInAppUpdateRepository provides inAppUpdateRepository,
        LocalRequestInAppReview provides requestInAppReview,
        content = content,
    )
}
