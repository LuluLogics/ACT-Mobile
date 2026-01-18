package com.example.currency_exchange.model

import com.google.gson.annotations.SerializedName

data class PolygonResponse(
    val request_id: String?,
    val results: StockDetail?,
    val status: String?
)

data class StockDetail(
    val active: Boolean? = false,
    val address: Address? = null,
    val branding: Branding? = null,
    val cik: String? = "",
    @SerializedName("composite_figi") val compositeFigi: String? = "",
    @SerializedName("currency_name") val currency: String? = "",
    val description: String? = "",
    @SerializedName("market_cap") val marketCap: Double? = 0.0,
    val name: String? = "",
    @SerializedName("primary_exchange") val primaryExchange: String? = "",
    val ticker: String? = "",
    val iconUrl: String? = null,
    val logoUrl: String? = null,
    val type: String? = "",
    var currentPrice: Double? = null,
    @SerializedName("o") val openPrice: Double? = 0.0,
    @SerializedName("h") val highPrice: Double? = 0.0,
    @SerializedName("l") val lowPrice: Double? = 0.0,
    @SerializedName("v") val volume: Long? = 0,
)

data class Address(
    val address1: String?,
    val city: String?,
    val postal_code: String?,
    val state: String?

)

data class Branding(
    @SerializedName("icon_url") val iconUrl: String?,
    @SerializedName("logo_url") val logoUrl: String?
)