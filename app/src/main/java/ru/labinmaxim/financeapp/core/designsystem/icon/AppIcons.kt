package ru.labinmaxim.financeapp.core.designsystem.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * App icons converted from the vector drawables (`res/drawable/ic_*.xml`) into
 * [ImageVector]s, so they live in code instead of XML. Path geometry is parsed
 * verbatim from the original `pathData` via [PathParser] to stay pixel-identical.
 * Intrinsic stroke colors are kept for previews; call sites usually override them
 * through `Icon(tint = …)`.
 */
object AppIcons

private fun strokeIcon(
    name: String,
    pathData: String,
    color: Long,
    strokeWidth: Float = 2f,
    scale: Float = 1f,
    translationX: Float = 0f,
    translationY: Float = 0f,
    lineJoin: StrokeJoin = StrokeJoin.Miter,
    // Square viewport size. Tighten it to the path's visual bounds so the glyph
    // fills its render box edge-to-edge instead of sitting inset (default 24).
    viewport: Float = 24f,
): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = viewport.dp,
    defaultHeight = viewport.dp,
    viewportWidth = viewport,
    viewportHeight = viewport,
)
    .addGroup(scaleX = scale, scaleY = scale, translationX = translationX, translationY = translationY)
    .addPath(
        pathData = PathParser().parsePathString(pathData).toNodes(),
        stroke = SolidColor(Color(color)),
        strokeLineWidth = strokeWidth,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = lineJoin,
    )
    .clearGroup()
    .build()

private var expenses: ImageVector? = null
val AppIcons.Expenses: ImageVector
    get() = expenses ?: strokeIcon(
        name = "IcExpenses",
        pathData = "M8.9992 16.0047V6.00481M12.9988 7.00479H6.9994C6.46902 7.00479 5.96036 7.2155 5.58533 7.59057C5.21029 7.96563 4.9996 8.47433 4.9996 9.00476C4.9996 9.53518 5.21029 10.0439 5.58533 10.419C5.96036 10.794 6.46902 11.0047 6.9994 11.0047H10.999C11.5294 11.0047 12.038 11.2154 12.4131 11.5905C12.7881 11.9656 12.9988 12.4743 12.9988 13.0047C12.9988 13.5351 12.7881 14.0438 12.4131 14.4189C12.038 14.794 11.5294 15.0047 10.999 15.0047H4.9996M1 2.00454C1 1.73933 1.10535 1.48498 1.29286 1.29744C1.48038 1.10991 1.73471 1.00455 1.9999 1.00455C2.24749 1.00319 2.49033 1.07258 2.69983 1.20455L3.63274 1.80454C3.84175 1.93812 4.08462 2.00909 4.33267 2.00909C4.58071 2.00909 4.82358 1.93812 5.0326 1.80454L5.9665 1.20455C6.17552 1.07098 6.41839 1 6.66643 1C6.91448 1 7.15735 1.07098 7.36636 1.20455L8.29927 1.80454C8.50829 1.93812 8.75115 2.00909 8.9992 2.00909C9.24725 2.00909 9.49011 1.93812 9.69913 1.80454L10.632 1.20455C10.8411 1.07098 11.0839 1 11.332 1C11.58 1 11.8229 1.07098 12.0319 1.20455L12.9658 1.80454C13.1748 1.93812 13.4177 2.00909 13.6657 2.00909C13.9138 2.00909 14.1566 1.93812 14.3657 1.80454L15.2986 1.20455C15.5081 1.07258 15.7509 1.00319 15.9985 1.00455C16.2637 1.00455 16.518 1.10991 16.7055 1.29744C16.8931 1.48498 16.9984 1.73933 16.9984 2.00454V20.0043C16.9984 20.2695 16.8931 20.5238 16.7055 20.7114C16.518 20.8989 16.2637 21.0042 15.9985 21.0042C15.7509 21.0056 15.5081 20.9362 15.2986 20.8042L14.3657 20.2043C14.1566 20.0707 13.9138 19.9997 13.6657 19.9997C13.4177 19.9997 13.1748 20.0707 12.9658 20.2043L12.0319 20.8042C11.8229 20.9378 11.58 21.0088 11.332 21.0088C11.0839 21.0088 10.8411 20.9378 10.632 20.8042L9.69913 20.2043C9.49011 20.0707 9.24725 19.9997 8.9992 19.9997C8.75115 19.9997 8.50829 20.0707 8.29927 20.2043L7.36636 20.8042C7.15735 20.9378 6.91448 21.0088 6.66643 21.0088C6.41839 21.0088 6.17552 20.9378 5.9665 20.8042L5.0326 20.2043C4.82358 20.0707 4.58071 19.9997 4.33267 19.9997C4.08462 19.9997 3.84175 20.0707 3.63274 20.2043L2.69983 20.8042C2.49033 20.9362 2.24749 21.0056 1.9999 21.0042C1.73471 21.0042 1.48038 20.8989 1.29286 20.7114C1.10535 20.5238 1 20.2695 1 20.0043V2.00454Z",
        color = 0xFF1D192B,
        scale = 0.9091f,
        translationX = 3.82f,
        translationY = 2f,
    ).also { expenses = it }

private var income: ImageVector? = null
val AppIcons.Income: ImageVector
    get() = income ?: strokeIcon(
        name = "IcIncome",
        pathData = "M21.0016 6.99904V1H15.0011M21.0016 1L12.5009 9.49864L7.50052 4.49944L1 10.9984",
        color = 0xFF49454F,
        scale = 0.9091f,
        translationX = 2f,
        translationY = 6.55f,
    ).also { income = it }

private var accounts: ImageVector? = null
val AppIcons.Accounts: ImageVector
    get() = accounts ?: strokeIcon(
        name = "IcAccounts",
        pathData = "M15.0016 19V17C15.0016 15.9391 14.5801 14.9217 13.8299 14.1716C13.0797 13.4214 12.0621 13 11.0011 13H5.00046C3.93947 13 2.92194 13.4214 2.17171 14.1716C1.42148 14.9217 1 15.9391 1 17V19M12.0013 5C12.0013 7.20914 10.2102 9 8.0008 9C5.79141 9 4.00034 7.20914 4.00034 5C4.00034 2.79086 5.79141 1 8.0008 1C10.2102 1 12.0013 2.79086 12.0013 5Z",
        color = 0xFF49454F,
        translationX = 4f,
        translationY = 2f,
    ).also { accounts = it }

private var chevronLeft: ImageVector? = null
val AppIcons.ChevronLeft: ImageVector
    get() = chevronLeft ?: strokeIcon(
        name = "IcChevronLeft",
        pathData = "M15,18L9,12L15,6",
        color = 0xFF1D1B20,
    ).also { chevronLeft = it }

private var barChart: ImageVector? = null
val AppIcons.BarChart: ImageVector
    get() = barChart ?: strokeIcon(
        name = "IcBarChart",
        pathData = "M0.75,14.75H18.75M3.75,14.75V7.75M7.75,14.75V3.75M11.75,14.75V9.75M15.75,14.75V0.75",
        color = 0xFF333333,
        strokeWidth = 1.5f,
        translationX = 2.5f,
        translationY = 4f,
        lineJoin = StrokeJoin.Round,
    ).also { barChart = it }

private var account: ImageVector? = null
val AppIcons.Account: ImageVector
    get() = account ?: strokeIcon(
        name = "IcAccount",
        pathData = "M11.75 0.75H0.75V16.75H11.75L16.75 8.75L11.75 0.75Z",
        color = 0xFF7B5EA7,
        strokeWidth = 1.5f,
        translationX = 0f,
        translationY = 0f,
        lineJoin = StrokeJoin.Round,
        viewport = 17.5f,
    ).also { account = it }

private var time: ImageVector? = null
val AppIcons.Time: ImageVector
    get() = time ?: strokeIcon(
        name = "IcTime",
        pathData = "M5.75 3.75V0.75M11.75 3.75V0.75M0.75 7.75H16.75M3.75 11.75H5.75M7.75 11.75H9.75M11.75 11.75H13.75M0.75 3.75H16.75V16.75H0.75V3.75Z",
        color = 0xFF7B5EA7,
        strokeWidth = 1.5f,
        translationX = 0f,
        translationY = 0f,
        lineJoin = StrokeJoin.Round,
        viewport = 17.5f,
    ).also { time = it }

private var card: ImageVector? = null
val AppIcons.Card: ImageVector
    get() = card ?: strokeIcon(
        name = "IcCard",
        pathData = "M0.75 4.75H16.75M2.75 8.75H5.75M7.75 8.75H9.75M0.75 0.75H16.75V11.75H0.75V0.75Z",
        color = 0xFF7B5EA7,
        strokeWidth = 1.5f,
        translationX = 0f,
        // Card path is 11 tall in a 17.5 box → offset to centre it vertically.
        translationY = 2.5f,
        lineJoin = StrokeJoin.Round,
        viewport = 17.5f,
    ).also { card = it }
