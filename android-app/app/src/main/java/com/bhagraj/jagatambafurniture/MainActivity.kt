package com.bhagraj.jagatambafurniture

import android.content.Intent
import android.net.Uri
import.os.Bundle
import.webkit.WebResourceRequest
import.webkit.WebView
import.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.WhatsApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private val Pine = Color(0xFF18372B)
private val Gold = Color(0xFFB58A57)
private val Cream = Color(0xFFF5F0E6)
private const val SITE = "https://bhagrajpunar-ui.github.io/jagatamba-barmeri-furniture/"
private const val PHONE = "+917412879253"
private const val MAP = "https://maps.app.goo.gl/L47s27rSbANZ1v2u8?g_st=ac"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Pine, secondary = Gold, background = Cream)) {
                FurnitureApp(
                    openExternal = { url ->
                        runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                    }
                )
            }
        }
    }
}

@Composable
private fun FurnitureApp(openExternal: (String) -> Unit) {
    var tab by remember { mutableStateOf("home") }
    Scaffold(
        containerColor = Cream,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(selected = tab == "home", onClick = { tab = "home" }, icon = { Icon(Icons.Default.ShoppingBag, null) }, label = { Text("होम") })
                NavigationBarItem(selected = tab == "catalogue", onClick = { tab = "catalogue" }, icon = { Icon(Icons.Default.ShoppingBag, null) }, label = { Text("कलेक्शन") })
                NavigationBarItem(selected = tab == "contact", onClick = { tab = "contact" }, icon = { Icon(Icons.Default.Call, null) }, label = { Text("संपर्क") })
            }
        }
    ) { padding ->
        when (tab) {
            "catalogue" -> CatalogueScreen(Modifier.padding(padding))
            "contact" -> ContactScreen(Modifier.padding(padding), openExternal)
            else -> HomeScreen(Modifier.padding(padding), onCatalogue = { tab = "catalogue" }, onContact = { tab = "contact" }, openExternal = openExternal)
        }
    }
}

@Composable
private fun HomeScreen(
    modifier: Modifier = Modifier,
    onCatalogue: () -> Unit,
    onContact: () -> Unit,
    openExternal: (String) -> Unit
) {
    Column(modifier.fillMaxSize().background(Cream).padding(22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("JAGATAMBA  •  JODHPUR", color = Gold, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Text("जगदम्बा बाड़मेरी\nफर्नीचर", color = Pine, fontSize = 32.sp, lineHeight = 39.sp, fontWeight = FontWeight.Bold)
        Text("खूबसूरत लकड़ी, बारीक कारीगरी और आपके घर के लिए खास डिजाइन।", color = Color(0xFF687168), fontSize = 15.sp, lineHeight = 24.sp)
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Pine)) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("हर घर की अपनी कहानी", color = Color(0xFFE8D7BB), fontSize = 13.sp)
                Text("आपके घर के लिए\nकुछ खास चुनें।", color = Color.White, fontSize = 27.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold)
                Button(onClick = onCatalogue, colors = ButtonDefaults.buttonColors(containerColor = Gold), shape = RoundedCornerShape(8.dp)) {
                    Text("फर्नीचर कलेक्शन देखें", color = Pine, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text("हमारी सेवाएँ", color = Pine, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickCard("कलेक्शन", "फर्नीचर देखें", Modifier.weight(1f), onCatalogue)
            QuickCard("संपर्क", "हमसे बात करें", Modifier.weight(1f), onContact)
        }
        OutlinedButton(onClick = { openExternal("https://wa.me/$PHONE?text=Namaste%2C%20mujhe%20furniture%20ki%20jankari%20chahiye") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(9.dp)) {
            Text("WhatsApp पर पूछें", color = Pine, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.weight(1f))
        Text("जोधपुर, राजस्थान  •  Web Designed By BHAGRAJ", color = Color(0xFF777B70), fontSize = 11.sp)
    }
}

@Composable
private fun QuickCard(title: String, subtitle: String, modifier: Modifier, action: () -> Unit) {
    Card(modifier.clickable(onClick = action), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = Pine, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(subtitle, color = Color(0xFF777B70), fontSize = 12.sp)
        }
    }
}

@Composable
private fun CatalogueScreen(modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        val uri = request.url
                        return if (uri.scheme == "http" || uri.scheme == "https") {
                            val host = uri.host.orEmpty()
                            if (host.contains("github.io")) false else {
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                                true
                            }
                        } else {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                            true
                        }
                    }
                }
                loadUrl(SITE + "#products")
            }
        }
    )
}

@Composable
private fun ContactScreen(modifier: Modifier = Modifier, openExternal: (String) -> Unit) {
    Column(modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("हमसे संपर्क करें", color = Pine, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("कीमत, उपलब्धता और ऑर्डर की जानकारी के लिए संपर्क करें।", color = Color(0xFF687168))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("बाबूलाल जी  •  9829231227", color = Pine, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { openExternal("tel:+919829231227") })
                Divider()
                Text("भगराज जी  •  7412879253", color = Pine, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { openExternal("tel:$PHONE") })
            }
        }
        Button(onClick = { openExternal("https://wa.me/$PHONE") }, modifier = Modifier.fillMaxWidth()) { Text("WhatsApp पर संपर्क करें") }
        OutlinedButton(onClick = { openExternal(MAP) }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.LocationOn, null); Spacer(Modifier.width(8.dp)); Text("दुकान की लोकेशन")
        }
    }
}
