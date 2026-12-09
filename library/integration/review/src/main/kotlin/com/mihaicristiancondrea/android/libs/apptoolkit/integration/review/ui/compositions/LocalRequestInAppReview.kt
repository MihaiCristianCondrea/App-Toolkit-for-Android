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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.ui.compositions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.usecases.RequestInAppReviewUseCase
import org.koin.core.context.GlobalContext

/**
 * The [RequestInAppReviewUseCase] consumed by automatic in-app review UI effects.
 *
 * `ProvideAppToolkit` sets it at the library composition root, or callers using this module
 * standalone can supply it with [ProvideRequestInAppReview]. When nothing provides it, such as in a
 * preview or an app without the review integration installed, it is null and effects remain
 * inactive.
 *
 * Static because it is bound once at the composition root and does not change across recompositions.
 */
val LocalRequestInAppReview: ProvidableCompositionLocal<RequestInAppReviewUseCase?> =
    staticCompositionLocalOf { null }

/**
 * Provides [requestInAppReview] as [LocalRequestInAppReview] to [content].
 *
 * By default it preserves an outer [LocalRequestInAppReview] binding, or resolves the app's Koin
 * binding when available. Without either, such as in previews or tests without Koin, it provides
 * null instead of failing.
 *
 * @param requestInAppReview The use case to provide, or null when in-app reviews are unavailable.
 * @param content The composable hierarchy that reads [LocalRequestInAppReview].
 */
@Composable
fun ProvideRequestInAppReview(
    requestInAppReview: RequestInAppReviewUseCase? = rememberRequestInAppReview(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalRequestInAppReview provides requestInAppReview,
        content = content,
    )
}

/**
 * Resolves the [RequestInAppReviewUseCase] to provide at a composition root: the outer
 * [LocalRequestInAppReview] if already set, else Koin's [RequestInAppReviewUseCase] binding, else
 * null.
 */
@Composable
fun rememberRequestInAppReview(): RequestInAppReviewUseCase? {
    val provided: RequestInAppReviewUseCase? = LocalRequestInAppReview.current
    return remember(provided) {
        provided ?: GlobalContext.getOrNull()?.getOrNull<RequestInAppReviewUseCase>()
    }
}
