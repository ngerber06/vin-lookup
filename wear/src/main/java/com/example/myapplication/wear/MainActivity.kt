package com.example.myapplication.wear

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.*
import com.google.android.gms.wearable.Wearable

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VinLookupWearApp(onSendToPhone = { vin -> sendVinToPhone(vin) })
        }
    }

    private fun sendVinToPhone(vin: String) {
        Wearable.getNodeClient(this).connectedNodes
            .addOnSuccessListener { nodes ->
                if (nodes.isEmpty()) {
                    Toast.makeText(this, "No phone connected", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }
                for (node in nodes) {
                    Wearable.getMessageClient(this)
                        .sendMessage(node.id, "/vin_lookup", vin.toByteArray())
                        .addOnSuccessListener {
                            Toast.makeText(this, "Sent to phone!", Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Failed to send", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Could not reach phone", Toast.LENGTH_SHORT).show()
            }
    }
}

@Composable
fun VinLookupWearApp(onSendToPhone: (String) -> Unit) {
    var vin by remember { mutableStateOf("") }
    val context = LocalContext.current

    MaterialTheme {
        ScalingLazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Text(
                    text = "VIN Lookup",
                    style = MaterialTheme.typography.title2,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            item {
                BasicTextField(
                    value = vin,
                    onValueChange = { new ->
                        val filtered = new.replace("*", "").uppercase()
                        if (filtered.length <= 17) vin = filtered
                    },
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center
                    ),
                    cursorBrush = SolidColor(Color.White),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        keyboardType = KeyboardType.Ascii,
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (vin.length == 17) onSendToPhone(vin)
                            else Toast.makeText(context, "VIN must be 17 chars", Toast.LENGTH_SHORT).show()
                        }
                    ),
                    decorationBox = { inner ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF2A2A2A), androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (vin.isEmpty()) {
                                Text(
                                    "Enter VIN…",
                                    color = Color.Gray,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
            }

            item {
                Text(
                    text = "${vin.length}/17",
                    style = MaterialTheme.typography.caption3,
                    color = if (vin.length == 17) Color(0xFF4CAF50) else Color.Gray,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            item {
                Button(
                    onClick = {
                        if (vin.length == 17) onSendToPhone(vin)
                        else Toast.makeText(context, "VIN must be 17 chars", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(0.8f)
                ) {
                    Text("Search on Phone")
                }
            }
        }
    }
}
