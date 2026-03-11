package com.example.centinel.ui.pages

import android.annotation.SuppressLint
import android.graphics.Paint
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.centinel.ui.theme.GreenIncome
import com.example.centinel.ui.theme.Orange
import com.example.centinel.ui.theme.PlusJakartaSans
import com.example.centinel.ui.theme.RedExpense
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Info
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedCard
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.yml.charts.axis.AxisData
import co.yml.charts.common.model.Point
import co.yml.charts.ui.linechart.LineChart
import co.yml.charts.ui.linechart.model.GridLines
import co.yml.charts.ui.linechart.model.IntersectionPoint
import co.yml.charts.ui.linechart.model.Line
import co.yml.charts.ui.linechart.model.LineChartData
import co.yml.charts.ui.linechart.model.LinePlotData
import co.yml.charts.ui.linechart.model.LineStyle
import co.yml.charts.ui.linechart.model.SelectionHighlightPoint
import co.yml.charts.ui.linechart.model.SelectionHighlightPopUp
import co.yml.charts.ui.linechart.model.ShadowUnderLine
import com.example.centinel.data.TrendPeriod
import com.example.centinel.util.Formatter
import com.example.centinel.viewmodel.HomeViewModel
import com.example.centinel.viewmodel.UserViewModel
import com.example.centinel.viewmodel.WalletViewModel
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    onViewAllWallets: () -> Unit = {},
    onOpenWallet: (Long) -> Unit,
    walletViewModel: WalletViewModel = hiltViewModel(),
    homeViewModel: HomeViewModel = hiltViewModel(),
    userViewModel: UserViewModel = hiltViewModel()
) {
    val userState by userViewModel.state.collectAsStateWithLifecycle()

    val chrome = MaterialTheme.colorScheme.surfaceContainer

    var showSheet by remember { mutableStateOf(false) }
    var items by remember { mutableStateOf(sampleNotifications()) }

    val walletState by walletViewModel.state.collectAsState()

    val wallets = walletState.wallets

    val homeState by homeViewModel.state.collectAsState()

    Scaffold(
        contentWindowInsets = WindowInsets(0,0,0,0),
        containerColor = chrome
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(Modifier.height(32.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${userViewModel.getGreeting()}, ${userState.nickname}.",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                // Notifications (pending feature)
//                IconButton(onClick = { showSheet = true }) {
//                    Icon(
//                        imageVector = Icons.Outlined.NotificationsNone,
//                        contentDescription = "Notifications",
//                        tint = MaterialTheme.colorScheme.onSurface
//                    )
//                }
            }

//            NotificationsSheet(
//                visible = showSheet,
//                notifications = items,
//                onDismiss = { showSheet = false },
//                onMarkAllRead = { items = items.map { it.copy(read = true) } },
//                onOpenNotification = { n ->
//                    items = items.map { if (it.id == n.id) it.copy(read = true) else it }
//                    showSheet = false
//                }
//            )

            NetBalanceCard(
                amount = Formatter.formatCurrency(homeState.netBalance, "₱"),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatMiniCard(
                    label = "Income",
                    amount = Formatter.formatCurrency(homeState.totalIncome, "₱"),
                    dotColor = GreenIncome,
                    modifier = Modifier.weight(1f)
                )
                StatMiniCard(
                    label = "Expenses",
                    amount = Formatter.formatCurrency(homeState.totalExpenses, "₱"),
                    dotColor = RedExpense,
                    modifier = Modifier.weight(1f)
                )
            }

            // Summary
            SectionContainer(
                itemSpacing = 10.dp
            ){
                SectionHeader(
                    title = "Summary"
                )
                OverviewDonutSection(
                    incomeAmount = homeState.totalIncome,
                    expenseAmount = homeState.totalExpenses,
                  //  streakDays = 81 // implement later
                )
            }

            // Hardcoded data for the balance trend line graph
            val monthlyBalance = listOf(
                BalancePoint("       Jan", 1000000f),
                BalancePoint("Feb", 2000000f),
                BalancePoint("Mar", 4000000f),
                BalancePoint("Apr", 3000000f),
                BalancePoint("May", 6000000f),
                BalancePoint("Jun", 8000000f),
                BalancePoint("Jul", 5000000f),
                BalancePoint("Aug", 7100000f),
                BalancePoint("Sep", 6000000f),
                BalancePoint("Oct", 5400000f),
                BalancePoint("Nov", 5100000f),
                BalancePoint("Dec", 7500000f),
            )

            // Balance Trend Line Graph (pending feature)
//            // Balance Trend line graph
//            SectionContainer(
//                itemSpacing = 10.dp
//            ){
//                SectionHeader(
//                    title = "Balance Trend"
//                )
//                BalanceTrendCard(
//                    data = monthlyBalance,
//                    modifier = Modifier.fillMaxWidth()
//                )
////                BalanceTrendCard(
////                    data = homeState.trendPoints,
////                    selectedPeriod = homeState.trendPeriod,
////                    onPeriodChange = homeViewModel::onTrendPeriodChange,
////                    modifier = Modifier.fillMaxWidth()
////                )
//            }

            // All Wallets section
            SectionContainer(
                itemSpacing = 12.dp
            ) {
                SectionHeader(
                    title = "All Wallets",
                    actionText = "View All",
                    onAction = onViewAllWallets
                )

                wallets.take(3).forEach { wallet ->
                    WalletCard(
                        name = wallet.name,
                        balance = formatMoney(wallet.balance),
                        onClick = {
                            onOpenWallet(wallet.walletId)
                        }
                    )
                }
            }
            Spacer(Modifier.height(72.dp))
        }
    }
}

@Composable
fun OverviewDonutSection(
    incomeAmount: BigDecimal,
    expenseAmount: BigDecimal,
    //streakDays: Int,
    modifier: Modifier = Modifier,
    chartSize: Dp = 220.dp,
    stroke: Dp = 36.dp
) {
    val total = (incomeAmount + expenseAmount)
        .max(BigDecimal.ONE)

    val incomePercent =
        incomeAmount
            .divide(total, 4, RoundingMode.HALF_UP)
            .toFloat()
            .coerceIn(0f, 1f)

    val expensesPercent =
        expenseAmount
            .divide(total, 4, RoundingMode.HALF_UP)
            .toFloat()
            .coerceIn(0f, 1f)

    DonutCard(
        incomePercent = incomePercent,
        expensesPercent = expensesPercent,
       // streakDays = streakDays,
        chartSize = chartSize,
        stroke = stroke,
        modifier = modifier
    )
}

data class DonutSlice(
    val percent: Float,
    val color: Color,
    val label: String
)

@Composable
fun DonutCard(
    modifier: Modifier = Modifier,
    incomePercent: Float,
    expensesPercent: Float,
   // streakDays: Int,
    chartSize: Dp = 220.dp,
    stroke: Dp = 36.dp
) {
    Column(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 0.dp)
            .fillMaxWidth()
            .wrapContentWidth(Alignment.CenterHorizontally),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(chartSize),
            contentAlignment = Alignment.Center
        ) {
            IncomeExpenseDonut(
                incomePercent = incomePercent,
                expensesPercent = expensesPercent,
                stroke = stroke
            )

            // Streak (pending feature)
//            Column(
//                horizontalAlignment = Alignment.CenterHorizontally
//            ) {
//                Text(
//                    "Streak",
//                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = PlusJakartaSans),
//                    color = MaterialTheme.colorScheme.onSurfaceVariant
//                )
//                Row(verticalAlignment = Alignment.CenterVertically) {
//                    Icon(
//                        imageVector = Icons.Filled.LocalFireDepartment,
//                        contentDescription = "Streak",
//                        tint = Orange,
//                        modifier = Modifier.size(24.dp)
//                    )
//                    Spacer(Modifier.width(6.dp))
//                    Text(
//                        "$streakDays days",
//                        style = MaterialTheme.typography.titleLarge.copy(
//                            fontFamily = PlusJakartaSans,
//                            fontWeight = FontWeight.Bold
//                        ),
//                        color = Orange
//                    )
//                }
//            }
        }
    }
}

@Composable
fun IncomeExpenseDonut(
    incomePercent: Float,
    expensesPercent: Float,
    stroke: Dp
) {
    val inc = incomePercent.coerceIn(0f, 1f)
    val exp = expensesPercent.coerceIn(0f, 1f)

    val isEmpty = inc == 0f && exp == 0f

    if (isEmpty) {
        // Show full gray donut when no data
        DonutChart(
            slices = listOf(
                DonutSlice(
                    percent = 1f,
                    color = Color.LightGray.copy(alpha = 0.4f),
                    label = "Empty"
                )
            ),
            stroke = stroke,
            minLabelPercent = 101
        )
    } else {
        DonutChart(
            slices = listOf(
                DonutSlice(percent = inc, color = GreenIncome, label = "Income"),
                DonutSlice(percent = exp, color = RedExpense,  label = "Expenses")
            ),
            stroke = stroke
        )
    }
}

@Composable
fun DonutChart(
    slices: List<DonutSlice>,
    stroke: Dp,
    minLabelPercent: Int = 4,
    minSweepDegrees: Float = 14f,
    gapDegrees: Float = 2f,
    startAngle: Float = 270f,
    percentFontSize: TextUnit = 18.sp
) {
    val density = LocalDensity.current
    val textSizePx = with(density) { percentFontSize.toPx() }

    val textPaint = remember(textSizePx) {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            color = android.graphics.Color.WHITE
            textSize = textSizePx
        }
    }

    Canvas(Modifier.fillMaxSize()) {
        val strokePx = stroke.toPx()
        val arcStroke = Stroke(width = strokePx, cap = StrokeCap.Round)

        val pad = strokePx / 2 + 6.dp.toPx()

        val diameter = size.minDimension
        val topLeft = Offset(pad, pad)
        val arcSize = Size(diameter - pad * 2, diameter - pad * 2)
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = arcSize.width / 2f
        val labelRadius = radius

        var currentAngle = startAngle

        slices.forEachIndexed { idx, slice ->
            val sweep = 360f * slice.percent

            // Main arc
            drawArc(
                color = slice.color,
                startAngle = currentAngle,
                sweepAngle = (sweep - if (idx < slices.lastIndex) gapDegrees else 0f).coerceAtLeast(0f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = arcStroke
            )

            val pctInt = if (idx == slices.lastIndex) {
                100 - slices.dropLast(1).sumOf { (it.percent * 100).roundToInt() }
            } else {
                (slice.percent * 100).roundToInt()
            }

            if (pctInt >= minLabelPercent && sweep >= minSweepDegrees) {
                val mid = currentAngle + sweep / 2f
                drawPercentLabelOnRing(
                    label = "$pctInt%",
                    angleDegrees = mid,
                    center = center,
                    radius = labelRadius,
                    paint = textPaint
                )
            }

            currentAngle += sweep
            if (idx < slices.lastIndex) currentAngle += gapDegrees
        }
    }
}

private fun DrawScope.drawPercentLabelOnRing(
    label: String,
    angleDegrees: Float,
    center: Offset,
    radius: Float,
    paint: Paint
) {
    val rad = Math.toRadians(angleDegrees.toDouble())
    val x = center.x + (radius * cos(rad)).toFloat()
    val y = center.y + (radius * sin(rad)).toFloat()

    drawIntoCanvas { canvas ->
        val nc = canvas.nativeCanvas
        val fm = paint.fontMetrics
        val textY = y - (fm.ascent + fm.descent) / 2f
        nc.drawText(label, x, textY, paint)
    }
}

@Composable
private fun NetBalanceCard(
    amount: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)

    val infiniteTransition = rememberInfiniteTransition(label = "card_anim")

    // Subtle breathing animation
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.015f,
        animationSpec = infiniteRepeatable(
            animation = tween(3500, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing"
    )

    // Shimmer animation
    val shimmerTranslate by infiniteTransition.animateFloat(
        initialValue = -1200f,   // far left off screen
        targetValue = 2000f,     // far right off screen
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 4000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translate"
    )

    val backgroundGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF1E2A3A),
            Color(0xFF2C3E50),
            Color(0xFF5D7FA3)
        )
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            Color.Transparent,
            Color.White.copy(alpha = 0.15f),
            Color.Transparent
        ),
        start = Offset(shimmerTranslate, shimmerTranslate),
        end = Offset(shimmerTranslate + 300f, shimmerTranslate + 300f)
    )

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .heightIn(min = 110.dp)
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = Color(0xFF3A86FF),
                spotColor = Color(0xFF3A86FF)
            ),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(
            1.dp,
            Color.White.copy(alpha = 0.15f)
        )
    ) {
        Box(
            modifier = Modifier
                .background(backgroundGradient)
                .fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Net Balance",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = PlusJakartaSans
                    ),
                    color = Color.White.copy(alpha = 0.9f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = amount,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color.White
                )
            }

            // Shimmer overlay
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(shimmerBrush)
            )
        }
    }
}

@Composable
private fun StatMiniCard(
    label: String,
    amount: String,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, Color.DarkGray)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(dotColor)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = PlusJakartaSans),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                amount,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

data class BalancePoint(
    val label: String,
    val balance: Float
)

@Composable
fun BalanceTrendCard(
    data: List<BalancePoint>,
    modifier: Modifier = Modifier,
    height: Dp = 240.dp,
    stepsY: Int = 4,
    lineColor: Color = MaterialTheme.colorScheme.primary,
    currency: String = "₱"

//    data: List<BalancePoint>,
//    selectedPeriod: TrendPeriod,
//    onPeriodChange: (TrendPeriod) -> Unit,
//    modifier: Modifier = Modifier,
//    height: Dp = 240.dp,
//    stepsY: Int = 4,
//    lineColor: Color = MaterialTheme.colorScheme.primary,
//    currency: String = "₱"
) {
    var selectedPeriod by remember { mutableStateOf(TrendPeriod.MONTHLY) }

    val isDark = isSystemInDarkTheme()

    // Colors
    val dataColor = if (isDark) Color.White else lineColor
    val axisLabelColor = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface
    val axisStrokeColor = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = .6f)
    val gridColor =
        if (isDark) Color.White.copy(alpha = .12f)
        else MaterialTheme.colorScheme.onSurface.copy(alpha = .08f)
    val popupBg =
        if (isDark) MaterialTheme.colorScheme.surface.copy(alpha = .95f)
        else MaterialTheme.colorScheme.surface
    val popupText = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface

    // Map to points
    //val points = data.mapIndexed { i, bp -> Point(i.toFloat(), bp.balance) }

    val points = remember(data) {
        data.mapIndexed { i, bp -> Point(i.toFloat(), bp.balance) }
    }

   // val yMax = (points.maxOfOrNull { it.y } ?: 0f)

    val yMax = remember(points) { points.maxOfOrNull { it.y } ?: 0f }

    val yMin = (points.minOfOrNull { it.y } ?: 0f)
    val yRange = (yMax - yMin).takeIf { it > 0f } ?: 1f

    val xAxis = AxisData.Builder()
        .steps(maxOf(points.size - 1, 0))
        .axisStepSize((max(1, points.size).coerceAtMost(8) * 12).dp)
        .startDrawPadding(0.dp)
        .labelData { i -> data.getOrNull(i)?.label ?: "" }
        .axisLabelColor(axisLabelColor)
        .axisLineColor(axisStrokeColor)
        .build()

//    val yAxis = AxisData.Builder()
//        .steps(stepsY)
//        .labelData { step ->
//            val stepVal = yMin + (yRange / stepsY) * step
//            formatMoney(stepVal, currency)
//        }
//        .axisLabelColor(axisLabelColor)
//        .axisLineColor(axisStrokeColor)
//        .build()

    val areaBrush = Brush.verticalGradient(
        listOf(dataColor.copy(alpha = .35f), Color.Transparent)
    )

    val line = Line(
        dataPoints = points,
        lineStyle = LineStyle(color = dataColor),

        intersectionPoint = IntersectionPoint(
            color = dataColor,
            radius = 4.dp,
        ),
        selectionHighlightPoint = SelectionHighlightPoint(
            color = dataColor,
            radius = 6.dp
        ),

        selectionHighlightPopUp = SelectionHighlightPopUp(
            backgroundColor = popupBg,
            labelColor = popupText
        ),
        shadowUnderLine = ShadowUnderLine(alpha = 1f, brush = areaBrush)
    )

    val chartData = LineChartData(
        linePlotData = LinePlotData(lines = listOf(line)),
        xAxisData = xAxis,
        //yAxisData = yAxis,
        backgroundColor = Color.Transparent,
        gridLines = GridLines(
            color = gridColor,
            lineWidth = 1.dp,
            enableHorizontalLines = true,
            enableVerticalLines = true
        ),
        paddingTop = 10.dp,
        bottomPadding = 0.dp,
        paddingRight = 0.dp
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentWidth(Alignment.CenterHorizontally)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.CenterHorizontally),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            PeriodChip("Weekly", selectedPeriod == TrendPeriod.WEEKLY) { selectedPeriod = TrendPeriod.WEEKLY }
            PeriodChip("Monthly", selectedPeriod == TrendPeriod.MONTHLY) { selectedPeriod = TrendPeriod.MONTHLY }
            PeriodChip("Yearly", selectedPeriod == TrendPeriod.YEARLY) { selectedPeriod = TrendPeriod.YEARLY }


//            PeriodChip(
//                label = "Weekly",
//                selected = selectedPeriod == TrendPeriod.WEEKLY
//            ) {
//                onPeriodChange(TrendPeriod.WEEKLY)
//            }
//
//            PeriodChip(
//                label = "Monthly",
//                selected = selectedPeriod == TrendPeriod.MONTHLY
//            ) {
//                onPeriodChange(TrendPeriod.MONTHLY)
//            }
//
//            PeriodChip(
//                label = "Yearly",
//                selected = selectedPeriod == TrendPeriod.YEARLY
//            ) {
//                onPeriodChange(TrendPeriod.YEARLY)
//            }
//
        }

        Spacer(Modifier.height(8.dp))

        LineChart(
            modifier = Modifier
                .fillMaxWidth()
                .height(height),
            lineChartData = chartData
        )
    }
}

@Composable
fun PeriodChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = PlusJakartaSans
                )
            )
        },
        shape = RoundedCornerShape(12.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            labelColor = MaterialTheme.colorScheme.onSurface,
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        ),
        border = if (selected) null else FilterChipDefaults.filterChipBorder(enabled = true, selected = false)
    )
}

//@SuppressLint("DefaultLocale")
//fun formatMoney(value: Float, currency: String): String {
//    val abs = abs(value)
//    val suffix = when {
//        abs >= 1_000_000f -> String.format("%.1fM", value / 1_000_000f)
//        abs >= 1_000f     -> String.format("%.1fK", value / 1_000f)
//        else              -> String.format("%.0f", value)
//    }
//    return "$currency $suffix"
//}

@Composable
private fun SectionContainer(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    itemSpacing: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, Color.DarkGray)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(itemSpacing),
            content = content
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (actionText != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(
                    actionText,
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = PlusJakartaSans)
                )
            }
        }
    }
}

@Composable
fun NotificationCard(
    notification: AppNotification,
    onClick: (AppNotification) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Info,
    iconTint: Color = if (notification.read) MaterialTheme.colorScheme.primary else Orange,
    iconBg: Color = if (notification.read) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.inverseOnSurface
) {
    val outline = Color.DarkGray
    val corner = 14.dp

    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(corner),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, outline),
        onClick = { onClick(notification) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left icon
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint
                )
            }

            Spacer(Modifier.width(12.dp))

            // Text block
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = notification.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = if (notification.read) FontWeight.Normal else FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = notification.timeAgo,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = if (notification.read) FontWeight.Normal else FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = if (notification.read) FontWeight.Normal else FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    visible: Boolean,
    notifications: List<AppNotification>,
    onDismiss: () -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenNotification: (AppNotification) -> Unit
) {
    if (!visible) return

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)
                )
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Notifications",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onMarkAllRead) {
                        Icon(Icons.Outlined.DoneAll, contentDescription = "Mark all as Read")
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(notifications, key = { it.id }) { n ->
                        NotificationCard(
                            notification = n,
                            onClick = onOpenNotification,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

// Pending feature
data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val timeAgo: String,
    val read: Boolean = false
)

// Pending feature
private fun sampleNotifications() = listOf(
    AppNotification("1", "Budget nearly reached", "Groceries is at 92% of its limit.", "2h ago", true),
    AppNotification("2", "Recurring reminder", "Don’t forget to log today’s transactions.", "Today 7:00 PM"),
    AppNotification("3", "Wallet update", "You added ₱1,500 to Savings.", "Yesterday"),
    AppNotification("4", "New template saved", "‘Semi-monthly Pay’ is now available.", "2 days ago", true)
)