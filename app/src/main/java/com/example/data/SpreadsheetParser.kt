package com.example.data

import java.util.Locale

object SpreadsheetParser {

    val DEFAULT_VULGO_MAP = mapOf(
        "F AGNALDO CORREIA DE ARAUJO JUNIOR" to "AGNALDO",
        "F ALAN GIBSON REIS DE MOURA" to "ALAN GIBSON",
        "F ALESSANDRO DE ASSIS DA SILVA" to "ALESSANDRO",
        "F ANDERSON JONATHAN PINTO FERREIRA" to "JONHATA",
        "F ANTONIO CARLOS OLIVEIRA SILVA" to "A FAVOR",
        "F ASIER CALACA AYASTUY" to "ASIER",
        "F FAGNER JOSE DOS SANTOS MATA" to "FAGNER",
        "F ITALO GONCALVES DE LIMA PAIVA" to "ITALO",
        "F JANAINA MARINHO DA SILVA GOMES" to "JANAINA",
        "F JARDA DE SOUZA SANTOS" to "JARDA",
        "F MARCOS ANTONIO DE SOUZA" to "MARCOS",
        "F MAXWELL SANTOS DO N DE OLIVEIRA" to "MAX",
        "F THAYNAR PRESLY OLIVEIRA DOS SANTOS" to "THAYNAR",
        "F THAYNARY PRESLY OLIVEIRA DOS SANTOS" to "THAYNAR",
        "F THONY CARLOS SILVA DOS SANTOS" to "THONY",
        "F WILSON ALVES DA SILVA" to "WILSON",
        "F YSAMI CLEYTON OLIVEIRA SILVA" to "YSAMI",
        "F EMERSON DE LIMA MARQUES" to "EMERSON",
        "F JOSIVAL DE SOUZA" to "JOSIVAL",
        "F JALVES ALLAN GAMA DA SILVA MESQUITA" to "JALVES",
        "F ERICKSON DA SILVA DOS SANTOS" to "ERICKSON",
        "F JOSE HENRIQUE BARBOSA DA SILVA" to "HENRIQUE (BIKE)",
        "F RAMIRES DANTAS DE BRITO" to "RAMIRES",
        "F YGHOR RAPHAEL" to "YGHOR",
        "F NATHANNYELLSON VASCONCELOS DE HOLANDA" to "NATHAN",
        "F EDNALDO SOUZA SILVA" to "EDNALDO"
    )

    fun cleanDriverName(name: String): String {
        var clean = name.trim()
        if (clean.uppercase(Locale.ROOT).startsWith("F ")) {
            clean = clean.substring(2).trim()
        } else if (clean.uppercase(Locale.ROOT).startsWith("F.")) {
            clean = clean.substring(2).trim()
        }
        return clean
    }

    fun resolveVulgo(rawName: String, customMappings: Map<String, String>): String {
        val trimmedRaw = rawName.trim()
        if (trimmedRaw.isEmpty()) return "NÃO INFORMADO"

        val upperRaw = trimmedRaw.uppercase(Locale.ROOT)
        val cleanRaw = cleanDriverName(trimmedRaw).uppercase(Locale.ROOT)

        // 1. Check custom mappings (exact, clean, or key matches)
        for ((key, value) in customMappings) {
            val upperKey = key.trim().uppercase(Locale.ROOT)
            val cleanKey = cleanDriverName(key).uppercase(Locale.ROOT)
            if (upperRaw == upperKey || cleanRaw == cleanKey) {
                return value.uppercase(Locale.ROOT)
            }
        }

        // 2. Check default map exact or clean
        for ((key, value) in DEFAULT_VULGO_MAP) {
            val upperKey = key.trim().uppercase(Locale.ROOT)
            val cleanKey = cleanDriverName(key).uppercase(Locale.ROOT)
            if (upperRaw == upperKey || cleanRaw == cleanKey) {
                return value
            }
        }

        // 3. Partial/Prefix matching against default map & custom map
        val combinedMap = DEFAULT_VULGO_MAP + customMappings.mapKeys { it.key.uppercase(Locale.ROOT) }
        for ((key, value) in combinedMap) {
            val cleanKey = cleanDriverName(key).uppercase(Locale.ROOT)
            if (cleanRaw.startsWith(cleanKey) || cleanKey.startsWith(cleanRaw)) {
                return value
            }
            // First 2 words match
            val rawWords = cleanRaw.split(" ").filter { it.isNotBlank() }
            val keyWords = cleanKey.split(" ").filter { it.isNotBlank() }
            if (rawWords.size >= 2 && keyWords.size >= 2) {
                if (rawWords[0] == keyWords[0] && rawWords[1] == keyWords[1]) {
                    return value
                }
            } else if (rawWords.isNotEmpty() && keyWords.isNotEmpty()) {
                if (rawWords[0] == keyWords[0] && rawWords[0].length >= 4) {
                    return value
                }
            }
        }

        // 4. Fallback: clean driver name or first name
        val clean = cleanDriverName(trimmedRaw)
        val firstWord = clean.split(" ").firstOrNull { it.isNotBlank() } ?: clean
        return firstWord.uppercase(Locale.ROOT)
    }

    fun parsePastedData(
        rawText: String,
        customMappings: Map<String, String> = emptyMap()
    ): List<DriverSummary> {
        if (rawText.isBlank()) return emptyList()

        val lines = rawText.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (lines.isEmpty()) return emptyList()

        // Determine delimiter: TAB (\t), SEMICOLON (;), or COMMA (,)
        val firstLine = lines.first()
        val delimiter = when {
            firstLine.contains("\t") -> "\t"
            firstLine.contains(";") -> ";"
            firstLine.contains(",") -> ","
            else -> "\t"
        }

        var driverColIndex = 2 // Column C default (0-indexed: A=0, B=1, C=2)
        var deliveryTimeColIndex = 6 // Column G default (0-indexed: G=6)

        var startIndex = 0

        // Check if first line is a header line
        val firstRowCols = firstLine.split(delimiter).map { it.trim() }
        val isHeader = firstRowCols.any { col ->
            val lcol = col.lowercase(Locale.ROOT)
            lcol.contains("responsável") || lcol.contains("responsavel") ||
            lcol.contains("motorista") || lcol.contains("horário") ||
            lcol.contains("horario") || lcol.contains("número de pedido") ||
            lcol.contains("numero de pedido")
        }

        if (isHeader) {
            startIndex = 1
            // Try to dynamically detect driver column and delivery time column
            firstRowCols.forEachIndexed { index, colHeader ->
                val lcol = colHeader.lowercase(Locale.ROOT)
                if (lcol.contains("responsável") || lcol.contains("responsavel") || lcol.contains("motorista")) {
                    driverColIndex = index
                }
                if (lcol.contains("horário da entrega") || lcol.contains("horario da entrega") || lcol.contains("horário de entrega") || lcol.contains("horario de entrega")) {
                    deliveryTimeColIndex = index
                }
            }
        }

        // Data map: Vulgo -> Pair(DriverFullName, TotalCount, OkCount)
        val driverDataMap = mutableMapOf<String, Triple<String, Int, Int>>()

        for (i in startIndex until lines.size) {
            val line = lines[i]
            val cols = line.split(delimiter)

            if (cols.isEmpty()) continue

            val rawDriverName = if (driverColIndex < cols.size) cols[driverColIndex].trim() else ""
            if (rawDriverName.isBlank()) continue

            val vulgo = resolveVulgo(rawDriverName, customMappings)

            val deliveryTimeStr = if (deliveryTimeColIndex < cols.size) cols[deliveryTimeColIndex].trim() else ""
            // Delivery is OK if Horário da entrega is filled (not empty and not "-")
            val isOk = deliveryTimeStr.isNotEmpty() && deliveryTimeStr != "-" && !deliveryTimeStr.equals("null", ignoreCase = true)

            val current = driverDataMap[vulgo]
            if (current == null) {
                driverDataMap[vulgo] = Triple(rawDriverName, 1, if (isOk) 1 else 0)
            } else {
                driverDataMap[vulgo] = Triple(
                    current.first, // keep first full name
                    current.second + 1,
                    current.third + (if (isOk) 1 else 0)
                )
            }
        }

        return driverDataMap.map { (vulgo, data) ->
            DriverSummary(
                driverFullName = data.first,
                vulgo = vulgo,
                total = data.second,
                ok = data.third
            )
        }.sortedWith(
            compareByDescending<DriverSummary> { it.percentOk }
                .thenByDescending { it.ok }
                .thenByDescending { it.total }
                .thenBy { it.vulgo }
        )
    }

    fun computeOverallSummary(drivers: List<DriverSummary>): OverallSummary {
        val totalDeliveries = drivers.sumOf { it.total }
        val totalOk = drivers.sumOf { it.ok }
        val totalFaltam = drivers.sumOf { it.faltam }
        val overallPercent = if (totalDeliveries > 0) (totalOk.toDouble() / totalDeliveries.toDouble() * 100) else 0.0

        return OverallSummary(
            totalDrivers = drivers.size,
            totalDeliveries = totalDeliveries,
            totalOk = totalOk,
            totalFaltam = totalFaltam,
            overallPercentOk = overallPercent
        )
    }
}
