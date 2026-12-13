package com.wrbug.polymarketbot.service.common

import com.wrbug.polymarketbot.api.MarketResponse
import com.wrbug.polymarketbot.api.PolymarketClobApi
import com.wrbug.polymarketbot.api.PolymarketGammaApi
import com.wrbug.polymarketbot.entity.Market
import com.wrbug.polymarketbot.repository.MarketRepository
import com.wrbug.polymarketbot.util.RetrofitFactory
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import retrofit2.Response

class NexReadinessTest {

    @Test
    fun `getActiveOrders rejects asset_id without market per NEX Dec 14 rules`() = runBlocking {
        val clobApi = Mockito.mock(PolymarketClobApi::class.java)
        val retrofitFactory = Mockito.mock(RetrofitFactory::class.java)
        val service = PolymarketClobService(clobApi, retrofitFactory)

        val result = service.getActiveOrders(asset_id = "12345", market = null)
        assertTrue(result.isFailure)
        Mockito.verifyNoInteractions(clobApi)
    }

    @Test
    fun `getMarketInfoByTokenId falls back to positionIds when clobTokenIds is absent`() = runBlocking {
        val marketRepo = Mockito.mock(MarketRepository::class.java)
        val retrofitFactory = Mockito.mock(RetrofitFactory::class.java)
        val gammaApi = Mockito.mock(PolymarketGammaApi::class.java)

        val posId0 = "468788997942699378544730904544920698613763423496611537960801985867720687616"
        val posId1 = "468788997942699378544730904544920698613763423496611537960801985867720687617"
        val cid = "0x0109533e586e875b2b360db539cb5f6b45000000000000000000000000000000"

        Mockito.`when`(retrofitFactory.createGammaApi()).thenReturn(gammaApi)
        Mockito.`when`(
            gammaApi.listMarkets(
                conditionIds = null,
                clobTokenIds = listOf(posId1),
                includeTag = null
            )
        ).thenReturn(
            Response.success(
                listOf(
                    MarketResponse(
                        id = "1",
                        question = "Orense SC vs Manta FC",
                        conditionId = cid,
                        slug = "ecu1-ore-man-2026-12-12-spread-home-2pt5",
                        outcomes = "[\"Orense SC\", \"Manta FC\"]",
                        clobTokenIds = null,
                        positionIds = listOf(posId0, posId1)
                    )
                )
            )
        )
        Mockito.`when`(marketRepo.findByMarketId(cid)).thenReturn(null)
        Mockito.`when`(marketRepo.save(Mockito.any(Market::class.java))).thenAnswer { it.arguments[0] as Market }

        val marketService = MarketService(marketRepo, retrofitFactory)
        val info = marketService.getMarketInfoByTokenId(posId1)

        assertNotNull(info)
        assertEquals(cid, info!!.conditionId)
        assertEquals(1, info.outcomeIndex)
        assertEquals("Manta FC", info.outcome)
    }
}

