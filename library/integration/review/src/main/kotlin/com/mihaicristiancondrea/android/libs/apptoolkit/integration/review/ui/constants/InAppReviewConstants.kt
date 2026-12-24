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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.ui.constants

/** Breadcrumb names and attributes of an in-app review. */
internal object InAppReviewConstants {
    const val VIEW_MODEL_KEY: String =
        "com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.InAppReviewSession"
    const val OPERATION_NAME: String = "requestReview"
    const val OPERATION_KEY: String = "operation"
    const val HOST_KEY: String = "host"
    const val OUTCOME_KEY: String = "outcome"
    const val ERROR_KEY: String = "error"
}
