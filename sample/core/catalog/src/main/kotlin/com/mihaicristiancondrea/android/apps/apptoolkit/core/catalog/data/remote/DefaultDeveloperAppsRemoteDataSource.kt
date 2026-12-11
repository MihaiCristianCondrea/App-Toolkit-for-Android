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

package com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.remote

import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppDetails
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppSummary
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.validators.requireSuccess
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.remote.mappers.toAppDetails
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.remote.mappers.toAppSummary
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.remote.models.AppDetailsResponseDto
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.remote.models.AppsListResponseDto
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.transformers.appDetailsUrl
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.transformers.appsUrl
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class DefaultDeveloperAppsRemoteDataSource(
    private val client: HttpClient,
    private val baseUrl: String,
) : DeveloperAppsRemoteDataSource {

    override suspend fun fetchDeveloperApps(): List<AppSummary> {
        val response = client.get(appsUrl(baseUrl)).requireSuccess()
        return response.body<AppsListResponseDto>().data.apps.map { it.toAppSummary() }
    }

    override suspend fun fetchAppDetails(packageName: String): AppDetails {
        val response = client.get(appDetailsUrl(packageName = packageName, baseUrl = baseUrl))
            .requireSuccess()
        return response.body<AppDetailsResponseDto>().data.app.toAppDetails()
    }
}
