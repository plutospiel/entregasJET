package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DriverSummary
import com.example.data.OverallSummary
import com.example.ui.theme.HeaderBg
import com.example.ui.theme.OnPurpleContainer
import com.example.ui.theme.PurpleContainer
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.PurpleSubtle
import com.example.ui.theme.SuccessGreen100Bg
import com.example.ui.theme.SuccessGreen100Text
import com.example.ui.theme.SuccessGreenText
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WarningRedBg
import com.example.ui.theme.WarningRedText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Screen2(
    driverSummaries: List<DriverSummary>,
    overallSummary: OverallSummary,
    onBackToScreen1: () -> Unit,
    onCopyResults: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = PurpleContainer,
                            modifier = Modifier.padding(end = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalShipping,
                                contentDescription = null,
                                tint = PurplePrimary,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Resultados da Planilha",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                )
                            )
                            Text(
                                text = "Classificação Decrescente",
                                style = MaterialTheme.typography.labelSmall,
                                color = PurpleSubtle
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackToScreen1,
                        modifier = Modifier.testTag("btn_back_top")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar para Tela 1"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onCopyResults,
                        modifier = Modifier.testTag("btn_copy_top")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copiar Resultado",
                            tint = PurplePrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // 1. ULTRA-ROUNDED EXECUTIVE SUMMARY CARD (32.dp corners)
                Card(
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = PurpleContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, shape = RoundedCornerShape(32.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "RESUMO GERAL • ENTREGAS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                ),
                                color = PurpleSubtle
                            )

                            Surface(
                                shape = CircleShape,
                                color = OnPurpleContainer.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "${overallSummary.totalDrivers} Motoristas",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = OnPurpleContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = overallSummary.percentOkFormatted,
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 38.sp
                                    ),
                                    color = OnPurpleContainer
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "OK",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = PurpleSubtle,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                ) {
                                    Text(
                                        text = "${overallSummary.totalOk} de ${overallSummary.totalDeliveries} Entregues",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = OnPurpleContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                                if (overallSummary.totalFaltam > 0) {
                                    Text(
                                        text = "Faltam ${overallSummary.totalFaltam} entregas",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFB91C1C)
                                    )
                                } else {
                                    Text(
                                        text = "100% Concluído! 🎉",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = SuccessGreen100Text
                                    )
                                }
                            }
                        }
                    }
                }

                if (driverSummaries.isEmpty()) {
                    // Empty state card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = SurfaceCard
                        ),
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = PurpleSubtle,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Nenhum dado processado",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Retorne à Tela 1 e cole a tabela de entregas.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    // 2. ULTRA-ROUNDED DRIVER LIST
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        shape = RoundedCornerShape(28.dp),
                        color = SurfaceCard,
                        border = androidx.compose.foundation.BorderStroke(1.dp, HeaderBg)
                    ) {
                        Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {

                            // Table Header Bar (Pill shape)
                            Surface(
                                shape = CircleShape,
                                color = HeaderBg,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "MOTORISTA (VULGO)",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp,
                                            letterSpacing = 0.8.sp
                                        ),
                                        color = PurpleSubtle,
                                        modifier = Modifier.weight(2.0f)
                                    )
                                    Text(
                                        text = "TOT / OK",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp
                                        ),
                                        color = PurpleSubtle,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1.1f)
                                    )
                                    Text(
                                        text = "FALTAM",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp
                                        ),
                                        color = PurpleSubtle,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(0.9f)
                                    )
                                    Text(
                                        text = "% OK",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp
                                        ),
                                        color = PurpleSubtle,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1.1f)
                                    )
                                }
                            }

                            // Driver List - Sorted descending by % OK
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                itemsIndexed(driverSummaries) { index, item ->
                                    val is100Percent = item.faltam == 0 && item.total > 0

                                    // Highlight 100% completed drivers with soft green container (#D0F0D0)
                                    val rowBgColor = if (is100Percent) SuccessGreen100Bg else Color.White
                                    val rowBorderColor = if (is100Percent) SuccessGreen100Text.copy(alpha = 0.4f) else HeaderBg.copy(alpha = 0.6f)

                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = rowBgColor,
                                        border = androidx.compose.foundation.BorderStroke(1.dp, rowBorderColor),
                                        shadowElevation = if (is100Percent) 2.dp else 1.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Driver Avatar + Vulgo Name
                                            Row(
                                                modifier = Modifier.weight(2.0f),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = if (is100Percent) SuccessGreen100Text else PurplePrimary,
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        if (is100Percent) {
                                                            Icon(
                                                                imageVector = Icons.Default.CheckCircle,
                                                                contentDescription = null,
                                                                tint = Color.White,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        } else {
                                                            Text(
                                                                text = item.vulgo.take(1).uppercase(),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = Color.White
                                                            )
                                                        }
                                                    }
                                                }

                                                Spacer(modifier = Modifier.width(8.dp))

                                                Column {
                                                    Text(
                                                        text = item.vulgo,
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 14.sp
                                                        ),
                                                        color = if (is100Percent) SuccessGreen100Text else Color(0xFF1D1B20),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (item.faltam > 0) {
                                                        Text(
                                                            text = "Faltam ${item.faltam}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = Color(0xFFB91C1C),
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                    } else {
                                                        Text(
                                                            text = "Concluído",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = SuccessGreen100Text,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }

                                            // TOTAL / OK
                                            Column(
                                                modifier = Modifier.weight(1.1f),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = "${item.total} / ${item.ok}",
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontFamily = FontFamily.Monospace,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = if (is100Percent) SuccessGreen100Text else OnPurpleContainer
                                                )
                                                Text(
                                                    text = "tot / ok",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontSize = 9.sp,
                                                    color = Color.Gray
                                                )
                                            }

                                            // FALTAM
                                            Box(
                                                modifier = Modifier.weight(0.9f),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (item.faltam > 0) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = WarningRedBg
                                                    ) {
                                                        Text(
                                                            text = item.faltam.toString(),
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontFamily = FontFamily.Monospace,
                                                                fontWeight = FontWeight.Bold
                                                            ),
                                                            color = WarningRedText,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                } else {
                                                    Text(
                                                        text = "0",
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontFamily = FontFamily.Monospace
                                                        ),
                                                        color = Color.Gray
                                                    )
                                                }
                                            }

                                            // % OK Pill Badge
                                            Box(
                                                modifier = Modifier.weight(1.1f),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                val badgeBg = when {
                                                    is100Percent -> SuccessGreen100Bg
                                                    item.percentOk >= 80.0 -> PurpleContainer
                                                    else -> WarningRedBg
                                                }
                                                val badgeText = when {
                                                    is100Percent -> SuccessGreen100Text
                                                    item.percentOk >= 80.0 -> OnPurpleContainer
                                                    else -> WarningRedText
                                                }

                                                Surface(
                                                    shape = CircleShape,
                                                    color = badgeBg,
                                                    modifier = Modifier.border(
                                                        width = if (is100Percent) 1.dp else 0.dp,
                                                        color = if (is100Percent) SuccessGreen100Text.copy(alpha = 0.6f) else Color.Transparent,
                                                        shape = CircleShape
                                                    )
                                                ) {
                                                    Text(
                                                        text = item.percentOkFormatted,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = FontFamily.Monospace,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontSize = 11.sp
                                                        ),
                                                        color = badgeText,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // TOTAL GERAL FOOTER (Ultra-Rounded Pill Banner)
                            Surface(
                                shape = CircleShape,
                                color = OnPurpleContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "TOTAL GERAL",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = Color.White,
                                        modifier = Modifier.weight(2.0f)
                                    )

                                    Text(
                                        text = "${overallSummary.totalDeliveries} / ${overallSummary.totalOk}",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color(0xFF86EFAC),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1.1f)
                                    )

                                    Text(
                                        text = overallSummary.totalFaltam.toString(),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color(0xFFFCA5A5),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(0.9f)
                                    )

                                    Text(
                                        text = overallSummary.percentOkFormatted,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color(0xFF93C5FD),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1.1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. ULTRA-ROUNDED ACTION BUTTONS
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Button to Copy Results
                if (driverSummaries.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onCopyResults,
                        shape = CircleShape,
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, PurplePrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("btn_copy_results")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            tint = PurplePrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "COPIAR RESULTADO PARA COMPARTILHAR",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = PurplePrimary
                        )
                    }
                }

                // BUTTON TO RETURN TO SCREEN 1 (NOVA IMPORTAÇÃO)
                Button(
                    onClick = onBackToScreen1,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PurplePrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("btn_back_to_screen1")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "NOVA IMPORTAÇÃO",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                    )
                }
            }
        }
    }
}
