package com.wrbug.polymarketbot.service.common

import com.wrbug.polymarketbot.service.system.TelegramNotificationService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Data API 熔断器（Kill-Switch）
 * 连续失败达到阈值时自动暂停新的跟单买入，并通过 Telegram 发送告警；
 * 连续恢复成功后自动解除熔断。
 */
@Service
class DataApiCircuitBreakerService(
    private val telegramNotificationService: TelegramNotificationService
) {

    private val logger = LoggerFactory.getLogger(DataApiCircuitBreakerService::class.java)
    private val alertScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val lock = Any()

    private var consecutiveFailures = 0
    private var consecutiveSuccesses = 0
    private val tripped = AtomicBoolean(false)

    companion object {
        const val FAILURE_THRESHOLD = 5
        const val RECOVERY_THRESHOLD = 2
    }

    fun isTripped(): Boolean = tripped.get()

    fun recordFailure(reason: String? = null) {
        var shouldNotifyTrip = false
        synchronized(lock) {
            consecutiveSuccesses = 0
            consecutiveFailures += 1
            if (!tripped.get() && consecutiveFailures >= FAILURE_THRESHOLD) {
                tripped.set(true)
                shouldNotifyTrip = true
            }
        }

        if (shouldNotifyTrip) {
            val msg = "⚠️ KILL-SWITCH: Data API недоступен ($FAILURE_THRESHOLD ошибок подряд). Новые покупки временно заблокированы до восстановления."
            logger.error("$msg (reason=${reason ?: "unknown"})")
            sendTelegramAlert("$msg\nПричина: ${reason ?: "unknown"}")
        }
    }

    fun recordSuccess() {
        var shouldNotifyRecover = false
        synchronized(lock) {
            consecutiveFailures = 0
            if (tripped.get()) {
                consecutiveSuccesses += 1
                if (consecutiveSuccesses >= RECOVERY_THRESHOLD) {
                    tripped.set(false)
                    consecutiveSuccesses = 0
                    shouldNotifyRecover = true
                }
            }
        }

        if (shouldNotifyRecover) {
            val msg = "✅ KILL-SWITCH СНЯТ: Data API восстановился ($RECOVERY_THRESHOLD успешных ответа подряд). Новые покупки разблокированы."
            logger.info(msg)
            sendTelegramAlert(msg)
        }
    }

    private fun sendTelegramAlert(message: String) {
        alertScope.launch {
            try {
                telegramNotificationService.sendMessage(message)
            } catch (e: Exception) {
                logger.warn("发送 Kill-Switch Telegram 告警失败: ${e.message}")
            }
        }
    }
}

