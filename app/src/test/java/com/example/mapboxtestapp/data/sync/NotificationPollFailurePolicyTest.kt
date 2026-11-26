package com.example.mapboxtestapp.data.sync

import androidx.work.ListenableWorker
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class NotificationPollFailurePolicyTest {

    @Test
    fun `client errors fail and do not retry`() {
        assertTrue(
            NotificationPollFailurePolicy.resultFor(httpError(400))
                is ListenableWorker.Result.Failure
        )
        assertTrue(
            NotificationPollFailurePolicy.resultFor(httpError(403))
                is ListenableWorker.Result.Failure
        )
    }

    @Test
    fun `401 stops without retry loop`() {
        assertTrue(
            NotificationPollFailurePolicy.resultFor(httpError(401))
                is ListenableWorker.Result.Success
        )
    }

    @Test
    fun `server and network errors retry`() {
        assertTrue(
            NotificationPollFailurePolicy.resultFor(httpError(500))
                is ListenableWorker.Result.Retry
        )
        assertTrue(
            NotificationPollFailurePolicy.resultFor(IOException("offline"))
                is ListenableWorker.Result.Retry
        )
    }

    private fun httpError(code: Int): HttpException = HttpException(
        Response.error<Any>(
            code,
            """{"error":{"message":"test"}}""".toResponseBody("application/json".toMediaType()),
        )
    )
}
