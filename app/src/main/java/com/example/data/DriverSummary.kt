package com.example.data

data class DriverSummary(
    val driverFullName: String,
    val vulgo: String,
    val total: Int,
    val ok: Int
) {
    val faltam: Int
        get() = maxOf(0, total - ok)

    val percentOk: Double
        get() = if (total > 0) (ok.toDouble() / total.toDouble() * 100) else 0.0

    val percentOkFormatted: String
        get() = if (percentOk % 1.0 == 0.0) {
            "${percentOk.toInt()}%"
        } else {
            String.format("%.1f%%", percentOk)
        }
}

data class OverallSummary(
    val totalDrivers: Int,
    val totalDeliveries: Int,
    val totalOk: Int,
    val totalFaltam: Int,
    val overallPercentOk: Double
) {
    val percentOkFormatted: String
        get() = if (overallPercentOk % 1.0 == 0.0) {
            "${overallPercentOk.toInt()}%"
        } else {
            String.format("%.1f%%", overallPercentOk)
        }
}
