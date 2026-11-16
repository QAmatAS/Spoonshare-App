package com.example.mapboxtestapp.data.repository

import com.example.mapboxtestapp.data.mapper.toFoodItem
import com.example.mapboxtestapp.data.remote.ApiClient
import com.example.mapboxtestapp.data.remote.FoodApi
import retrofit2.HttpException
import java.io.IOException

/**
 * [FoodRepository] backed by the real REST API at BuildConfig.API_BASE_URL.
 *
 * - `getFoodListings` -> GET /api/foods
 */
class FoodRepositoryImpl(
    private val api: FoodApi = ApiClient.foodApi,
) : FoodRepository {

    override suspend fun getFoodListings(): FoodListResult =
        try {
            val response = api.getFoodListings()
            FoodListResult.Success(
                response.data.orEmpty().mapNotNull { it.toFoodItem() }
            )
        } catch (e: HttpException) {
            FoodListResult.Error(e.toReadableMessage())
        } catch (e: IOException) {
            FoodListResult.Error(
                "Tidak dapat terhubung ke server. Periksa koneksi Wi-Fi dan pastikan backend berjalan."
            )
        } catch (e: Exception) {
            FoodListResult.Error(e.message ?: "Terjadi kesalahan tak terduga")
        }

    private fun HttpException.toReadableMessage(): String = when (code()) {
        404 -> "Data makanan tidak ditemukan"
        in 500..599 -> "Server sedang bermasalah. Coba lagi nanti."
        else -> "Gagal memuat data makanan (kode ${code()})"
    }
}
