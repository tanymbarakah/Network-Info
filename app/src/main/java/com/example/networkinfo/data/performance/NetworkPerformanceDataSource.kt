package com.example.networkinfo.data.performance

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.math.abs

data class PingResult(
    val currentMs: Long = 0L,
    val minMs: Long = 0L,
    val avgMs: Long = 0L,
    val maxMs: Long = 0L,
    val jitterMs: Long = 0L,
    val packetLossPercent: Float = 0f,
    val packetsSent: Int = 0,
    val packetsReceived: Int = 0,
    val packetsLost: Int = 0,
    val stability: String = "Evaluating..."
)

class NetworkPerformanceDataSource {

    suspend fun measurePing(host: String = "8.8.8.8", port: Int = 53, count: Int = 5): PingResult = withContext(Dispatchers.IO) {
        val latencies = mutableListOf<Long>()
        var sent = 0
        var received = 0

        for (i in 0 until count) {
            sent++
            val startTime = System.currentTimeMillis()
            var success = false
            try {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(host, port), 2000)
                    success = true
                }
            } catch (e: Exception) {
                success = false
            }
            val endTime = System.currentTimeMillis()

            if (success) {
                received++
                latencies.add(endTime - startTime)
            }
        }

        val lost = sent - received
        val packetLoss = if (sent > 0) (lost.toFloat() / sent.toFloat()) * 100f else 0f

        if (latencies.isEmpty()) {
            return@withContext PingResult(
                currentMs = 0L,
                minMs = 0L,
                avgMs = 0L,
                maxMs = 0L,
                jitterMs = 0L,
                packetLossPercent = 100f,
                packetsSent = sent,
                packetsReceived = received,
                packetsLost = lost,
                stability = "Poor / Unreachable"
            )
        }

        val min = latencies.minOrNull() ?: 0L
        val max = latencies.maxOrNull() ?: 0L
        val avg = latencies.average().toLong()
        val current = latencies.last()

        // Calculate jitter (average absolute difference between consecutive latencies)
        var jitter = 0L
        if (latencies.size > 1) {
            var totalDiff = 0L
            for (i in 1 until latencies.size) {
                totalDiff += abs(latencies[i] - latencies[i - 1])
            }
            jitter = totalDiff / (latencies.size - 1)
        }

        val stability = when {
            packetLoss == 0f && avg < 50 && jitter < 10 -> "Excellent"
            packetLoss <= 5f && avg < 100 && jitter < 25 -> "Good"
            packetLoss <= 15f && avg < 200 -> "Fair"
            else -> "Poor"
        }

        PingResult(
            currentMs = current,
            minMs = min,
            avgMs = avg,
            maxMs = max,
            jitterMs = jitter,
            packetLossPercent = packetLoss,
            packetsSent = sent,
            packetsReceived = received,
            packetsLost = lost,
            stability = stability
        )
    }
}
