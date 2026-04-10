package top.saimao.m2shancalculator

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.saimao.m2shancalculator.ui.theme.M2ShanCalculatorTheme

class MainActivity : ComponentActivity() {

    val ajFont = FontFamily(Font(R.font.aj13))


    val shanToEnglishMap = mapOf(
        '႐' to '0', '႑' to '1', '႒' to '2', '႓' to '3', '႔' to '4',
        '႕' to '5', '႖' to '6', '႗' to '7', '႘' to '8', '႙' to '9'
    )

    val englishToShanMap = shanToEnglishMap.entries.associate { (k, v) -> v to k }

    fun String.toEnglishDigits(): String {
        return this.map { shanToEnglishMap[it] ?: it }.joinToString("")
    }

    // 2. လႅၵ်ႈဢင်းၵိတ်း ပဵၼ် လိၵ်ႈတႆး (တႃႇၼႄ UI)
    fun String.toShanDigits(): String {
        return this.map { englishToShanMap[it] ?: it }.joinToString("")
    }

    fun calculateResult(first: Int, second: Int, operator: String): Int {
        return when (operator) {
            "+" -> first + second
            "-" -> first - second
            "×" -> first * second
            "÷" -> if (second != 0) first / second else 0
            else -> second
        }
    }

    val shanGoldColors = darkColorScheme(
        primary = Color(0xFFFFD700), // Gold
        secondaryContainer = Color(0xFF333333), // Dark Gray for buttons
        onSecondaryContainer = Color.White,
        surface = Color(0xFF121212), // Black background
        onSurface = Color.White
    )

    val museSkyColors = lightColorScheme(
        primary = Color(0xFF00BFFF), // Deep Sky Blue
        secondaryContainer = Color(0xFFE0F7FA),
        surface = Color.White
    )

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()


        setContent {
            App()
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun App() {

        val (isGoldenTheme, setGoldenTheme) = remember { mutableStateOf(true) }
        val colors = if (isGoldenTheme) shanGoldColors else museSkyColors

        MaterialTheme(colorScheme = colors) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                "ၸၢၵ်ႈၼပ်ႉတႆး",
                                fontFamily = ajFont,
                                style = TextStyle(
                                    fontSize = 32.sp
                                )
                            )
                        })
                }
            ) { innerPadding ->
                Column(modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        Text("Enable Golden Theme")
                        Spacer(modifier = Modifier.width(16.dp))
                        Switch(
                            checked = isGoldenTheme,
                            onCheckedChange = { setGoldenTheme(it) })
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        AdaptiveCalculator()
                    }

                }
            }
        }
    }


    @Composable
    fun CalculatorHeader(
        displayText: String,
        contentAlignment: Alignment,
        modifier: Modifier = Modifier
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(12.dp)
                .border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(vertical = 6.dp, horizontal = 12.dp),
            contentAlignment = contentAlignment
        ) {
            Text(
                text = displayText,
                style = MaterialTheme.typography.displayLarge,
                fontFamily = ajFont
            )
        }
    }

    @Composable
    fun AdaptiveCalculator(modifier: Modifier = Modifier) {


        var displayText by remember { mutableStateOf("႐") }
        var firstNumber by remember { mutableStateOf(0) }
        var currentOperator by remember { mutableStateOf("") }
        var shouldResetScreen by remember { mutableStateOf(false) }

        // Logic တွၼ်ႈတႃႇၼဵၵ်းတုမ်ႇ
        val onButtonClick = { symbol: String ->
            when {
                // 1. ပေႃးၼဵၵ်းမၢႆၼပ်ႉ (႐-႙)
                symbol.all { it.isDigit() || it in '႐'..'႙' } -> {
                    if (displayText == "႐" || shouldResetScreen) {
                        displayText = symbol
                        shouldResetScreen = false
                    } else {
                        displayText += symbol
                    }
                }

                // 2. ပေႃးၼဵၵ်းၶိူင်ႈမၢႆ (+, -, ×, ÷)
                symbol in listOf("+", "-", "×", "÷") -> {
                    firstNumber = displayText.toEnglishDigits().toInt()
                    currentOperator = symbol
                    shouldResetScreen = true
                }

                // 3. ပေႃးၼဵၵ်း "="
                symbol == "=" -> {
                    val secondNumber = displayText.toEnglishDigits().toInt()
                    val result = calculateResult(firstNumber, secondNumber, currentOperator)
                    displayText = result.toString().toShanDigits()
                    shouldResetScreen = true
                }

                // 4. ပေႃးၼဵၵ်း "C"
                symbol == "C" -> {
                    displayText = "႐"
                    firstNumber = 0
                    currentOperator = ""
                    shouldResetScreen = false
                }
            }
        }

        val config = LocalConfiguration.current
        val isLandscape = config.orientation == Configuration.ORIENTATION_LANDSCAPE

        if (isLandscape) {
            Row(modifier = modifier) {

                Box(modifier = Modifier.weight(1.5f)) {
                    CalculatorGrid(6, onButtonClick)
                }
                Box(modifier = Modifier.weight(1f)) {
                    CalculatorHeader(
                        displayText,
                        contentAlignment = Alignment.TopStart,
                        modifier = Modifier.fillMaxHeight()
                    )
                }
            }
        } else {
            Column(modifier = modifier.fillMaxSize()) {
                Spacer(modifier = Modifier.weight(1f))
                CalculatorHeader(contentAlignment = Alignment.BottomEnd, displayText = displayText)
                CalculatorGrid(4, onButtonClick)
            }
        }
    }

    @Composable
    fun CalculatorGrid(colNumbers: Int, onButtonClicked: (String) -> Unit) {

        val buttons = listOf(
            "႗", "႘", "႙", "÷", "႔", "႕", "႖", "×", "႑", "႒", "႓", "-", "C", "႐", "=", "+"
        )
        LazyVerticalGrid(
            modifier = Modifier,
            columns = GridCells.Fixed(colNumbers),
            contentPadding = PaddingValues(all = 16.dp),
            content = {
                items(buttons) { button ->
                    var color: Color = MaterialTheme.colorScheme.secondaryContainer
                    if (button in listOf(
                            "÷", "×", "-", "=", "+"
                        )
                    ) {
                        color = MaterialTheme.colorScheme.primary
                    } else if (button == "C") {
                        color = MaterialTheme.colorScheme.errorContainer
                    }
                    CalculatorButton(
                        modifier = Modifier
                            .padding(all = 2.dp)
                            .aspectRatio(1f),
                        label = button,
                        color = color,
                        onClick = {
                            onButtonClicked(button)
                        })
                }
            })
    }


    @Composable
    fun CalculatorButton(
        label: String,
        color: Color = MaterialTheme.colorScheme.secondaryContainer,
        onClick: () -> Unit,
        modifier: Modifier
    ) {

        Surface(
            modifier = modifier
                .aspectRatio(1f)
                .clickable(onClick = onClick),
            border = BorderStroke(width = 2.dp, color = Color.Black),
            color = color,
            shape = RoundedCornerShape(8.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(label, fontSize = 24.sp, fontFamily = ajFont)
            }
        }

    }

}




