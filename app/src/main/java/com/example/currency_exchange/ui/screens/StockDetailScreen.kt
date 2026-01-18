package com.example.currency_exchange.ui.screens

import android.app.DatePickerDialog
import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.act_mobile.model.AggregateResult
import com.example.act_mobile.model.StockDetail
import com.example.act_mobile.network.fetchHistoricalData
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun StockDetailScreen(stock: StockDetail, onClose: () -> Unit) {
    val historicalData = remember { mutableStateListOf<AggregateResult>() }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var startDate by remember { mutableStateOf("2024-10-01") }
    var endDate by remember { mutableStateOf("2024-10-31") }
//    var showStartDatePicker by remember { mutableStateOf(false) }
//    var showEndDatePicker by remember { mutableStateOf(false) }
//    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
//    val firstDayData = historicalData.firstOrNull()
    var selectedPrice by remember { mutableStateOf<Double?>(null) }
    var showBuyDialog by remember { mutableStateOf(false) }
    var showSellDialog by remember { mutableStateOf(false) }
//    var quantity by remember { mutableStateOf(1) }
    val coroutineScope = rememberCoroutineScope()
//    val userId = FirebaseAuth.getInstance().currentUser?.email
    val context = LocalContext.current

    // Fetch stock data when dates are updated
    LaunchedEffect(startDate, endDate) {
        fetchHistoricalData(
            ticker = stock.ticker ?: "",
            from = startDate,
            to = endDate
        ) { data, error ->
            if (data != null) {
                historicalData.clear()
                historicalData.addAll(data)
                errorMessage = null
            } else {
                errorMessage = error
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(getCurrencyDisplayName(stock.ticker), color = Color.Black) },
                backgroundColor = Color.White,
                navigationIcon = {
                    IconButton(onClick = { onClose() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .padding(top = paddingValues.calculateTopPadding(), bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Static icons for currencies
                val iconRes = when (stock.ticker) {
                    "AAPL" -> com.example.act_mobile.R.drawable.icon_zar // Replace with ZAR icon
                    "AMZN" -> com.example.act_mobile.R.drawable.icon_mzn // Replace with MZN icon
                    else -> null
                }

                iconRes?.let {
                    Icon(
                        painter = painterResource(id = it),
                        contentDescription = null,
                        modifier = Modifier
                            .size(48.dp)
                            .padding(end = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(getCurrencyDisplayName(stock.ticker), style = MaterialTheme.typography.h5)
                    Text("Current Price: ${stock.currentPrice} ZAR", style = MaterialTheme.typography.h6)
                    Text("Market Cap: ${stock.marketCap}", style = MaterialTheme.typography.body2)
                }
                Spacer(modifier = Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Button(
                        onClick = { showBuyDialog = true },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF4CAF50)),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Text("Exchange", color = Color.White)
                    }
                    IconButton(onClick = {
                        addToWatchlist(stock)
                    }) {
                        Icon(Icons.Default.Visibility, contentDescription = "Add to Exchange list")
                    }
                }
            }

            // Buy Dialog
            if (showBuyDialog) {
                BuyDialog(
                    currentPrice = stock.currentPrice ?: 0.0,
                    onDismiss = { showBuyDialog = false },
                    onConfirm = { quantity ->
                        coroutineScope.launch {
                            handleBuyTransaction(quantity, stock.currentPrice ?: 0.0, stock, context)
                            showBuyDialog = false
                        }
                    }
                )
            }

            // Sell Dialog
            if (showSellDialog) {
                SellDialog(
                    currentPrice = stock.currentPrice ?: 0.0,
                    onDismiss = { showSellDialog = false },
                    onConfirm = { quantity ->
                        coroutineScope.launch {
                            handleSellTransaction(quantity, stock.currentPrice ?: 0.0, stock)
                            showSellDialog = false
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Historical Data Chart
            if (historicalData.isNotEmpty()) {
                LineChartView(historicalData.mapNotNull { it.closePrice }) { price ->
                    selectedPrice = price
                }
            } else if (errorMessage != null) {
                Text("Error: $errorMessage", color = Color.Red)
            } else {
                Box(modifier = Modifier.fillMaxWidth()) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Historical data details
            Text("Price: ${selectedPrice?.toString() ?: "N/A"}")
        }
    }
}

// Utility function to map tickers to currency names
fun getCurrencyDisplayName(ticker: String?): String {
    return when (ticker) {
        "AAPL" -> "South African Rand"
        "AMZN" -> "Mozambique Metical"
        else -> "Unknown Currency"
    }
}


@Composable
fun ShowDatePickerDialog(initialDate: String, onDateSelected: (String) -> Unit) {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val calendar = Calendar.getInstance().apply {
        time = dateFormat.parse(initialDate) ?: Date()
    }

    DatePickerDialog(
        LocalContext.current,
        { _, year, month, dayOfMonth ->
            val selectedDate = Calendar.getInstance().apply {
                set(year, month, dayOfMonth)
            }
            onDateSelected(dateFormat.format(selectedDate.time))
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).show()
}

@Composable
fun LineChartView(prices: List<Double>, onPriceSelected: (Double?) -> Unit) {
    val context = LocalContext.current
    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
        factory = {
            LineChart(context).apply {
                description = Description().apply { text = "Historical Exchange Price Data" }
                setBackgroundColor(Color.White.toArgb())
                setNoDataText("No historical data available")
                setDrawGridBackground(false)
                axisRight.isEnabled = false

                xAxis.apply {
                    position = XAxis.XAxisPosition.BOTTOM
                    setDrawGridLines(false)
                    textColor = Color.Gray.toArgb()
                    textSize = 12f
                }

                axisLeft.apply {
                    textColor = Color.Gray.toArgb()
                    textSize = 12f
                    setDrawGridLines(true)
                    gridColor = Color.LightGray.toArgb()
                }

                setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
                    override fun onValueSelected(e: Entry?, h: Highlight?) {
                        e?.y?.let { onPriceSelected(it.toDouble()) } // Pass selected price
                    }

                    override fun onNothingSelected() {
                        onPriceSelected(null)
                    }
                })
            }
        },
        update = { chart ->
            val entries = prices.mapIndexed { index, price -> Entry(index.toFloat(), price.toFloat()) }
            val dataSet = LineDataSet(entries, "Price").apply {
                color = Color.Blue.toArgb()
                valueTextColor = Color.Black.toArgb()
                lineWidth = 2f
                setDrawCircles(false)
                setDrawValues(false)
                mode = LineDataSet.Mode.CUBIC_BEZIER
            }
            chart.data = LineData(dataSet)
            chart.invalidate()
        }
    )
}

fun addToWatchlist(stock: StockDetail) {
    val db = FirebaseFirestore.getInstance()
    val userId = FirebaseAuth.getInstance().currentUser?.uid

    if (userId != null) {
        val watchlistRef = db.collection("users").document(userId).collection("watchlist")
        val watchlistData = hashMapOf(
            "ticker" to stock.ticker,
            "name" to stock.name,
            "currentPrice" to stock.currentPrice,
            "primaryExchange" to stock.primaryExchange,
            "branding" to stock.branding?.iconUrl
        )

        watchlistRef.document(stock.ticker ?: "").set(watchlistData)
            .addOnSuccessListener {
                Log.d("Watchlist", "Currency added to watchlist")
            }
            .addOnFailureListener { e ->
                Log.e("Watchlist", "Error adding to watchlist: ${e.message}")
            }
    }
}

@Composable
fun BuyDialog(currentPrice: Double, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    var quantity by remember { mutableStateOf(1) }
    val totalCost = quantity * currentPrice

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text("Exchange Currency") },
        text = {
            Column {
                Text("Current Price: $currentPrice")
                Spacer(modifier = Modifier.height(8.dp))
                Text("Enter Quantity:")
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = quantity.toString(),
                    onValueChange = { newValue ->
                        quantity = newValue.toIntOrNull() ?: 1
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Quantity") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Total Cost: $totalCost")
            }
        },
        confirmButton = {
            Button(onClick = {
                onConfirm(quantity)
            }) {
                Text("Exchange")
            }
        },
        dismissButton = {
            Button(onClick = { onDismiss() }) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun SellDialog(currentPrice: Double, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    var quantity by remember { mutableStateOf(1) }
    val totalEarnings = quantity * currentPrice

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text("Sell Currency") },
        text = {
            Column {
                Text("Current Price: $currentPrice")
                Spacer(modifier = Modifier.height(8.dp))
                Text("Enter Quantity to Exchange:")
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = quantity.toString(),
                    onValueChange = { newValue ->
                        quantity = newValue.toIntOrNull() ?: 1
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Quantity") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Total Earnings: $totalEarnings")
            }
        },
        confirmButton = {
            Button(onClick = {
                onConfirm(quantity)
            }) {
                Text("Exchange (sell)")
            }
        },
        dismissButton = {
            Button(onClick = { onDismiss() }) {
                Text("Cancel")
            }
        }
    )
}

fun handleBuyTransaction(quantity: Int, currentPrice: Double, stock: StockDetail, context: Context) {
    val db = Firebase.firestore
    val totalCost = quantity * currentPrice
    val userId = FirebaseAuth.getInstance().currentUser?.uid

    if (userId == null) {
        Log.e("Transaction", "User ID is null. Cannot proceed with exchange.")
        return
    }

    val userRef = db.collection("users").document(userId)
    val holdingsRef = userRef.collection("holdings")
    val transactionsRef = db.collection("transactions")

    // checks  the number of stocks in the user's portfolio
    holdingsRef.get().addOnSuccessListener { holdingsSnapshot ->
        if (holdingsSnapshot.size() >= 13) {
            // Display a message to the user
            Log.e("Transaction", "Maximum portfolio limit reached. Cannot add more currencies.")
            Toast.makeText(context, "Cannot hold more than 13 currencies in your portfolio.", Toast.LENGTH_LONG).show()
            return@addOnSuccessListener
        }

        // prceedes with transaction if the portfolio limit is not exceeded
        userRef.get().addOnSuccessListener { document ->
            val currentBalance = document.getDouble("balance") ?: 0.0

            if (currentBalance < totalCost) {
                Log.e("Transaction", "Insufficient balance")
                Toast.makeText(context, "Insufficient balance to complete this exchange.", Toast.LENGTH_LONG).show()
                return@addOnSuccessListener
            }

            // minus cost from balance
            userRef.update("balance", FieldValue.increment(-totalCost))
                .addOnSuccessListener {
                    val newHolding = hashMapOf(
                        "ticker" to stock.ticker,
                        "quantity" to quantity,
                        "investedPrice" to currentPrice,
                        "timestamp" to FieldValue.serverTimestamp()
                    )
                    holdingsRef.add(newHolding)
                        .addOnSuccessListener {
                            Log.d("Transaction", "New exchange holding entry added successfully")
                        }
                        .addOnFailureListener { e ->
                            Log.e("Transaction", "Error adding exchange holding entry: ${e.message}")
                        }

                    val transactionData = hashMapOf(
                        "userId" to userId,
                        "ticker" to stock.ticker,
                        "transactionType" to "buy",
                        "quantity" to quantity,
                        "price" to currentPrice,
                        "totalAmount" to totalCost,
                        "timestamp" to FieldValue.serverTimestamp()
                    )
                    transactionsRef.add(transactionData)
                        .addOnSuccessListener {
                            Log.d("Transaction", "Buy exchange saved successfully")
                        }
                        .addOnFailureListener { e ->
                            Log.e("Transaction", "Error saving buy exchnage: ${e.message}")
                        }
                }
                .addOnFailureListener { e ->
                    Log.e("Transaction", "Error updating balance: ${e.message}")
                }
        }.addOnFailureListener { e ->
            Log.e("Transaction", "Error retrieving user document: ${e.message}")
        }
    }.addOnFailureListener { e ->
        Log.e("Transaction", "Error retrieving holdings: ${e.message}")
    }
}

fun handleSellTransaction(quantity: Int, currentPrice: Double, stock: StockDetail) {
    val db = FirebaseFirestore.getInstance()
    val totalEarnings = quantity * currentPrice
    val userId = FirebaseAuth.getInstance().currentUser?.uid

    if (userId == null) {
        Log.e("Transaction", "User ID is null. Cannot proceed with exchange.")
        return
    }

    val userRef = db.collection("users").document(userId)
    val holdingsRef = userRef.collection("holdings").document(stock.ticker ?: "unknown")

    holdingsRef.get().addOnSuccessListener { holdingsSnapshot ->
        val currentHoldings = holdingsSnapshot.getDouble("quantity") ?: 0.0

        if (currentHoldings < quantity) {
            Log.e("Transaction", "Insufficient exchnage holdings: Current Holdings = $currentHoldings, Required = $quantity")
            return@addOnSuccessListener
        }

        if (currentHoldings == quantity.toDouble()) {
            holdingsRef.delete()
        } else {
            holdingsRef.update("quantity", FieldValue.increment(-quantity.toDouble()))
        }

        userRef.update("balance", FieldValue.increment(totalEarnings))
            .addOnSuccessListener {
                val transactionData = hashMapOf(
                    "userId" to userId,
                    "ticker" to stock.ticker,
                    "transactionType" to "sell",
                    "quantity" to quantity,
                    "price" to currentPrice,
                    "totalAmount" to totalEarnings,
                    "timestamp" to FieldValue.serverTimestamp()
                )

                db.collection("transactions").add(transactionData)
                    .addOnSuccessListener {
                        Log.d("Transaction", "Sell exchange saved successfully")
                    }
                    .addOnFailureListener { e ->
                        Log.e("Transaction", "Error saving sell exchange: ${e.message}")
                    }
            }
            .addOnFailureListener { e ->
                Log.e("Transaction", "Error updating balance: ${e.message}")
            }
    }.addOnFailureListener { e ->
        Log.e("Transaction", "Error retrieving exchange holdings: ${e.message}")
    }
}