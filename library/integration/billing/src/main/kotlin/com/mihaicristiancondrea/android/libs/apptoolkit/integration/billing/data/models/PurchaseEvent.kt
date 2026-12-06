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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.models

/**
 * A billing outcome and the products it concerns.
 *
 * @property productIds The products [result] concerns. Empty when the outcome belongs to no known
 * product, such as a callback that arrives without a launch in this process. Null when the
 * implementation does not identify products, as the default `BillingRepository.purchaseEvents` does.
 */
data class PurchaseEvent(val result: PurchaseResult, val productIds: List<String>?)
