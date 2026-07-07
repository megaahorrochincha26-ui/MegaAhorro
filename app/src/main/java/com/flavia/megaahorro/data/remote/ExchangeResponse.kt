package com.flavia.megaahorro.data.remote

import com.google.gson.annotations.SerializedName

data class ExchangeResponse(

    @SerializedName("conversion_rates")
    val rates: Rates

)

data class Rates(

    @SerializedName("PEN")
    val pen: Double

)