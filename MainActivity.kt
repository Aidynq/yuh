package com.dataterminal.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

private val Bg = Color(0xFF0B1119)
private val Panel = Color(0xFF141E2A)
private val Line = Color(0xFF29394B)
private val Accent = Color(0xFF6EA6D8)
private val Muted = Color(0xFF8FA1B5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val masterKey = MasterKey.Builder(this).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
        val prefs = EncryptedSharedPreferences.create(this, "terminal_settings", masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM)
        setContent { TerminalApp(
            savedUrl = prefs.getString("url", "") ?: "",
            savedKey = prefs.getString("key", "") ?: "",
            saveSettings = { url, key -> prefs.edit().putString("url", url).putString("key", key).apply() }
        ) }
    }
}

@Composable
fun TerminalApp(savedUrl: String, savedKey: String, saveSettings: (String, String) -> Unit) {
    var tab by remember { mutableStateOf("ПОИСК") }
    var query by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf("Телефон") }
    var url by remember { mutableStateOf(savedUrl) }
    var key by remember { mutableStateOf(savedKey) }
    var notice by remember { mutableStateOf("Поиск доступен для собственных данных и источников, на обработку которых есть разрешение.") }
    var history by remember { mutableStateOf(listOf<String>()) }

    MaterialTheme(colorScheme = darkColorScheme(background = Bg, surface = Panel, primary = Accent)) {
        Column(Modifier.fillMaxSize().background(Bg).statusBarsPadding().navigationBarsPadding().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("DATA TERMINAL", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Text("INFORMATION SYSTEM  /  MOBILE", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
                }
                Text("● LOCAL", color = Color(0xFF72C69A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("ПОИСК", "ИСТОРИЯ", "НАСТРОЙКИ").forEach { item ->
                    Box(Modifier.weight(1f).background(if (tab == item) Color(0xFF20364B) else Panel, RoundedCornerShape(8.dp)).clickable { tab = item }.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        Text(item, color = if (tab == item) Color.White else Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            when (tab) {
                "ПОИСК" -> {
                    Label("ПОИСКОВЫЙ ЗАПРОС")
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf("Телефон", "ФИО", "Email", "Домен").forEach { t ->
                            Box(Modifier.background(if (kind == t) Color(0xFF294A68) else Panel, RoundedCornerShape(7.dp)).clickable { kind = t }.padding(horizontal = 10.dp, vertical = 9.dp)) {
                                Text(t, color = if (kind == t) Color.White else Muted, fontSize = 11.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    InputBox(query, { query = it }, "Введите запрос")
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = {
                        if (query.isBlank()) notice = "Введите поисковый запрос."
                        else { history = listOf("$kind · $query") + history; notice = "Демо-режим: подключите разрешённый источник в настройках. Поиск по чужим утечкам не выполняется." }
                    }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF315D83)), shape = RoundedCornerShape(8.dp)) {
                        Text("ВЫПОЛНИТЬ ПОИСК", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                    Spacer(Modifier.height(16.dp))
                    PanelCard {
                        Label("СТАТУС СИСТЕМЫ")
                        Text(notice, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("ИСТОЧНИК", color = Muted, fontSize = 10.sp)
                            Text(if (url.isBlank()) "НЕ НАСТРОЕН" else "АДРЕС СОХРАНЁН", color = Color(0xFFE0B96E), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("ПОДДЕРЖИВАЮТСЯ собственные данные и законно доступные источники.", color = Muted, fontSize = 10.sp)
                }
                "ИСТОРИЯ" -> {
                    Label("ПОСЛЕДНИЕ ЗАПРОСЫ")
                    if (history.isEmpty()) Text("История пока пуста.", color = Muted, fontSize = 13.sp)
                    history.forEach { PanelCard { Text(it, color = Color.White, fontSize = 13.sp) } }
                }
                else -> {
                    Label("ПОДКЛЮЧЕНИЕ ИСТОЧНИКА ДАННЫХ")
                    PanelCard {
                        Text("API URL", color = Muted, fontSize = 11.sp)
                        InputBox(url, { url = it }, "https://api.example.com")
                        Spacer(Modifier.height(12.dp))
                        Text("API KEY", color = Muted, fontSize = 11.sp)
                        BasicTextField(value = key, onValueChange = { key = it }, visualTransformation = PasswordVisualTransformation(), singleLine = true,
                            modifier = Modifier.fillMaxWidth().background(Color(0xFF0B141E), RoundedCornerShape(7.dp)).padding(13.dp), textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 13.sp), decorationBox = { inner -> if (key.isEmpty()) Text("Ключ API", color = Muted, fontSize = 13.sp); inner() })
                        Spacer(Modifier.height(14.dp))
                        Button(onClick = { saveSettings(url.trim(), key); notice = "Настройки сохранены на устройстве." }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF315D83))) { Text("СОХРАНИТЬ НАСТРОЙКИ") }
                        Text("Ключ хранится в зашифрованном локальном хранилище. Подключайте только API, для которых у вас есть право доступа и обработки данных.", color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            HorizontalDivider(color = Line)
            Spacer(Modifier.height(8.dp))
            Text("DATA TERMINAL  •  UNOFFICIAL OSINT WORKSPACE  •  v1.0", color = Muted, fontSize = 9.sp, letterSpacing = .5.sp)
        }
    }
}

@Composable private fun Label(text: String) { Text(text, color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp); Spacer(Modifier.height(9.dp)) }
@Composable private fun InputBox(value: String, onChange: (String) -> Unit, hint: String) {
    BasicTextField(value = value, onValueChange = onChange, singleLine = true, modifier = Modifier.fillMaxWidth().background(Color(0xFF0B141E), RoundedCornerShape(7.dp)).border(1.dp, Line, RoundedCornerShape(7.dp)).padding(13.dp), textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 13.sp), decorationBox = { inner -> if (value.isEmpty()) Text(hint, color = Muted, fontSize = 13.sp); inner() })
}
@Composable private fun PanelCard(content: @Composable ColumnScope.() -> Unit) { Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(10.dp)).border(1.dp, Line, RoundedCornerShape(10.dp)).padding(14.dp), content = content) }
