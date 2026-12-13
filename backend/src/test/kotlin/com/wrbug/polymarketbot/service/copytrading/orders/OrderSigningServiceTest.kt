package com.wrbug.polymarketbot.service.copytrading.orders

import com.wrbug.polymarketbot.util.Eip712Encoder
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class OrderSigningServiceTest {

    private val signingService = OrderSigningService()

    // Test-only dummy private key (Hardhat #0, never used on mainnet)
    private val dummyPrivateKey = "0xac0974bec39a17e36ba4a6b4d238ff944bacb478cbed5efcae784d7bf4f2ff80"
    private val expectedSigner = "0xf39fd6e51aad88f6f4ce6ab8827279cfffb92266"
    private val dummyMaker = "0xe57341bf3605d391f772d0fac903054a1082ae05"

    @Test
    fun `selects ExchangeV2 for v1 markets and ExchangeV3 for v2 markets`() {
        assertEquals(
            "0xE111180000d2663C0091e4f400237545B87B996B",
            signingService.getExchangeContract(negRisk = false, marketVersion = "v1")
        )
        assertEquals(
            "0xe2222d279d744050d28e00520010520000310F59",
            signingService.getExchangeContract(negRisk = true, marketVersion = "v1")
        )
        assertEquals(
            "0xe3333700cA9d93003F00f0F71f8515005F6c00Aa",
            signingService.getExchangeContract(negRisk = false, marketVersion = "v2")
        )
        assertEquals(
            "0xe3333700cA9d93003F00f0F71f8515005F6c00Aa",
            signingService.getExchangeContract(negRisk = true, marketVersion = "v2")
        )
        assertEquals("2", signingService.getDomainVersion("v1"))
        assertEquals("3", signingService.getDomainVersion("v2"))
    }

    @Test
    fun `signs v1 and v2 orders with distinct EIP-712 domain separators`() {
        val v1Domain = Eip712Encoder.encodeExchangeDomain(
            chainId = 137L,
            verifyingContract = signingService.getExchangeContract(false, "v1").lowercase(),
            version = signingService.getDomainVersion("v1")
        )
        val v2Domain = Eip712Encoder.encodeExchangeDomain(
            chainId = 137L,
            verifyingContract = signingService.getExchangeContract(false, "v2").lowercase(),
            version = signingService.getDomainVersion("v2")
        )
        assertNotEquals(v1Domain.toHexString(), v2Domain.toHexString())

        val v1Signed = signingService.createAndSignOrder(
            privateKey = dummyPrivateKey,
            makerAddress = dummyMaker,
            tokenId = "93507200467508695532184759035103076265159585836897058390953546488743883827030",
            side = "BUY",
            price = "0.54",
            size = "10.00",
            signatureType = 2,
            exchangeContract = signingService.getExchangeContract(false, "v1"),
            domainVersion = signingService.getDomainVersion("v1"),
            tickSize = "0.01"
        )
        val v2Signed = signingService.createAndSignOrder(
            privateKey = dummyPrivateKey,
            makerAddress = dummyMaker,
            tokenId = "468788997942699378544730904544920698613763423496611537960801985867720687616",
            side = "BUY",
            price = "0.536",
            size = "10.00",
            signatureType = 2,
            exchangeContract = signingService.getExchangeContract(false, "v2"),
            domainVersion = signingService.getDomainVersion("v2"),
            tickSize = "0.001"
        )

        assertEquals(expectedSigner, v1Signed.signer)
        assertEquals(expectedSigner, v2Signed.signer)
        assertTrue(v1Signed.signature.startsWith("0x") && v1Signed.signature.length == 132)
        assertTrue(v2Signed.signature.startsWith("0x") && v2Signed.signature.length == 132)
    }

    @Test
    fun `rounds prices according to market tick size`() {
        assertEquals(
            BigDecimal("0.54"),
            signingService.roundPriceToTickSize(BigDecimal("0.5355"), "0.01")
        )
        assertEquals(
            BigDecimal("0.536"),
            signingService.roundPriceToTickSize(BigDecimal("0.5355"), "0.001")
        )
        assertEquals(
            BigDecimal("0.69"),
            signingService.roundPriceToTickSize(BigDecimal("0.686784"), "0.01")
        )
    }

    private fun ByteArray.toHexString(): String = joinToString("") { "%02x".format(it) }
}

