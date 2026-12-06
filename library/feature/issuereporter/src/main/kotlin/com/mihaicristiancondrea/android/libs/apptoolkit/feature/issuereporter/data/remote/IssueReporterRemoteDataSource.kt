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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.remote

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.NetworkException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.network.data.remote.mappers.toNetworkException
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.exceptions.IssueReportRejectedException
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.models.GithubTarget
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.remote.mappers.toRejectedException
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.remote.models.CreateIssueRequestDto
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Files issues through the GitHub REST API. The token is sent only as the `Authorization` header
 * and never appears in a thrown exception.
 */
class IssueReporterRemoteDataSource(
    private val client: HttpClient,
) {

    /**
     * Files [payload] in [target] and returns the created issue's web URL, which is empty when
     * GitHub leaves it out.
     *
     * @throws IssueReportRejectedException when GitHub refuses the token, the repository or the
     * issue's fields.
     * @throws NetworkException when GitHub answers with any other failure.
     */
    suspend fun createIssue(
        payload: CreateIssueRequestDto,
        target: GithubTarget,
        token: String?,
    ): String {
        val url = "https://api.github.com/repos/${target.username}/${target.repository}/issues"
        val response = client.post(urlString = url) {
            contentType(type = ContentType.Application.Json)
            header(key = HttpHeaders.Accept, value = "application/vnd.github+json")
            token?.takeIf { it.isNotBlank() }?.let { validToken ->
                header(key = HttpHeaders.Authorization, value = "Bearer $validToken")
            }
            setBody(body = Json.encodeToString(serializer = CreateIssueRequestDto.serializer(), value = payload))
        }

        if (response.status != HttpStatusCode.Created) {
            throw response.status.toRejectedException()
                ?: response.status.toNetworkException()
                ?: NetworkException(reason = NetworkException.Reason.UNEXPECTED_RESPONSE)
        }

        val json = Json.parseToJsonElement(string = response.bodyAsText()).jsonObject
        return json["html_url"]?.jsonPrimitive?.content.orEmpty()
    }
}
