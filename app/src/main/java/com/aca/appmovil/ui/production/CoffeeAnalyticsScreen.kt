package com.aca.appmovil.ui.production

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aca.appmovil.R
import com.aca.appmovil.domain.CoffeeTypeChartData
import com.aca.appmovil.domain.MonthlyCoffeeStat
import com.aca.appmovil.domain.ProductionAnalytics
import com.aca.appmovil.domain.ProductionCalendar
import com.aca.appmovil.domain.model.CoffeeSale
import com.aca.appmovil.domain.model.CoffeeType
import com.aca.appmovil.ui.theme.GestCafeChartColors
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

// Paleta GestCafé (versión web)
private val CoffeeGreen = Color(0xFF1A4D2E)
private val CoffeeCream = Color(0xFFF4E3C0)
private val InkPrimary = Color(0xFF1B1B1B)
private val InkSecondary = Color(0xFF4B5563)
private val InkMuted = Color(0xFF6B7280)
private val CardWhite = Color.White.copy(alpha = 0.96f)
private val BorderGray = Color(0xFFD1D5DB)
private val DividerGray = Color(0xFFE5E7EB)
private val SoftGreenTint = Color(0xFFEEF3F0)

private val CardShape = RoundedCornerShape(12.dp)
private val ControlShape = RoundedCornerShape(8.dp)
private val HeaderTopShape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)

private val LeftAxisWidth = 48.dp
private val RightAxisWidth = 66.dp
private val ChartTopPadding = 24.dp
private val ChartBottomPadding = 30.dp
private val EsColombiaLocale = Locale.forLanguageTag("es-CO")

// Quita espacios normales, indivisibles (\u00A0) o finos (\u202F) después del signo $
private const val Ws = "[\\s\u00A0\u202F]"
private val CurrencySpaceRegex = Regex("\\$" + Ws + "+")

private fun cleanCurrencySpacing(text: String): String =
    CurrencySpaceRegex.replace(text) { "$" }

@Composable
fun CoffeeAnalyticsScreen(
    farmName: String,
    sales: List<CoffeeSale>,
    modifier: Modifier = Modifier,
    remoteCharts: List<CoffeeTypeChartData>? = null,
    onYearSelected: (Int) -> Unit = {},
    statusMessage: String? = null,
    isLoading: Boolean = false,
    selectedYear: Int? = null,
) {
    CoffeeAnalyticsContent(
        farmName = farmName,
        sales = sales,
        remoteCharts = remoteCharts,
        onYearSelected = onYearSelected,
        statusMessage = statusMessage,
        isLoading = isLoading,
        selectedYear = selectedYear,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
    )
}

@Composable
internal fun CoffeeAnalyticsContent(
    farmName: String,
    sales: List<CoffeeSale>,
    modifier: Modifier = Modifier,
    remoteCharts: List<CoffeeTypeChartData>? = null,
    onYearSelected: (Int) -> Unit = {},
    statusMessage: String? = null,
    isLoading: Boolean = false,
    selectedYear: Int? = null,
) {
    val currentYear = remember { ProductionCalendar.currentYearMonthAndDay().first }
    val availableYears = remember(sales, currentYear) {
        ProductionAnalytics.availableYears(sales, currentYear)
    }
    var localYear by rememberSaveable { mutableIntStateOf(currentYear) }
    val activeYear = (selectedYear ?: localYear).takeIf { it in availableYears }
        ?: availableYears.first()
    var yearMenuExpanded by remember { mutableStateOf(false) }

    val charts = remoteCharts ?: remember(sales, activeYear) {
        ProductionAnalytics.chartsForYear(sales, activeYear)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(
                        R.string.analytics_title,
                        farmName,
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                )
                Text(
                    text = stringResource(R.string.analytics_subtitle),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                    ),
                    color = InkSecondary,
                )
            }

            Box {
                Surface(
                    onClick = { yearMenuExpanded = true },
                    shape = RoundedCornerShape(10.dp),
                    color = CoffeeGreen,
                    shadowElevation = 2.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = activeYear.toString(),
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                            fontWeight = FontWeight.Bold,
                            color = CoffeeCream,
                            maxLines = 1,
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Filled.ArrowDropDown,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = CoffeeCream,
                        )
                    }
                }
                DropdownMenu(
                    expanded = yearMenuExpanded,
                    onDismissRequest = { yearMenuExpanded = false },
                ) {
                    availableYears.forEach { year ->
                        val isSelected = year == activeYear
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = year.toString(),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) CoffeeGreen else InkPrimary,
                                )
                            },
                            onClick = {
                                localYear = year
                                onYearSelected(year)
                                yearMenuExpanded = false
                            },
                        )
                    }
                }
            }
        }

        if (statusMessage != null || isLoading) {
            AnalyticsStatusCard(
                isLoading = isLoading,
                statusMessage = statusMessage,
            )
        }

        if (!isLoading) {
            if (charts.isEmpty()) {
                EmptyAnalyticsCard(year = activeYear)
            } else {
                charts.forEach { chartData ->
                    CoffeeTypeChartCard(chart = chartData)
                }
            }
        }
    }
}

@Composable
private fun AnalyticsStatusCard(
    isLoading: Boolean,
    statusMessage: String?,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = ControlShape,
        color = CardWhite,
        border = BorderStroke(1.dp, BorderGray),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (isLoading) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = CoffeeGreen,
                    )
                    Text(
                        text = "Cargando estadísticas…",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkPrimary,
                    )
                }
            }
            if (statusMessage != null) {
                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun CoffeeTypeChartCard(chart: CoffeeTypeChartData) {
    val typeName = stringResource(chart.coffeeType.labelRes())
    val valueSeriesLabel = stringResource(
        R.string.analytics_series_value,
        typeName.lowercase(EsColombiaLocale),
    )
    val kgSeriesLabel = stringResource(R.string.analytics_series_kg)
    var selectedMonth by remember(chart.year, chart.coffeeType, chart.monthlyStats) {
        mutableStateOf(chart.monthlyStats.lastOrNull()?.month)
    }
    val selectedStat = chart.monthlyStats.firstOrNull { it.month == selectedMonth }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        color = CardWhite,
        border = BorderStroke(1.dp, BorderGray),
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Franja superior verde estilo GestCafé web
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(HeaderTopShape)
                    .background(CoffeeGreen)
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(
                        R.string.analytics_chart_title,
                        typeName.uppercase(EsColombiaLocale),
                    ),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        lineHeight = 19.sp,
                    ),
                    fontWeight = FontWeight.Bold,
                    color = CoffeeCream,
                    textAlign = TextAlign.Center,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                DualAxisMonthlyBarChart(
                    chart = chart,
                    selectedMonth = selectedMonth,
                    onSelectMonth = { month -> selectedMonth = month },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(236.dp),
                )

                if (chart.monthlyStats.size > 1) {
                    Text(
                        text = stringResource(R.string.analytics_tap_hint),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                        color = InkMuted,
                        textAlign = TextAlign.Center,
                    )
                }

                selectedStat?.let { stat ->
                    MonthDetailTooltipCard(
                        stat = stat,
                        kgSeriesLabel = kgSeriesLabel,
                        valueSeriesLabel = valueSeriesLabel,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LegendItem(
                        color = MaterialTheme.colorScheme.primary,
                        label = kgSeriesLabel,
                    )
                    LegendItem(
                        color = GestCafeChartColors.ValueBarGreen,
                        label = valueSeriesLabel,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
            }
        }
    }
}

@Composable
private fun DualAxisMonthlyBarChart(
    chart: CoffeeTypeChartData,
    selectedMonth: Int?,
    onSelectMonth: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val leftAxisWidthPx = with(density) { LeftAxisWidth.toPx() }
    val rightAxisWidthPx = with(density) { RightAxisWidth.toPx() }
    val topPaddingPx = with(density) { ChartTopPadding.toPx() }
    val bottomPaddingPx = with(density) { ChartBottomPadding.toPx() }

    val kgAxisHeader = stringResource(R.string.analytics_axis_kg)
    val copAxisHeader = stringResource(R.string.analytics_axis_cop)
    val monthsAxisLabel = stringResource(R.string.analytics_axis_months)
    val kgBarColor = MaterialTheme.colorScheme.primary
    val copBarColor = GestCafeChartColors.ValueBarGreen
    val gridColor = DividerGray
    val baselineColor = Color(0xFF9CA3AF)
    val highlightColor = SoftGreenTint.copy(alpha = 0.85f)

    val axisHeaderStyle = remember {
        TextStyle(color = InkSecondary, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
    }
    val axisTickStyle = remember {
        TextStyle(color = InkSecondary, fontSize = 10.sp)
    }
    val monthStyle = remember {
        TextStyle(color = InkPrimary, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
    }

    Canvas(
        modifier = modifier.pointerInput(chart.monthlyStats, leftAxisWidthPx, rightAxisWidthPx) {
            detectTapGestures { tapOffset ->
                val plotWidth = (size.width - leftAxisWidthPx - rightAxisWidthPx).coerceAtLeast(1f)
                val relativeX = tapOffset.x - leftAxisWidthPx
                if (relativeX in 0f..plotWidth && chart.monthlyStats.isNotEmpty()) {
                    val slotWidth = plotWidth / chart.monthlyStats.size
                    val index =
                        (relativeX / slotWidth).toInt().coerceIn(0, chart.monthlyStats.lastIndex)
                    onSelectMonth(chart.monthlyStats[index].month)
                }
            }
        },
    ) {
        val plotLeft = leftAxisWidthPx
        val plotRight = size.width - rightAxisWidthPx
        val plotTop = topPaddingPx
        val plotBottom = size.height - bottomPaddingPx
        val plotWidth = (plotRight - plotLeft).coerceAtLeast(1f)
        val plotHeight = (plotBottom - plotTop).coerceAtLeast(1f)

        val kgHeaderLayout = textMeasurer.measure(kgAxisHeader, axisHeaderStyle)
        drawText(kgHeaderLayout, topLeft = Offset(0f, 0f))

        val copHeaderLayout = textMeasurer.measure(copAxisHeader, axisHeaderStyle)
        drawText(
            copHeaderLayout,
            topLeft = Offset((size.width - copHeaderLayout.size.width).coerceAtLeast(0f), 0f),
        )

        for (step in 0..chart.axisSteps) {
            val fraction = step.toFloat() / chart.axisSteps
            val y = plotBottom - (fraction * plotHeight)

            drawLine(
                color = if (step == 0) baselineColor else gridColor,
                start = Offset(plotLeft, y),
                end = Offset(plotRight, y),
                strokeWidth = if (step == 0) 1.5.dp.toPx() else 1.dp.toPx(),
            )

            val kgValue = chart.kgAxisMax * fraction
            val kgText = formatKilograms(kgValue)
            val kgLayout = textMeasurer.measure(kgText, axisTickStyle)
            drawText(
                kgLayout,
                topLeft = Offset(
                    x = (plotLeft - 6.dp.toPx() - kgLayout.size.width).coerceAtLeast(0f),
                    y = y - kgLayout.size.height / 2f,
                ),
            )

            val copValue = chart.copAxisMax * fraction
            val copText = formatCompactCop(copValue)
            val copLayout = textMeasurer.measure(copText, axisTickStyle)
            drawText(
                copLayout,
                topLeft = Offset(
                    x = plotRight + 6.dp.toPx(),
                    y = y - copLayout.size.height / 2f,
                ),
            )
        }

        val stats = chart.monthlyStats
        val slotWidth = plotWidth / stats.size
        val useAbbreviatedMonth = stats.size > 2

        stats.forEachIndexed { index, stat ->
            val slotLeft = plotLeft + (index * slotWidth)
            val slotPadding = (slotWidth * 0.14f).coerceAtMost(24.dp.toPx())
            val barGap = (slotWidth * 0.06f).coerceIn(4.dp.toPx(), 14.dp.toPx())
            val barWidth = ((slotWidth - (2 * slotPadding) - barGap) / 2f).coerceAtLeast(8f)

            if (stat.month == selectedMonth && stats.size > 1) {
                drawRect(
                    color = highlightColor,
                    topLeft = Offset(slotLeft, plotTop),
                    size = Size(slotWidth, plotHeight),
                )
            }

            val kgHeight =
                ((stat.totalKilograms / chart.kgAxisMax).toFloat() * plotHeight).coerceIn(
                    0f,
                    plotHeight,
                )
            val leftBarX = slotLeft + slotPadding
            drawRect(
                color = kgBarColor,
                topLeft = Offset(leftBarX, plotBottom - kgHeight),
                size = Size(barWidth, kgHeight),
            )

            val copHeight =
                ((stat.totalCop.toDouble() / chart.copAxisMax).toFloat() * plotHeight).coerceIn(
                    0f,
                    plotHeight,
                )
            val rightBarX = leftBarX + barWidth + barGap
            drawRect(
                color = copBarColor,
                topLeft = Offset(rightBarX, plotBottom - copHeight),
                size = Size(barWidth, copHeight),
            )

            val monthText = ProductionAnalytics.monthLabelUppercase(
                year = stat.year,
                month = stat.month,
                abbreviated = useAbbreviatedMonth,
            )
            val monthLayout = textMeasurer.measure(monthText, monthStyle)
            drawText(
                monthLayout,
                topLeft = Offset(
                    x = slotLeft + (slotWidth - monthLayout.size.width) / 2f,
                    y = plotBottom + 8.dp.toPx(),
                ),
            )
        }

        val monthsFooterLayout = textMeasurer.measure(monthsAxisLabel, axisTickStyle)
        drawText(
            monthsFooterLayout,
            topLeft = Offset(
                x = plotRight + 6.dp.toPx(),
                y = plotBottom + 8.dp.toPx(),
            ),
        )
    }
}

@Composable
private fun MonthDetailTooltipCard(
    stat: MonthlyCoffeeStat,
    kgSeriesLabel: String,
    valueSeriesLabel: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = ControlShape,
        color = SoftGreenTint,
        border = BorderStroke(1.dp, BorderGray),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = ProductionAnalytics.monthLabelUppercase(stat.year, stat.month),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                fontWeight = FontWeight.Bold,
                color = CoffeeGreen,
            )
            HorizontalDivider(color = DividerGray)
            TooltipMetricRow(
                dotColor = MaterialTheme.colorScheme.primary,
                label = kgSeriesLabel,
                value = formatKilograms(stat.totalKilograms),
            )
            TooltipMetricRow(
                dotColor = GestCafeChartColors.ValueBarGreen,
                label = valueSeriesLabel,
                value = cleanCurrencySpacing(formatCop(stat.totalCop)),
            )
        }
    }
}

@Composable
private fun TooltipMetricRow(
    dotColor: Color,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                color = InkPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(width = 14.dp, height = 9.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
            color = InkSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun EmptyAnalyticsCard(year: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        color = CardWhite,
        border = BorderStroke(1.dp, BorderGray),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(SoftGreenTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.BarChart,
                    contentDescription = null,
                    tint = CoffeeGreen,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = stringResource(R.string.analytics_empty_title, year),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.analytics_empty_description),
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
internal fun CoffeeTypeBadge(coffeeType: CoffeeType) {
    val (containerColor, textColor) = coffeeType.badgeColors()
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor,
    ) {
        Text(
            text = stringResource(coffeeType.labelRes()).uppercase(EsColombiaLocale),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1,
            softWrap = false,
        )
    }
}

internal fun CoffeeType.labelRes(): Int = when (this) {
    CoffeeType.CAFE_VERDE -> R.string.coffee_type_green
    CoffeeType.CAFE_SECO -> R.string.coffee_type_dry
    CoffeeType.PASILLA -> R.string.coffee_type_pasilla
}

internal fun CoffeeType.badgeColors(): Pair<Color, Color> = when (this) {
    CoffeeType.CAFE_VERDE -> GestCafeChartColors.GreenCoffeeBadge to Color.White
    CoffeeType.CAFE_SECO -> GestCafeChartColors.DryCoffeeBadge to GestCafeChartColors.DryCoffeeBadgeText
    CoffeeType.PASILLA -> GestCafeChartColors.PasillaBadge to Color.White
}

private fun formatCompactCop(value: Double): String {
    if (value >= 1_000_000.0) {
        val millions = NumberFormat.getNumberInstance(EsColombiaLocale).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 1
        }.format(value / 1_000_000.0)
        return "${millions}M"
    }
    return cleanCurrencySpacing(formatCop(BigDecimal.valueOf(value)))
}