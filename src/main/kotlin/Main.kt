package org.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.fazecast.jSerialComm.SerialPort
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import kotlinx.coroutines.withContext
import java.io.IOException

@Composable
fun ArduinoWriteApp() {
    var isConnected by remember { mutableStateOf(false) }
    var port by remember { mutableStateOf<SerialPort?>(null) }
    var textFieldState by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TextField(
            value = textFieldState,
            onValueChange = { textFieldState = it },
        )
        Button(onClick = {
            if (!isConnected) {
                connectToPort(
                    baudRate = 9600,
                    portName = textFieldState,
                ).also { (it, bool) ->
                    isConnected = bool
                    port = it
                    textFieldState = ""
                }
            }
        }) {
            Text("Connect")
        }
        Text(port?.systemPortName ?: "No Port")
        Spacer(Modifier.height(20.dp))
        Button(onClick = {
            port?.outputStream?.write(1)
        }) {
            port?.let {
                Text("Turn On Led")
            }
        }
        Button(onClick = {
            port?.outputStream?.write(0)

        }) {
            port?.let {
                Text("Turn Off Led")
            }
        }
    }
}

@Composable
fun ArduinoReadApp() {
    var isConnected by remember { mutableStateOf(false) }
    var port by remember { mutableStateOf<SerialPort?>(null) }
    var textFieldState by remember { mutableStateOf("/dev/ttyACM0") }
    var potState: Int? by remember { mutableStateOf(null) }

    LaunchedEffect(port) {
        port?.let { p ->
            withContext(Dispatchers.IO) {
                val input = p.inputStream
                val buffer = ByteArray(1)
                while (isActive && p.isOpen) {
                    if (input.available() > 0) {
                        input.read(buffer)
                        val value = buffer[0].toInt()
                        withContext(Dispatchers.Main) {
                            //if (value >){
                            if (value != potState) {
                                potState = value
                            }
                        }
                    }
                }
            }
        }
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TextField(
            value = textFieldState,
            onValueChange = { textFieldState = it },
        )
        Button(onClick = {
            if (!isConnected) {
                connectToPort(
                    baudRate = 9600,
                    portName = textFieldState,
                ).also { (it, bool) ->
                    isConnected = bool
                    port = it
                    textFieldState = ""
                }
            }
        }) {
            Text("Connect")
        }
        Text(port?.systemPortName ?: "No Port")
        Spacer(Modifier.height(20.dp))
        Text("pot state: $potState")
        Spacer(Modifier.height(20.dp))
        Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(
            color = Color(red = 0, green = 255, blue = 255, alpha = potState?.times(2) ?: 255)
        ))
    }
}


//@Composable
//fun ArduinoReadApp() {
//    var isConnected by remember { mutableStateOf(false) }
//    var port by remember { mutableStateOf<SerialPort?>(null) }
//    var portName by remember { mutableStateOf("/dev/ttyACM0") }
//    val receivedData: MutableList<String> = remember { mutableStateListOf() }
//    val isBackgorundCyan = remember { mutableStateOf(false) }
//
//    Column(
//        modifier = Modifier.fillMaxSize().padding(16.dp).background(
//            if (isBackgorundCyan.value) Color.Cyan else Color.White
//        ),
//        horizontalAlignment = Alignment.CenterHorizontally,
//    ) {
//        TextField(
//            value = portName,
//            onValueChange = { portName = it },
//            label = { Text("Enter Port Name (e.g. COM3 or /dev/ttyUSB0)") }
//        )
//        Button(onClick = {
//            if (!isConnected) {
//                connectToPort(portName, 9600).also { (p, connected) ->
//                    isConnected = connected
//                    port?.setComPortTimeouts(SerialPort.TIMEOUT_READ_SEMI_BLOCKING, 0, 0)
//                    port = p
//                    if (connected) {
//                        // Start reading in background
//                        CoroutineScope(Dispatchers.IO).launch {
//                            val input = port?.inputStream ?: return@launch
//                            val buffer = ByteArray(1024)
//                            var lineBuffer = StringBuilder()
//                            while (true) {
//                                try {
//                                    val bytesRead = input.read(buffer)
//                                    if (bytesRead > 0) {
//                                        val data = String(buffer, 0, bytesRead, Charsets.UTF_8)
//                                        lineBuffer.append(data)
//
//                                        val lines = lineBuffer.split("\r\n", "\n")
//                                        if (lines.size > 1) {
//                                            val completeLines = lines.dropLast(1)
//                                            completeLines.forEach { line ->
//                                                withContext(Dispatchers.Swing) {
//                                                    when (line.trim()) {
//                                                        "a" -> isBackgorundCyan.value = true
//                                                        "b" -> isBackgorundCyan.value = false
//                                                        else -> println("received: $line")
//                                                    }
//                                                }
//                                            }
//                                            lineBuffer = StringBuilder(lines.last()) // keep partial line
//                                        }
//                                    }
//                                } catch (e: IOException) {
//                                }
//                            }
//                        }
//                    }
//                }
//            }
//        }) {
//            Text("Connect & Read")
//        }
//        Spacer(Modifier.height(20.dp))
//        Text("Connected to: ${port?.systemPortName ?: "No Port"}")
//        Spacer(Modifier.height(20.dp))
//        Text("Received Data:")
//        Spacer(Modifier.height(8.dp))
//        LazyColumn(
//            modifier = Modifier.fillMaxWidth(),
//            verticalArrangement = Arrangement.Center,
//            horizontalAlignment = Alignment.CenterHorizontally,
//            userScrollEnabled = true,
//        ) {
//            items(receivedData) { datum ->
//                Text(datum)
//            }
//        }
//    }
//}


fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Arduino Controller") {
        MaterialTheme {
            //ArduinoWriteApp()
            ArduinoReadApp()
        }
    }
}

fun connectToPort(portName: String, baudRate: Int): Pair<SerialPort, Boolean> {
    val port = SerialPort.getCommPort(portName)
        .also { it.baudRate = baudRate }
    return Pair(port, port.openPort())
}
