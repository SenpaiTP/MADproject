package com.MAD.CookbookPlusPlus.network

import retrofit2.http.GET
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

data class FunFactResponse(
   val text: String
)

interface FunFactService {
   @GET("random.json")
   suspend fun getRandomFact(): FunFactResponse
}

class FunFactApi {
   private val retrofit = Retrofit.Builder()
      .baseUrl("https://uselessfacts.jsph.pl/")
      .addConverterFactory(GsonConverterFactory.create())
      .build()

   val service: FunFactService = retrofit.create(FunFactService::class.java)
}
