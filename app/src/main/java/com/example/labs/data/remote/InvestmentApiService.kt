package com.example.labs.data.remote

import com.example.labs.model.Investment
import retrofit2.http.*

data class InvestmentRequest(
    val id: String,
    val userId: String,
    val title: String,
    val investedAmount: Double,
    val principalAmount: Double,
    val currency: String,
    val isCompoundInterest: Boolean,
    val creationDate: String
)

interface InvestmentApiService {

    @GET("api/investments/user/{userId}")
    suspend fun getInvestmentsByUser(@Path("userId") userId: String): List<Investment>

    @POST("api/investments")
    suspend fun createInvestment(@Body investment: InvestmentRequest): Investment

    @POST("api/investments/{id}/top-up")
    suspend fun topUpInvestment(
        @Path("id") id: String,
        @Query("amount") amount: Double
    ): Investment

    @POST("api/investments/{id}/withdraw")
    suspend fun withdrawInvestment(
        @Path("id") id: String,
        @Query("amount") amount: Double
    ): Investment
}