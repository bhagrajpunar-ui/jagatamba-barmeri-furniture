package com.jagatambafurniture.barmeri

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

private val Pine = Color(0xFF18372B)
private val Gold = Color(0xFFB58A57)
private val Cream = Color(0xFFF5F0E6)
private const val PHONE = "+917412879253"
private const val MAP = "https://maps.app.goo.gl/L47s27rSbANZ1v2u8?g_st=ac"

data class FurnitureProduct(
    val id: String = "",
    val name: String = "",
    val category: String = "",
    val imageUrl: String = "",
    val description: String = ""
)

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
    val context = androidx.compose.ui.platform.LocalContext.current
    val firebaseReady = remember { FirebaseApp.getApps(context).isNotEmpty() }
    val auth = remember(firebaseReady) { if (firebaseReady) FirebaseAuth.getInstance() else null }
    var user by remember { mutableStateOf(auth?.currentUser) }
    var tab by remember { mutableStateOf("home") }
    var isAdmin by remember { mutableStateOf(false) }

    LaunchedEffect(auth) {
        auth?.addAuthStateListener { user = it.currentUser }
    }
    LaunchedEffect(user?.uid) {
        isAdmin = false
        if (user != null && firebaseReady) {
            FirebaseFirestore.getInstance().collection("admins").document(user!!.uid).get()
                .addOnSuccessListener { isAdmin = it.exists() }
        }
    }

    if (!firebaseReady || auth == null) {
        FirebaseSetupScreen()
        return
    }
    if (user == null) {
        AuthScreen(auth)
        return
    }

    Scaffold(
        containerColor = Cream,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(selected = tab == "home", onClick = { tab = "home" }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("होम") })
                NavigationBarItem(selected = tab == "catalogue", onClick = { tab = "catalogue" }, icon = { Icon(Icons.Default.ShoppingBag, null) }, label = { Text("कलेक्शन") })
                NavigationBarItem(selected = tab == "contact", onClick = { tab = "contact" }, icon = { Icon(Icons.Default.Call, null) }, label = { Text("संपर्क") })
                if (isAdmin) NavigationBarItem(selected = tab == "admin", onClick = { tab = "admin" }, icon = { Icon(Icons.Default.Person, null) }, label = { Text("Admin") })
            }
        }
    ) { padding ->
        when (tab) {
            "catalogue" -> CatalogueScreen(Modifier.padding(padding), openExternal)
            "contact" -> ContactScreen(Modifier.padding(padding), openExternal)
            "admin" -> if (isAdmin) AdminScreen(Modifier.padding(padding)) else HomeScreen(Modifier.padding(padding), { tab = "catalogue" }, { tab = "contact" }, openExternal)
            else -> HomeScreen(Modifier.padding(padding), { tab = "catalogue" }, { tab = "contact" }, openExternal)
        }
    }
}

@Composable
private fun FirebaseSetupScreen() {
    Column(Modifier.fillMaxSize().background(Cream).padding(26.dp), verticalArrangement = Arrangement.Center) {
        Text("JAGATAMBA", color = Gold, fontSize = 13.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
        Text("जगदम्बा बाड़मेरी फर्नीचर", color = Pine, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Text("Firebase सेटअप बाकी है। इस ऐप में Login और Admin Panel चालू करने के लिए Firebase Console से google-services.json फाइल Android प्रोजेक्ट के app फोल्डर में जोड़नी होगी।", color = Color(0xFF58645B), lineHeight = 25.sp)
    }
}

@Composable
private fun AuthScreen(auth: FirebaseAuth) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var createAccount by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(Cream).padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("JAGATAMBA  •  JODHPUR", color = Gold, letterSpacing = 2.sp, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text("आपका स्वागत है", color = Pine, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("आगे बढ़ने के लिए अपने अकाउंट में लॉगिन करें।", color = Color(0xFF687168))
        Spacer(Modifier.height(22.dp))
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(password, { password = it }, label = { Text("Password") }, singleLine = true, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation())
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = {
                if (email.isBlank() || password.length < 6) { message = "सही Email और कम से कम 6 अक्षर का Password डालें।" }
                else {
                    busy = true; message = ""
                    val task = if (createAccount) auth.createUserWithEmailAndPassword(email.trim(), password) else auth.signInWithEmailAndPassword(email.trim(), password)
                    task.addOnCompleteListener { busy = false; message = it.exception?.localizedMessage ?: if (createAccount) "अकाउंट बन गया।" else "लॉगिन सफल।" }
                }
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Pine)
        ) { Text(if (busy) "कृपया प्रतीक्षा करें…" else if (createAccount) "नया अकाउंट बनाएँ" else "लॉगिन करें") }
        TextButton(onClick = { createAccount = !createAccount; message = "" }) {
            Text(if (createAccount) "पहले से अकाउंट है? लॉगिन करें" else "नया अकाउंट बनाएँ", color = Pine)
        }
        if (message.isNotBlank()) Text(message, color = Pine, fontSize = 12.sp)
        Text("Admin access केवल अधिकृत Firebase Admin UID को मिलेगा।", color = Color.Gray, fontSize = 11.sp)
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier, onCatalogue: () -> Unit, onContact: () -> Unit, openExternal: (String) -> Unit) {
    Column(modifier.fillMaxSize().background(Cream).padding(22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("JAGATAMBA  •  JODHPUR", color = Gold, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Text("जगदम्बा बाड़मेरी\nफर्नीचर", color = Pine, fontSize = 32.sp, lineHeight = 39.sp, fontWeight = FontWeight.Bold)
        Text("खूबसूरत लकड़ी, बारीक कारीगरी और आपके घर के लिए खास डिजाइन।", color = Color(0xFF687168), fontSize = 15.sp, lineHeight = 24.sp)
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Pine)) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("हर घर की अपनी कहानी", color = Color(0xFFE8D7BB), fontSize = 13.sp)
                Text("आपके घर के लिए\nकुछ खास चुनें।", color = Color.White, fontSize = 27.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold)
                Button(onClick = onCatalogue, colors = ButtonDefaults.buttonColors(containerColor = Gold), shape = RoundedCornerShape(8.dp)) { Text("फर्नीचर कलेक्शन देखें", color = Pine, fontWeight = FontWeight.Bold) }
            }
        }
        Text("हमारी सेवाएँ", color = Pine, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickCard("कलेक्शन", "फर्नीचर देखें", Modifier.weight(1f), onCatalogue)
            QuickCard("संपर्क", "हमसे बात करें", Modifier.weight(1f), onContact)
        }
        OutlinedButton(onClick = { openExternal("https://wa.me/$PHONE?text=Namaste%2C%20mujhe%20furniture%20ki%20jankari%20chahiye") }, modifier = Modifier.fillMaxWidth()) { Text("WhatsApp पर पूछें", color = Pine, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.weight(1f))
        Text("जोधपुर, राजस्थान  •  App by BHAGRAJ", color = Color(0xFF777B70), fontSize = 11.sp)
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
private fun CatalogueScreen(modifier: Modifier = Modifier, openExternal: (String) -> Unit) {
    var products by remember { mutableStateOf<List<FurnitureProduct>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        FirebaseFirestore.getInstance().collection("products").get()
            .addOnSuccessListener { snapshot ->
                products = snapshot.documents.map { d ->
                    FurnitureProduct(d.id, d.get("name")?.toString() ?: "", d.get("category")?.toString() ?: "", d.get("imageUrl")?.toString() ?: "", d.get("description")?.toString() ?: "")
                }
                loading = false
            }.addOnFailureListener { error = it.localizedMessage ?: "Products लोड नहीं हुए"; loading = false }
    }
    Column(modifier.fillMaxSize().padding(18.dp)) {
        Text("हमारा कलेक्शन", color = Pine, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("अपने घर के लिए पसंदीदा फर्नीचर चुनें।", color = Color.Gray)
        Spacer(Modifier.height(12.dp))
        if (loading) CircularProgressIndicator(color = Gold)
        else if (products.isEmpty()) Text(if (error.isNotBlank()) error else "अभी प्रोडक्ट नहीं जोड़े गए हैं।", color = Color.Gray)
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(products) { product ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                    Column {
                        if (product.imageUrl.isNotBlank()) {
                            AsyncImage(
                                model = product.imageUrl,
                                contentDescription = product.name,
                                modifier = Modifier.fillMaxWidth().height(210.dp).background(Color(0xFFE9E3D8)),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(Modifier.fillMaxWidth().height(150.dp).background(Color(0xFFE9E3D8)), contentAlignment = androidx.compose.ui.Alignment.Center) {
                                Text("फोटो उपलब्ध नहीं", color = Color.Gray, fontSize = 13.sp)
                            }
                        }
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text(product.category.uppercase(), color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(product.name, color = Pine, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            if (product.description.isNotBlank()) Text(product.description, color = Color.Gray)
                            Button(onClick = { openExternal("https://wa.me/$PHONE?text=" + Uri.encode("नमस्ते, मुझे ${product.name} की कीमत और जानकारी चाहिए।")) }, colors = ButtonDefaults.buttonColors(containerColor = Pine)) { Text("कीमत WhatsApp पर पूछें") }
                            OutlinedButton(onClick = { openExternal("tel:$PHONE") }) { Text("कॉल करके कीमत पूछें", color = Pine) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminScreen(modifier: Modifier = Modifier) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Sofa") }
    var imageUrl by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    Column(modifier.fillMaxSize().padding(20.dp)) {
        Text("Admin Panel", color = Pine, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("नया फर्नीचर प्रोडक्ट जोड़ें", color = Color.Gray)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(name, { name = it }, label = { Text("Product Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(category, { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(imageUrl, { imageUrl = it }, label = { Text("Image URL") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(description, { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        Button(onClick = {
            if (name.isBlank()) message = "Product Name जरूरी है।"
            else {
                val data = mapOf("name" to name.trim(), "category" to category.trim(), "imageUrl" to imageUrl.trim(), "description" to description.trim(), "createdAt" to System.currentTimeMillis())
                FirebaseFirestore.getInstance().collection("products").add(data)
                    .addOnSuccessListener { message = "प्रोडक्ट सेव हो गया।"; name = ""; imageUrl = ""; description = "" }
                    .addOnFailureListener { message = it.localizedMessage ?: "सेव नहीं हुआ।" }
            }
        }, colors = ButtonDefaults.buttonColors(containerColor = Pine), modifier = Modifier.fillMaxWidth()) { Text("प्रोडक्ट सेव करें") }
        if (message.isNotBlank()) Text(message, color = Pine)
    }
}

@Composable
private fun ContactScreen(modifier: Modifier = Modifier, openExternal: (String) -> Unit) {
    Column(modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("हमसे संपर्क करें", color = Pine, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("कीमत, उपलब्धता और ऑर्डर की जानकारी के लिए संपर्क करें।", color = Color(0xFF687168))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("बाबूलाल जी  •  9829231227", color = Pine, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { openExternal("tel:+919829231227") })
                HorizontalDivider()
                Text("भगराज जी  •  7412879253", color = Pine, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { openExternal("tel:$PHONE") })
            }
        }
        Button(onClick = { openExternal("https://wa.me/$PHONE") }, modifier = Modifier.fillMaxWidth()) { Text("WhatsApp पर संपर्क करें") }
        OutlinedButton(onClick = { openExternal(MAP) }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.LocationOn, null); Spacer(Modifier.width(8.dp)); Text("दुकान की लोकेशन") }
    }
}
