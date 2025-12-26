package com.example.calculator

import android.os.Bundle
import androidx.compose.ui.platform.LocalConfiguration
import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.calculator.ui.theme.CalculatorTheme
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculatorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
}
@Composable
fun MainScreen() {
    var state by remember { mutableStateOf(CalculatorState()) }

    fun onAction(action: CalculatorAction) {
        state = calculate(state, action)
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            CalculatorLayout(
                state = state,
                onAction = ::onAction
            )
        }
    }
}
data class CalculatorState(
    val displayValue: String = "0",
    val firstNumber: String = "",
    val currentOperator: String = "",
    val waitingForNewNumber: Boolean = true
)
sealed class CalculatorAction {
    data class Number(val number: String) : CalculatorAction()
    data class Operation(val operation: String) : CalculatorAction()
    object Decimal : CalculatorAction()
    object Equals : CalculatorAction()
    object Clear : CalculatorAction()
    object ClearAll : CalculatorAction()
    object PlusMinus : CalculatorAction()
}
fun calculate(
    state: CalculatorState,
    action: CalculatorAction
): CalculatorState {
    return when (action) {
        is CalculatorAction.Number -> {
            if (state.waitingForNewNumber) {
                state.copy(
                    displayValue = action.number,
                    waitingForNewNumber = false
                )
            } else {
                state.copy(
                    displayValue = state.displayValue + action.number
                )
            }
        }
        is CalculatorAction.Operation -> {
            if (state.firstNumber.isNotEmpty() && !state.waitingForNewNumber) {
                val result = performCalculation(state)
                state.copy(
                    firstNumber = if (result == "Error") "" else result,
                    displayValue = result,
                    currentOperator = action.operation,
                    waitingForNewNumber = true
                )
            } else {
                state.copy(
                    firstNumber = state.displayValue,
                    currentOperator = action.operation,
                    waitingForNewNumber = true
                )
            }
        }
        CalculatorAction.Decimal -> {
            if (state.waitingForNewNumber) {
                state.copy(
                    displayValue = "0.",
                    waitingForNewNumber = false
                )
            } else if (!state.displayValue.contains(".")) {
                state.copy(
                    displayValue = state.displayValue + "."
                )
            } else {
                state
            }
        }
        CalculatorAction.Equals -> {
            if (state.firstNumber.isNotEmpty() && state.currentOperator.isNotEmpty()) {
                val result = performCalculation(state)
                state.copy(
                    displayValue = result,
                    firstNumber = if (result == "Error") "" else "",
                    currentOperator = "",
                    waitingForNewNumber = true
                )
            } else {
                state
            }
        }
        CalculatorAction.Clear -> {
            state.copy(
                displayValue = "0",
                waitingForNewNumber = true
            )
        }
        CalculatorAction.ClearAll -> {
            state.copy(
                displayValue = "0",
                firstNumber = "",
                currentOperator = "",
                waitingForNewNumber = true
            )
        }
        CalculatorAction.PlusMinus -> {
            if (state.displayValue != "0" && state.displayValue != "Error") {
                val currentValue = state.displayValue
                if (currentValue.startsWith("-")) {
                    state.copy(displayValue = currentValue.substring(1))
                } else {
                    state.copy(displayValue = "-$currentValue")
                }
            } else {
                state
            }
        }
    }
}
private fun performCalculation(state: CalculatorState): String {
    val a = state.firstNumber.toDoubleOrNull() ?: 0.0
    val b = state.displayValue.toDoubleOrNull() ?: 0.0

    return try {
        val result = when (state.currentOperator) {
            "+" -> a + b
            "-" -> a - b
            "*" -> a * b
            "/" -> {
                if (b != 0.0) a / b else return "Error"
            }
            else -> b
        }
        if (result.isFinite()) {
            if (result % 1 == 0.0) {
                result.toLong().toString()
            } else {
                "%.10f".format(result).trimEnd('0').trimEnd('.')
            }
        } else {
            "Error"
        }
    } catch (e: Exception) {
        "Error"
    }
}
@Composable
fun CalculatorLayout(
    state: CalculatorState,
    onAction: (CalculatorAction) -> Unit
) {
    val configuration = LocalConfiguration.current // информацию об устройстве
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    if (isLandscape) {
        LandscapeCalculatorLayout(state, onAction)
    } else {
        PortraitCalculatorLayout(state, onAction)
    }
}
@Composable
fun PortraitCalculatorLayout(
    state: CalculatorState,
    onAction: (CalculatorAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Spacer(modifier = Modifier.weight(0.45f))

        Text(
            text = state.displayValue,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.displayLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.7f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Первый ряд: CE, C, /, *
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalcButton("CE", Color.LightGray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.ClearAll) }
                CalcButton("C", Color.LightGray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Clear) }
                CalcButton("/", Color.LightGray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Operation("/")) }
                CalcButton("*", Color.LightGray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Operation("*")) }
            }
            // Второй ряд: 7, 8, 9, -
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalcButton("7", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Number("7")) }
                CalcButton("8", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Number("8")) }
                CalcButton("9", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Number("9")) }
                CalcButton("-", Color.LightGray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Operation("-")) }
            }
            // Третий ряд: 4, 5, 6, +
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalcButton("4", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Number("4")) }
                CalcButton("5", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Number("5")) }
                CalcButton("6", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Number("6")) }
                CalcButton("+", Color.LightGray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Operation("+")) }
            }
            // Четвертый ряд: 1, 2, 3, +-
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalcButton("1", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Number("1")) }
                CalcButton("2", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Number("2")) }
                CalcButton("3", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Number("3")) }
                CalcButton("+/-", Color.LightGray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.PlusMinus)  }
            }
            // Пятый ряд: 0, ., =
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalcButton("0", Color.Gray, modifier = Modifier.weight(2f)) { onAction(CalculatorAction.Number("0")) }
                CalcButton(".", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Decimal)  }
                CalcButton("=", Color.Blue, modifier = Modifier.weight(0.95f)) { onAction(CalculatorAction.Equals) }
            }
        }
    }
}
@Composable
fun LandscapeCalculatorLayout(
    state: CalculatorState,
    onAction: (CalculatorAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = state.displayValue,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.displayLarge,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // Первый ряд: CE, C, /, *
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                CalcButton("CE", Color.LightGray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.ClearAll) }
                CalcButton("C", Color.LightGray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Clear) }
                CalcButton("/", Color.LightGray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Operation("/")) }
                CalcButton("*", Color.LightGray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Operation("*")) }
            }
            // Второй ряд: 7, 8, 9, -
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                CalcButton("7", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Number("7")) }
                CalcButton("8", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Number("8")) }
                CalcButton("9", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Number("9")) }
                CalcButton("-", Color.LightGray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Operation("-")) }
            }
            // Третий ряд: 4, 5, 6, +
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                CalcButton("4", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Number("4")) }
                CalcButton("5", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Number("5")) }
                CalcButton("6", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Number("6")) }
                CalcButton("+", Color.LightGray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Operation("+")) }
            }
            // Четвертый ряд: 1, 2, 3, +-
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                CalcButton("1", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Number("1")) }
                CalcButton("2", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Number("2")) }
                CalcButton("3", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Number("3")) }
                CalcButton("+/-", Color.LightGray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.PlusMinus)  }
            }
            // Пятый ряд: 0, ., =
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                CalcButton("0", Color.Gray, modifier = Modifier.weight(2f)) { onAction(CalculatorAction.Number("0")) }
                CalcButton(".", Color.Gray, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Decimal)  }
                CalcButton("=", Color.Blue, modifier = Modifier.weight(1f)) { onAction(CalculatorAction.Equals) }
            }
        }
    }
}
@Composable
fun CalcButton(
    text: String,
    backgroundColor: Color = Color.Gray,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxHeight()
            .padding(1.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = Color.White
        ),
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
    }
}