    package com.aca.appmovil.ui.production

    import androidx.compose.foundation.Canvas
    import androidx.compose.foundation.background
    import androidx.compose.foundation.border
    import androidx.compose.foundation.gestures.detectTapGestures
    import androidx.compose.foundation.layout.Arrangement
    import androidx.compose.foundation.layout.Box
    import androidx.compose.foundation.layout.Column
    import androidx.compose.foundation.layout.Row
    import androidx.compose.foundation.layout.fillMaxSize
    import androidx.compose.foundation.layout.fillMaxWidth
    import androidx.compose.foundation.layout.height
    import androidx.compose.foundation.layout.padding
    import androidx.compose.foundation.layout.size
    import androidx.compose.foundation.rememberScrollState
    import androidx.compose.foundation.shape.CircleShape
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.foundation.verticalScroll
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.filled.ArrowDropDown
    import androidx.compose.material.icons.filled.BarChart
    import androidx.compose.material3.Card
    import androidx.compose.material3.CardDefaults
    import androidx.compose.material3.DropdownMenu
    import androidx.compose.material3.DropdownMenuItem
    import androidx.compose.material3.Icon
    import androidx.compose.material3.MaterialTheme
    import androidx.compose.material3.OutlinedButton
    import androidx.compose.material3.Surface
    import androidx.compose.material3.Text
    import androidx.compose.runtime.Composable
    import androidx.compose.runtime.getValue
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

    private val LeftAxisWidth = 44.dp
    private val RightAxisWidth = 60.dp
    private val ChartTopPadding = 24.dp
    private val ChartBottomPadding = 28.dp
    private val EsColombiaLocale = Locale.forLanguageTag("es-CO")

    /** Pantalla independiente (útil para Preview o navegación directa). */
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
                .padding(horizontal = 16.dp, vertical = 18.dp),
        )
    }

    /** Contenido reutilizable dentro de ProductionScreen sin scroll anidado. */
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
        var localYear by rememberSaveable { mutableStateOf(currentYear) }
        val activeYear = (selectedYear ?: localYear).takeIf { it in availableYears }
            ?: availableYears.first()
        var yearMenuExpanded by remember { mutableStateOf(false) }

        val charts = remoteCharts ?: remember(sales, activeYear) {
            ProductionAnalytics.chartsForYear(sales, activeYear)
        }

        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(16.dp),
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
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.analytics_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Box {
                    OutlinedButton(
                        onClick = { yearMenuExpanded = true },
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text(
                            text = activeYear.toString(),
                            fontWeight = FontWeight.SemiBold,
                        )
                        Icon(
                            imageVector = Icons.Filled.ArrowDropDown,
                            contentDescription = null,
                        )
                    }
                    DropdownMenu(
                        expanded = yearMenuExpanded,
                        onDismissRequest = { yearMenuExpanded = false },
                    ) {
                        availableYears.forEach { year ->
                            DropdownMenuItem(
                                text = { Text(year.toString()) },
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

            if (statusMessage != null) {
                Text(statusMessage, color = MaterialTheme.colorScheme.error)
            }
            if (isLoading) {
                Text("Cargando estadísticas…", style = MaterialTheme.typography.bodyMedium)
            } else if (charts.isEmpty()) {
                EmptyAnalyticsCard(year = activeYear)
            } else {
                charts.forEach { chartData ->
                    CoffeeTypeChartCard(chart = chartData)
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

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(
                        R.string.analytics_chart_title,
                        typeName.uppercase(EsColombiaLocale),
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )

                DualAxisMonthlyBarChart(
                    chart = chart,
                    selectedMonth = selectedMonth,
                    onSelectMonth = { month -> selectedMonth = month },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                )

                if (chart.monthlyStats.size > 1) {
                    Text(
                        text = stringResource(R.string.analytics_tap_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LegendItem(
                        color = MaterialTheme.colorScheme.primary,
                        label = kgSeriesLabel,
                    )
                    LegendItem(
                        color = GestCafeChartColors.ValueBarGreen,
                        label = valueSeriesLabel,
                    )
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
        val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
        val highlightColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)

        val axisHeaderStyle = remember(labelColor) {
            TextStyle(color = labelColor, fontSize = 10.sp, fontWeight = FontWeight.Medium)
        }
        val axisTickStyle = remember(labelColor) {
            TextStyle(color = labelColor, fontSize = 9.5.sp)
        }
        val monthStyle = remember(labelColor) {
            TextStyle(color = labelColor, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold)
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
                    color = gridColor,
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
                            plotHeight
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
                            plotHeight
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
                        y = plotBottom + 7.dp.toPx(),
                    ),
                )
            }

            val monthsFooterLayout = textMeasurer.measure(monthsAxisLabel, axisTickStyle)
            drawText(
                monthsFooterLayout,
                topLeft = Offset(
                    x = plotRight + 6.dp.toPx(),
                    y = plotBottom + 7.dp.toPx(),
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
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(10.dp),
                ),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = ProductionAnalytics.monthLabelUppercase(stat.year, stat.month),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                TooltipMetricRow(
                    dotColor = MaterialTheme.colorScheme.primary,
                    label = kgSeriesLabel,
                    value = formatKilograms(stat.totalKilograms),
                )
                TooltipMetricRow(
                    dotColor = GestCafeChartColors.ValueBarGreen,
                    label = valueSeriesLabel,
                    value = formatCop(stat.totalCop),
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
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }

    @Composable
    private fun LegendItem(color: Color, label: String) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(width = 14.dp, height = 8.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    @Composable
    private fun EmptyAnalyticsCard(year: Int) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.BarChart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp),
                )
                Text(
                    text = stringResource(R.string.analytics_empty_title, year),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.analytics_empty_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = textColor,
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
        return formatCop(BigDecimal.valueOf(value))
    }
