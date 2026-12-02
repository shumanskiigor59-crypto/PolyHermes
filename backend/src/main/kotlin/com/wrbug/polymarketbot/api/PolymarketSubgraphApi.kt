package com.wrbug.polymarketbot.api

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Polymarket Data API v2 列表响应包装
 */
data class DataApiV2ListResponse<T>(
    val data: List<T> = emptyList(),
    val pagination: DataApiV2Pagination? = null
)

/**
 * Polymarket Data API v2 单对象响应包装
 */
data class DataApiV2SingleResponse<T>(
    val data: T? = null
)

/**
 * Polymarket Data API v2 分页信息
 */
data class DataApiV2Pagination(
    val limit: Int? = null,
    val offset: Int? = null,
    @SerializedName(value = "has_more", alternate = ["hasMore"])
    val hasMore: Boolean? = null,
    @SerializedName(value = "next_cursor", alternate = ["nextCursor"])
    val nextCursor: String? = null
)

/**
 * Polymarket Data API 接口定义
 * 用于查询仓位信息
 * Base URL: https://data-api.polymarket.com
 */
interface PolymarketDataApi {
    
    /**
     * 获取用户当前仓位
     * 文档: https://docs.polymarket.com/api-reference/core/get-current-positions-for-a-user
     */
    @GET("/v2/positions")
    suspend fun getPositions(
        @Query("user") user: String,
        @Query("market") market: String? = null,
        @Query("eventId") eventId: String? = null,
        @Query("sizeThreshold") sizeThreshold: Double? = null,
        @Query("redeemable") redeemable: Boolean? = null,
        @Query("mergeable") mergeable: Boolean? = null,
        @Query("limit") limit: Int? = null,
        @Query("cursor") cursor: String? = null,
        @Query("sortBy") sortBy: String? = null,
        @Query("sortDirection") sortDirection: String? = null,
        @Query("title") title: String? = null
    ): Response<DataApiV2ListResponse<PositionResponse>>
    
    /**
     * 获取用户仓位总价值
     * 文档: https://docs.polymarket.com/api-reference/core/get-total-value-of-a-users-positions
     */
    @GET("/v2/value")
    suspend fun getTotalValue(
        @Query("user") user: String,
        @Query("market") market: List<String>? = null
    ): Response<DataApiV2SingleResponse<ValueResponse>>
    
    /**
     * 获取用户活动（包括交易）
     * 文档: https://docs.polymarket.com/api-reference/core/get-user-activity
     */
    @GET("/v2/activity")
    suspend fun getUserActivity(
        @Query("user") user: String,
        @Query("limit") limit: Int? = null,
        @Query("offset") offset: Int? = null,
        @Query("market") market: List<String>? = null,
        @Query("eventId") eventId: List<Int>? = null,
        @Query("type") type: List<String>? = null,
        @Query("start") start: Long? = null,
        @Query("end") end: Long? = null,
        @Query("sortBy") sortBy: String? = null,
        @Query("sortDirection") sortDirection: String? = null,
        @Query("side") side: String? = null
    ): Response<DataApiV2ListResponse<UserActivityResponse>>
}

/**
 * 仓位响应（根据 Polymarket Data API 文档）
 */
data class PositionResponse(
    @SerializedName(value = "proxy_wallet", alternate = ["proxyWallet"])
    val proxyWallet: String = "",
    @SerializedName(value = "token_id", alternate = ["asset"])
    val asset: String? = null,
    @SerializedName(value = "condition_id", alternate = ["conditionId"])
    val conditionId: String? = null,
    @SerializedName(value = "current_size", alternate = ["size"])
    val size: Double? = null,
    @SerializedName(value = "avg_price", alternate = ["avgPrice"])
    val avgPrice: Double? = null,
    @SerializedName(value = "entry_cost_usdc", alternate = ["initialValue", "total_cost_usdc"])
    val initialValue: Double? = null,
    @SerializedName(value = "current_value", alternate = ["currentValue"])
    val currentValue: Double? = null,
    @SerializedName(value = "unrealized_pnl", alternate = ["cashPnl", "total_pnl"])
    val cashPnl: Double? = null,
    @SerializedName(value = "percent_pnl", alternate = ["percentPnl"])
    val percentPnl: Double? = null,
    @SerializedName(value = "total_size", alternate = ["totalBought"])
    val totalBought: Double? = null,
    @SerializedName(value = "realized_pnl", alternate = ["realizedPnl"])
    val realizedPnl: Double? = null,
    @SerializedName(value = "percent_realized_pnl", alternate = ["percentRealizedPnl"])
    val percentRealizedPnl: Double? = null,
    @SerializedName(value = "current_price", alternate = ["curPrice"])
    val curPrice: Double? = null,
    val redeemable: Boolean? = null,
    val mergeable: Boolean? = null,
    val title: String? = null,
    val slug: String? = null,
    val icon: String? = null,
    @SerializedName(value = "event_slug", alternate = ["eventSlug"])
    val eventSlug: String? = null,
    val outcome: String? = null,
    @SerializedName(value = "outcome_index", alternate = ["outcomeIndex"])
    val outcomeIndex: Int? = null,
    @SerializedName(value = "opposite_outcome", alternate = ["oppositeOutcome"])
    val oppositeOutcome: String? = null,
    @SerializedName(value = "opposite_token_id", alternate = ["oppositeAsset"])
    val oppositeAsset: String? = null,
    @SerializedName(value = "end_date", alternate = ["endDate"])
    val endDate: String? = null,
    @SerializedName(value = "negative_risk", alternate = ["negativeRisk"])
    val negativeRisk: Boolean? = null
)

/**
 * 仓位价值响应（根据 Polymarket Data API 文档）
 */
data class ValueResponse(
    @SerializedName(value = "proxy_wallet", alternate = ["user"])
    val user: String = "",
    val value: Double = 0.0
)

/**
 * 用户活动响应（根据 Polymarket Data API 文档）
 * 文档: https://docs.polymarket.com/api-reference/core/get-user-activity
 */
data class UserActivityResponse(
    @SerializedName(value = "proxy_wallet", alternate = ["proxyWallet"])
    val proxyWallet: String = "",
    val timestamp: Long = 0L,
    @SerializedName(value = "condition_id", alternate = ["conditionId"])
    val conditionId: String = "",
    val type: String = "",  // TRADE, SPLIT, MERGE, REDEEM, REWARD, CONVERSION
    val size: Double? = null,
    @SerializedName(value = "usdc_size", alternate = ["usdcSize"])
    val usdcSize: Double? = null,
    @SerializedName(value = "transaction_hash", alternate = ["transactionHash"])
    val transactionHash: String? = null,
    val price: Double? = null,
    @SerializedName(value = "token_id", alternate = ["asset"])
    val asset: String? = null,
    val side: String? = null,  // BUY, SELL
    @SerializedName(value = "outcome_index", alternate = ["outcomeIndex"])
    val outcomeIndex: Int? = null,
    val title: String? = null,
    val slug: String? = null,
    val icon: String? = null,
    @SerializedName(value = "event_slug", alternate = ["eventSlug"])
    val eventSlug: String? = null,
    val outcome: String? = null,
    val name: String? = null,
    val pseudonym: String? = null,
    val bio: String? = null,
    @SerializedName(value = "profile_image", alternate = ["profileImage"])
    val profileImage: String? = null,
    @SerializedName(value = "profile_image_optimized", alternate = ["profileImageOptimized"])
    val profileImageOptimized: String? = null
)


