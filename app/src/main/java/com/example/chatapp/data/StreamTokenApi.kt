package com.example.chatapp.data
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface StreamTokenApi {
    @GET("token")
    suspend fun getToken(
        @Query("userid") userId:String
    ):TokenResponse
    companion object{
        operator fun invoke(): StreamTokenApi{
            return Retrofit.Builder()
                .addConverterFactory(GsonConverterFactory.create())
                .baseUrl("http://172.16.56.160:3000/")
                .build()
                .create(StreamTokenApi::class.java)
        }
    }
}