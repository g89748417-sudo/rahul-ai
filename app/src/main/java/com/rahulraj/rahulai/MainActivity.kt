package com.rahulraj.rahulai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private val Bg = Color(0xFF0B1020)
private val Panel = Color(0xFF151D31)
private val Panel2 = Color(0xFF1C2740)
private val Accent = Color(0xFF8B7CFF)
private val MainText = Color(0xFFF4F6FF)
private val Muted = Color(0xFF9AA6C2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val vault = KeyVault(this)
        setContent { RahulAiApp(vault) }
    }
}

data class ChatMessage(val text: String, val fromUser: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RahulAiApp(vault: KeyVault) {
    var provider by remember { mutableStateOf(vault.get("provider") ?: "Gemini") }
    var draft by remember { mutableStateOf("") }
    var openSettings by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var selectedFeature by remember { mutableStateOf<String?>(null) }
    var messages by remember { mutableStateOf(listOf<ChatMessage>()) }
    val scope = rememberCoroutineScope()

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent, background = Bg, surface = Panel,
            onBackground = MainText, onSurface = MainText
        )
    ) {
        Scaffold(
            containerColor = Bg,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Rahul AI", fontWeight = FontWeight.Bold, color = MainText)
                            Text("Your personal AI assistant", fontSize = 11.sp, color = Muted)
                        }
                    },
                    actions = {
                        TextButton(onClick = { messages = emptyList(); error = null }) {
                            Icon(Icons.Default.Add, null, tint = MainText)
                            Spacer(Modifier.width(4.dp))
                            Text("New", color = MainText)
                        }
                        IconButton(onClick = { openSettings = true }) {
                            Icon(Icons.Default.Settings, "API settings", tint = MainText)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Bg)
                )
            },
            bottomBar = {
                Column(
                    Modifier.fillMaxWidth().background(Bg).padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProviderChip("Gemini", provider == "Gemini") { provider = "Gemini"; vault.put("provider", provider) }
                        Spacer(Modifier.width(8.dp))
                        ProviderChip("ChatGPT", provider == "ChatGPT") { provider = "ChatGPT"; vault.put("provider", provider) }
                        Spacer(Modifier.weight(1f))
                        Text("API mode", color = Muted, fontSize = 11.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(24.dp)).padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicTextField(
                            value = draft, onValueChange = { draft = it },
                            modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 10.dp),
                            textStyle = androidx.compose.ui.text.TextStyle(color = MainText, fontSize = 15.sp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            decorationBox = { inner ->
                                if (draft.isEmpty()) Text("Message Rahul AI...", color = Muted, fontSize = 15.sp)
                                inner()
                            }
                        )
                        IconButton(
                            enabled = draft.isNotBlank() && !busy,
                            onClick = {
                                val prompt = draft.trim()
                                draft = ""
                                messages = messages + ChatMessage(prompt, true)
                                busy = true
                                error = null
                                scope.launch {
                                    try {
                                        val answer = withContext(Dispatchers.IO) {
                                            AiClient.ask(provider, prompt, vault.get(if (provider == "Gemini") "gemini_key" else "openai_key") ?: "")
                                        }
                                        messages = messages + ChatMessage(answer, false)
                                    } catch (e: Exception) {
                                        error = e.message ?: "Something went wrong. Check your API settings and connection."
                                    } finally { busy = false }
                                }
                            },
                            modifier = Modifier.size(44.dp).background(Accent, CircleShape)
                        ) {
                            Icon(Icons.Default.ArrowUpward, "Send", tint = Color.White)
                        }
                    }
                    Text("AI can make mistakes. Check important information.", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 7.dp, start = 8.dp))
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                if (messages.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(28.dp)) {
                            Box(Modifier.size(68.dp).background(Panel2, CircleShape), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.AutoAwesome, null, tint = Accent, modifier = Modifier.size(34.dp))
                            }
                            Spacer(Modifier.height(18.dp))
                            Text("What can I help you with?", color = MainText, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(8.dp))
                            Text("Ask a question, explore an idea, or get something done.", color = Muted, fontSize = 14.sp)
                            Spacer(Modifier.height(22.dp))
                            Text("Choose Gemini or ChatGPT below to get started.", color = Accent, fontSize = 12.sp)
                            Spacer(Modifier.height(26.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FeatureTile("Create image", Icons.Default.Image, Modifier.weight(1f)) { selectedFeature = "Image generation" }
                                FeatureTile("Analyze files", Icons.Default.Description, Modifier.weight(1f)) { selectedFeature = "File upload and analysis" }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FeatureTile("Create video", Icons.Default.Movie, Modifier.weight(1f)) { selectedFeature = "Video generation" }
                                FeatureTile("Voice chat", Icons.Default.Mic, Modifier.weight(1f)) { selectedFeature = "Voice conversations" }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(messages) { msg -> MessageBubble(msg) }
                        if (busy) item {
                            Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Accent, strokeWidth = 2.dp)
                                Spacer(Modifier.width(10.dp))
                                Text("$provider is thinking...", color = Muted, fontSize = 13.sp)
                            }
                        }
                        if (error != null) item {
                            Text(error!!, color = Color(0xFFFF9292), fontSize = 12.sp, modifier = Modifier.padding(8.dp))
                        }
                    }
                }
            }
        }
        if (openSettings) {
            SettingsDialog(vault, onClose = { openSettings = false })
        }
        selectedFeature?.let { feature ->
            AlertDialog(
                onDismissRequest = { selectedFeature = null },
                containerColor = Panel,
                title = { Text(feature, color = MainText, fontWeight = FontWeight.Bold) },
                text = { Text("This module is part of the Rahul AI roadmap. The next development stages will connect it to a supported provider and add its full workflow.", color = Muted) },
                confirmButton = { TextButton(onClick = { selectedFeature = null }) { Text("Got it", color = Accent) } }
            )
        }
    }
}

@Composable
fun ProviderChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (selected) Accent.copy(alpha = .22f) else Panel,
        shape = RoundedCornerShape(18.dp),
        border = if (selected) androidx.compose.foundation.BorderStroke(1.dp, Accent) else null
    ) {
        Text(label, color = if (selected) Color.White else Muted, fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp))
    }
}

@Composable
fun FeatureTile(label: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(76.dp),
        color = Panel,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF293550))
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = Accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, color = MainText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun MessageBubble(message: ChatMessage) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start) {
        Column(
            Modifier.widthIn(max = 310.dp)
                .background(if (message.fromUser) Color(0xFF34305C) else Panel, RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            Text(if (message.fromUser) "YOU" else "RAHUL AI", color = if (message.fromUser) Color(0xFFC9C3FF) else Accent,
                fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(message.text, color = MainText, fontSize = 14.sp, lineHeight = 21.sp)
        }
    }
}

@Composable
fun SettingsDialog(vault: KeyVault, onClose: () -> Unit) {
    var gemini by remember { mutableStateOf(vault.get("gemini_key") ?: "") }
    var openai by remember { mutableStateOf(vault.get("openai_key") ?: "") }
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Panel,
        title = { Text("API settings", color = MainText, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Gemini API key", color = Muted, fontSize = 12.sp)
                OutlinedTextField(value = gemini, onValueChange = { gemini = it }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(), placeholder = { Text("Paste Gemini key") })
                Text("OpenAI API key", color = Muted, fontSize = 12.sp)
                OutlinedTextField(value = openai, onValueChange = { openai = it }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(), placeholder = { Text("Paste OpenAI key") })
                Text("Keys are encrypted on this device for this prototype. Direct mobile API calls are not suitable for a public release; use a server proxy for production.", color = Muted, fontSize = 11.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                vault.put("gemini_key", gemini.trim())
                vault.put("openai_key", openai.trim())
                onClose()
            }) { Text("Save", color = Accent) }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("Cancel", color = Muted) } }
    )
}

private object AiClient {
    private val client = OkHttpClient.Builder()
        .callTimeout(90, TimeUnit.SECONDS)
        .build()
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    fun ask(provider: String, prompt: String, key: String): String {
        require(key.isNotBlank()) { "Add your $provider API key in Settings first." }
        return if (provider == "Gemini") askGemini(prompt, key) else askOpenAi(prompt, key)
    }

    private fun askGemini(prompt: String, key: String): String {
        val body = JSONObject().put("contents", JSONArray().put(
            JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))
        )).toString().toRequestBody(jsonType)
        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent")
            .addHeader("x-goog-api-key", key)
            .post(body).build()
        client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) throw Exception("Gemini error ${response.code}: ${extractError(raw)}")
            val root = JSONObject(raw)
            return root.optJSONArray("candidates")?.optJSONObject(0)
                ?.optJSONObject("content")?.optJSONArray("parts")?.optJSONObject(0)
                ?.optString("text").orEmpty().ifBlank { "Gemini returned an empty response." }
        }
    }

    private fun askOpenAi(prompt: String, key: String): String {
        val body = JSONObject().put("model", "gpt-4.1-mini")
            .put("input", prompt).toString().toRequestBody(jsonType)
        val request = Request.Builder()
            .url("https://api.openai.com/v1/responses")
            .addHeader("Authorization", "Bearer $key")
            .post(body).build()
        client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) throw Exception("OpenAI error ${response.code}: ${extractError(raw)}")
            val root = JSONObject(raw)
            val output = root.optJSONArray("output") ?: JSONArray()
            val texts = mutableListOf<String>()
            for (i in 0 until output.length()) {
                val content = output.optJSONObject(i)?.optJSONArray("content") ?: continue
                for (j in 0 until content.length()) {
                    val item = content.optJSONObject(j) ?: continue
                    if (item.optString("type") == "output_text") texts.add(item.optString("text"))
                }
            }
            return texts.joinToString("\n").ifBlank { "OpenAI returned an empty response." }
        }
    }

    private fun extractError(raw: String): String = try {
        JSONObject(raw).optJSONObject("error")?.optString("message") ?: raw.take(240)
    } catch (_: Exception) { raw.take(240) }
}

/** AES/GCM encrypted SharedPreferences values, with the key held in Android Keystore. */
class KeyVault(context: android.content.Context) {
    private val prefs = context.getSharedPreferences("rahul_ai_secure", android.content.Context.MODE_PRIVATE)
    private val alias = "rahul_ai_vault_key"

    fun put(name: String, value: String) {
        try {
            val cipher = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, getKey())
            val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
            val iv = android.util.Base64.encodeToString(cipher.iv, android.util.Base64.NO_WRAP)
            val data = android.util.Base64.encodeToString(encrypted, android.util.Base64.NO_WRAP)
            prefs.edit().putString(name, "$iv:$data").apply()
        } catch (e: Exception) { throw IllegalStateException("Could not securely save setting.", e) }
    }

    fun get(name: String): String? {
        val stored = prefs.getString(name, null) ?: return null
        return try {
            val pieces = stored.split(":")
            val iv = android.util.Base64.decode(pieces[0], android.util.Base64.NO_WRAP)
            val data = android.util.Base64.decode(pieces[1], android.util.Base64.NO_WRAP)
            val cipher = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(javax.crypto.Cipher.DECRYPT_MODE, getKey(), javax.crypto.spec.GCMParameterSpec(128, iv))
            String(cipher.doFinal(data), Charsets.UTF_8)
        } catch (_: Exception) { null }
    }

    private fun getKey(): java.security.Key {
        val ks = java.security.KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = ks.getKey(alias, null)
        if (existing != null) return existing
        val generator = javax.crypto.KeyGenerator.getInstance("AES", "AndroidKeyStore")
        val spec = android.security.keystore.KeyGenParameterSpec.Builder(
            alias,
            android.security.keystore.KeyProperties.PURPOSE_ENCRYPT or android.security.keystore.KeyProperties.PURPOSE_DECRYPT
        ).setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true).build()
        generator.init(spec)
        return generator.generateKey()
    }
}
