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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants

/** The breadcrumb messages and keys Crashlytics filters read. */
internal object BreadcrumbConstants {
    /** What happened. */
    object Messages {
        const val VM_INIT: String = "vm_init"
        const val VM_EVENT: String = "vm_event"
        const val VM_OP_START: String = "vm_op_start"
        const val VM_OP_ERROR: String = "vm_op_error"
    }

    /** The attributes a breadcrumb carries. */
    object Keys {
        const val SCREEN: String = "screen"
        const val VIEW_MODEL: String = "viewModel"
        const val EVENT: String = "event"
        const val ACTION: String = "action"
        const val STEP: String = "step"
        const val ERROR: String = "error"
    }
}
