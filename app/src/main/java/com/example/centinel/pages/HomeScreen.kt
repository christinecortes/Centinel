package com.example.centinel.pages

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

//@Composable
//fun HomeScreen(){
//    Box (modifier = Modifier
//        .fillMaxSize(),
//        contentAlignment = Alignment.Center
//    ){
//        Text(
//            text = "Home Screen",
//            style = MaterialTheme.typography.headlineLarge
//        )
//    }
//}



import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.*
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.centinel.ui.theme.Blue
import com.example.centinel.ui.theme.GreenIncome
import com.example.centinel.ui.theme.Orange
import com.example.centinel.ui.theme.PlusJakartaSans
import com.example.centinel.ui.theme.RedExpense

@Composable
fun HomeScreen(
    onViewAllWallets: () -> Unit = {},
    onOpenWallet: () -> Unit = {}
) {
    val chrome = MaterialTheme.colorScheme.surfaceContainer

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

            // Greeting + bell
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Good evening, John.",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { /* TODO: notifications */ }) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsNone,
                        contentDescription = "Notifications",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            NetBalanceCard(
                amount = "₱ 5,436,788",
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatMiniCard(
                    label = "Income",
                    amount = "₱ 8,501,001",
                    dotColor = GreenIncome,
                    modifier = Modifier.weight(1f)
                )
                StatMiniCard(
                    label = "Expenses",
                    amount = "₱ 3,064,213",
                    dotColor = RedExpense,
                    modifier = Modifier.weight(1f)
                )
            }

            DonutCard(
                incomePercent = 0.76f,
                expensesPercent = 0.24f,
                streakDays = 81
            )

            SectionContainer(
                itemSpacing = 12.dp
            ) {
                SectionHeader(
                    title = "All Wallets",
                    actionText = "View All",
                    onAction = onViewAllWallets
                )

                WalletCard(name = "Business", balance = "₱ 5,422,088", onClick = onOpenWallet)
                WalletCard(name = "GCash",    balance = "₱ 2,300",    onClick = onOpenWallet)
                WalletCard(name = "Payroll",  balance = "₱ 12,400",   onClick = onOpenWallet)
            }

            Spacer(Modifier.height(72.dp))
        }
    }
}

@Composable
private fun NetBalanceCard(
    amount: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    val bg = Color(0xFF5EA3FF)//Blue
    val tile = Color.White.copy(alpha = 0.2f)

    Surface(
        modifier = modifier.heightIn(min = 110.dp),
        shape = shape,
        color = bg,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, Color.DarkGray) // MaterialTheme.colorScheme.outline.copy(alpha = .25f))
    ) {
        Box(Modifier.fillMaxWidth()) {
            // subtle tile pattern
            Canvas(Modifier.matchParentSize()) {
                val s = 22.dp.toPx()
                for (x in 0..(size.width / s).toInt()) {
                    for (y in 0..(size.height / s).toInt()) {
                        drawRect(
                            color = tile,
                            topLeft = Offset(x * s, y * s),
                            size = Size(s, s)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "Net Balance",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = PlusJakartaSans
                    ),
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    amount,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color.White
                )
            }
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
        border = BorderStroke(1.dp, Color.DarkGray) // MaterialTheme.colorScheme.outline.copy(alpha = .25f))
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

@Composable
private fun DonutCard(
    incomePercent: Float,
    expensesPercent: Float,
    streakDays: Int,
    chartSize: Dp = 220.dp,
    stroke: Dp = 26.dp
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, Color.DarkGray) // MaterialTheme.colorScheme.outline.copy(alpha = .25f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(chartSize),
                contentAlignment = Alignment.Center
            ) {
                val inc = incomePercent.coerceIn(0f, 1f)
                val exp = expensesPercent.coerceIn(0f, 1f)
                val green = GreenIncome
                val red = RedExpense

                Canvas(Modifier.fillMaxSize()) {

                    val diameter = size.minDimension
                    val arcStroke = Stroke(width = stroke.toPx(), cap = StrokeCap.Round)
                    val pad = stroke.toPx() / 2 + 6.dp.toPx()
                    val topLeft = Offset(pad, pad)
                    val arcSize = Size(diameter - pad * 2, diameter - pad * 2)

                    drawArc(
                        color = green,
                        startAngle = 270f,
                        sweepAngle = 360f * inc,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = arcStroke
                    )

                    drawArc(
                        color = red,
                        startAngle = 270f + 360f * inc + 2f,
                        sweepAngle = 360f * exp - 2f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = arcStroke
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Streak",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = PlusJakartaSans),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = "Streak fire",
                            tint = Orange,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "$streakDays days",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Orange
                        )
                    }
                }

            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(50))
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text,
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = PlusJakartaSans),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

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
fun WalletCard(
    name: String,
    balance: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    cardHeight: Dp = 64.dp
) {
    val outline = Color.Gray
    val accentBlue = Blue
    val corner = 14.dp

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(corner),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, outline),
        color = MaterialTheme.colorScheme.surface,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(cardHeight),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(12.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = corner, bottomStart = corner,
                            topEnd = 0.dp, bottomEnd = 0.dp
                        )
                    )
                    .background(accentBlue)
            )

            Spacer(Modifier.width(10.dp))

            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 16.dp)
                    .padding(end = 12.dp)
            )

            Text(
                text = balance,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(vertical = 16.dp)
                    .padding(end = 12.dp)
            )
        }
    }
}