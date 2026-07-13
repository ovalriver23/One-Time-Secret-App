package com.example.secretoncegood

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.secretoncegood.ui.theme.SecretOnceGOODTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SecretOnceGOODTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    LoginScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun LoginScreen(modifier: Modifier = Modifier) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberSession by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Not logged in") }

    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1D4D4F),
                        Color(0xFF6AB7A8),
                        Color(0xFF253B5B)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        BackgroundStars()

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            shape = RoundedCornerShape(0.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF7F8F7)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                MountainHeader()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 36.dp, vertical = 28.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Login",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color(0xFF182927),
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    GreenLoginField(
                        value = username,
                        onValueChange = { username = it },
                        placeholder = "Username"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    GreenLoginField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = "Password",
                        isPassword = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = rememberSession,
                            onCheckedChange = { rememberSession = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Color(0xFF257D72),
                                uncheckedColor = Color(0xFF257D72)
                            )
                        )

                        Text(
                            text = "remember session",
                            color = Color(0xFF294440),
                            style = MaterialTheme.typography.bodySmall
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        TextButton(onClick = {}) {
                            Text(
                                text = "secure mode",
                                color = Color(0xFF257D72),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            status = "Logging in..."

                            CoroutineScope(Dispatchers.IO).launch {
                                val result = loginAndStoreSecurely(
                                    context = context,
                                    username = username,
                                    password = password,
                                    rememberSession = rememberSession
                                )

                                withContext(Dispatchers.Main) {
                                    status = result
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF257D72),
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Login",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "GOOD: encrypted token storage",
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        color = Color(0xFF294440),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = status,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        color = Color(0xFF257D72),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun GreenLoginField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPassword: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                color = Color.White.copy(alpha = 0.9f)
            )
        },
        singleLine = true,
        visualTransformation = if (isPassword) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        keyboardOptions = if (isPassword) {
            KeyboardOptions(keyboardType = KeyboardType.Password)
        } else {
            KeyboardOptions.Default
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(28.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color(0xFF59B7A6),
            unfocusedContainerColor = Color(0xFF59B7A6),
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            cursorColor = Color.White,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        )
    )
}

fun loginAndStoreSecurely(
    context: Context,
    username: String,
    password: String,
    rememberSession: Boolean
): String {
    return try {
        val client = OkHttpClient()

        val json = JSONObject()
            .put("username", username)
            .put("password", password)
            .toString()

        val body = json.toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url("https://localhost:7286/api/auth/login")
            .post(body)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                return "Login failed: HTTP ${response.code}"
            }

            val responseBody = response.body?.string()
                ?: return "Login failed: empty response"

            val responseJson = JSONObject(responseBody)

            val accessToken = responseJson.getString("accessToken")
            val refreshToken = responseJson.getString("refreshToken")

            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            val securePrefs = EncryptedSharedPreferences.create(
                context,
                "secure_auth_prefs",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )

            securePrefs.edit()
                .putString("username", username)
                .putString("access_token", accessToken)
                .putString("refresh_token", refreshToken)
                .putBoolean("remember_session", rememberSession)
                .apply()

            /*
             * GOOD behavior:
             * Password is intentionally NOT saved.
             */

            "Login success. Tokens stored in EncryptedSharedPreferences. Password was NOT saved."
        }
    } catch (e: Exception) {
        "Error: ${e.message}"
    }
}

@Composable
fun MountainHeader() {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
    ) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF234D5B),
                    Color(0xFF7FD1BF)
                )
            )
        )

        drawCircle(
            color = Color(0xFFB3E8DC),
            radius = 32.dp.toPx(),
            center = Offset(size.width * 0.75f, size.height * 0.28f)
        )

        drawMountain(
            points = listOf(
                Offset(0f, size.height * 0.88f),
                Offset(size.width * 0.18f, size.height * 0.55f),
                Offset(size.width * 0.36f, size.height * 0.88f)
            ),
            color = Color(0xFF1F3448)
        )

        drawMountain(
            points = listOf(
                Offset(size.width * 0.18f, size.height * 0.88f),
                Offset(size.width * 0.45f, size.height * 0.35f),
                Offset(size.width * 0.68f, size.height * 0.88f)
            ),
            color = Color(0xFF2C5463)
        )

        drawMountain(
            points = listOf(
                Offset(size.width * 0.48f, size.height * 0.88f),
                Offset(size.width * 0.74f, size.height * 0.50f),
                Offset(size.width, size.height * 0.88f)
            ),
            color = Color(0xFF1E3C55)
        )

        drawMountain(
            points = listOf(
                Offset(size.width * 0.30f, size.height * 0.88f),
                Offset(size.width * 0.50f, size.height * 0.55f),
                Offset(size.width * 0.72f, size.height * 0.88f)
            ),
            color = Color(0xFF9AE3D5)
        )
    }
}

fun DrawScope.drawMountain(points: List<Offset>, color: Color) {
    val path = Path().apply {
        moveTo(points[0].x, points[0].y)
        lineTo(points[1].x, points[1].y)
        lineTo(points[2].x, points[2].y)
        close()
    }

    drawPath(
        path = path,
        color = color
    )
}

@Composable
fun BackgroundStars() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val starColor = Color.White.copy(alpha = 0.45f)

        drawCircle(starColor, 2.dp.toPx(), Offset(size.width * 0.12f, size.height * 0.18f))
        drawCircle(starColor, 1.5.dp.toPx(), Offset(size.width * 0.28f, size.height * 0.28f))
        drawCircle(starColor, 2.dp.toPx(), Offset(size.width * 0.72f, size.height * 0.16f))
        drawCircle(starColor, 1.5.dp.toPx(), Offset(size.width * 0.84f, size.height * 0.36f))
        drawCircle(starColor, 2.dp.toPx(), Offset(size.width * 0.60f, size.height * 0.72f))

        drawLine(
            color = starColor,
            start = Offset(size.width * 0.82f, size.height * 0.25f),
            end = Offset(size.width * 0.90f, size.height * 0.18f),
            strokeWidth = 2.dp.toPx()
        )

        drawLine(
            color = starColor,
            start = Offset(size.width * 0.18f, size.height * 0.72f),
            end = Offset(size.width * 0.26f, size.height * 0.65f),
            strokeWidth = 2.dp.toPx()
        )
    }
}