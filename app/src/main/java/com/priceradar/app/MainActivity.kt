package com.priceradar.app

import android.os.Bundle
import android.widget.Toast
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private val Navy = Color(0xFF101B36)
private val Blue = Color(0xFF4169F5)
private val PaleBlue = Color(0xFFEDF1FF)
private val Muted = Color(0xFF778198)
private val Green = Color(0xFF168653)
private val currency = NumberFormat.getCurrencyInstance(Locale.FRANCE)

data class Offer(val shop: String, val price: Double, val shipping: Double, val note: String)
data class FoodLookup(val name: String, val brands: String, val imageUrl: String?)
data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val emoji: String,
    val oldPrice: Double,
    val offers: List<Offer>,
    val trend: String
) {
    val bestOffer get() = offers.minByOrNull { it.price + it.shipping }!!
    val bestTotal get() = bestOffer.price + bestOffer.shipping
}

private val sampleProducts = emptyList<Product>()

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PriceRadarApp(onScan = { onResult -> launchBarcodeScanner(onResult) })
        }
    }

    private fun launchBarcodeScanner(onResult: (String) -> Unit) {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E
            )
            .build()

        GmsBarcodeScanning.getClient(this, options).startScan()
            .addOnSuccessListener { barcode ->
                barcode.rawValue?.let(onResult)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Impossible d’ouvrir le scanner. Vérifiez Google Play services.", Toast.LENGTH_LONG).show()
            }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriceRadarApp(onScan: ((String) -> Unit) -> Unit) {
    var search by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Tout") }
    var favorites by remember { mutableStateOf(setOf<Int>()) }
    var selected by remember { mutableStateOf<Product?>(null) }
    var showFavorites by remember { mutableStateOf(false) }
    var alertProduct by remember { mutableStateOf<Product?>(null) }
    var scannedCode by remember { mutableStateOf<String?>(null) }
    var scanLookup by remember { mutableStateOf<FoodLookup?>(null) }
    var scanLoading by remember { mutableStateOf(false) }

    LaunchedEffect(scannedCode) {
        val code = scannedCode ?: return@LaunchedEffect
        scanLoading = true
        scanLookup = withContext(Dispatchers.IO) { lookupFoodProduct(code) }
        scanLoading = false
    }

    val categories = listOf("Tout", "Alimentation", "Boissons", "Beauté", "Bébé", "Bricolage", "Électroménager", "Informatique", "Jardin", "Jeux vidéo", "Jouets", "Livres", "Maison", "Mode", "Animalerie", "Santé", "Smartphones", "Audio", "TV", "Sport", "Auto")
    val visible = sampleProducts.filter {
        (category == "Tout" || it.category == category) &&
        it.name.contains(search, ignoreCase = true) &&
        (!showFavorites || favorites.contains(it.id))
    }

    MaterialTheme(
        colorScheme = lightColorScheme(primary = Blue, onPrimary = Color.White, background = Color(0xFFF7F8FC), surface = Color.White)
    ) {
        Scaffold(
            containerColor = Color(0xFFF7F8FC),
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Radar, null, tint = Blue)
                            Spacer(Modifier.width(7.dp))
                            Text("Price", color = Navy, fontWeight = FontWeight.ExtraBold)
                            Text("Radar", color = Blue, fontWeight = FontWeight.ExtraBold)
                        }
                    },
                    actions = {
                        IconButton(onClick = { showFavorites = !showFavorites }) {
                            Icon(Icons.Default.Favorite, contentDescription = "Favoris", tint = if (showFavorites) Blue else Muted)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                item {
                    Column(
                        Modifier.fillMaxWidth().background(Navy).padding(horizontal = 20.dp, vertical = 27.dp)
                    ) {
                        Text("LE BON PRIX, AU BON MOMENT", color = Color(0xFFAABAFF), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("N’achetez plus jamais\ntrop cher.", color = Color.White, fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(9.dp))
                        Text("Comparez les offres et repérez les bonnes affaires.", color = Color(0xFFC3CBE0), fontSize = 13.sp)
                        Spacer(Modifier.height(20.dp))
                        Row(
                            Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(13.dp)).padding(horizontal = 13.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Search, null, tint = Muted)
                            Spacer(Modifier.width(9.dp))
                            Box(Modifier.weight(1f)) {
                                if (search.isEmpty()) Text("Rechercher un produit…", color = Muted, fontSize = 13.sp)
                                BasicTextField(value = search, onValueChange = { search = it }, singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = Navy, fontSize = 13.sp))
                            }
                            if (search.isNotEmpty()) IconButton(onClick = { search = "" }, modifier = Modifier.size(25.dp)) {
                                Icon(Icons.Default.Close, null, tint = Muted)
                            }
                            IconButton(onClick = { onScan { code -> scannedCode = code; scanLookup = null } }) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = "Scanner un code-barres", tint = Blue)
                            }
                        }
                        Spacer(Modifier.height(13.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.TrendingDown, null, tint = Color(0xFF9BB0FF), modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Suivi des baisses de prix", color = Color(0xFFCAD3EC), fontSize = 10.sp)
                        }
                    }
                }
                item {
                    Column(Modifier.padding(horizontal = 17.dp, vertical = 22.dp)) {
                        Text(if (showFavorites) "Mes favoris" else "Les prix à surveiller", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Prix réels uniquement · Sources officielles et partenaires autorisés", color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.height(15.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            items(categories) { item ->
                                FilterChip(
                                    selected = category == item,
                                    onClick = { category = item },
                                    label = { Text(item, fontSize = 11.sp) },
                                    shape = RoundedCornerShape(30.dp),
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PaleBlue, selectedLabelColor = Blue)
                                )
                            }
                        }
                    }
                }
                if (visible.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                Icon(Icons.Default.VerifiedUser, null, tint = Blue, modifier = Modifier.size(26.dp))
                                Text("Comparateur en préparation", color = Navy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    "Aucun prix fictif n’est affiché. Les offres apparaîtront uniquement après connexion à une source autorisée et vérification du prix.",
                                    color = Muted, fontSize = 12.sp
                                )
                                Text("Actualisation souhaitée : toutes les heures.", color = Green, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("Enseignes prévues : Amazon, Cdiscount, BUT, Auchan, Fnac, Darty, Boulanger, Carrefour et Leclerc.", color = Navy, fontSize = 11.sp)
                                Text("Les données nécessitent encore les accès partenaires/API des enseignes.", color = Muted, fontSize = 10.sp)
                            }
                        }
                    }
                } else {
                    items(visible, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            favorite = favorites.contains(product.id),
                            onFavorite = {
                                favorites = if (favorites.contains(product.id)) favorites - product.id else favorites + product.id
                            },
                            onCompare = { selected = product },
                            onAlert = { alertProduct = product }
                        )
                    }
                }
                item {
                    Column(Modifier.padding(horizontal = 17.dp, vertical = 18.dp)) {
                        Card(colors = CardDefaults.cardColors(containerColor = Navy), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.padding(19.dp)) {
                                Icon(Icons.Default.NotificationsActive, null, tint = Color(0xFFAABAFF), modifier = Modifier.size(26.dp))
                                Spacer(Modifier.height(9.dp))
                                Text("Votre prix idéal. On vous prévient.", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(5.dp))
                                Text("Bientôt : alertes automatiques dès qu’un produit atteint votre budget.", color = Color(0xFFC3CBE0), fontSize = 12.sp)
                            }
                        }
                    }
                }
                item {
                    Text("PriceRadar · Prix affichés uniquement après validation d’une source", color = Muted, fontSize = 10.sp, modifier = Modifier.fillMaxWidth().padding(15.dp))
                }
            }
        }

        selected?.let { product ->
            ModalBottomSheet(onDismissRequest = { selected = null }, containerColor = Color.White) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
                    Text("COMPARATEUR", color = Blue, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Spacer(Modifier.height(5.dp))
                    Text(product.name, color = Navy, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(9.dp))
                    Text("Offres issues de sources autorisées uniquement.", color = Color(0xFF936314), fontSize = 11.sp)
                    Spacer(Modifier.height(12.dp))
                    product.offers.sortedBy { it.price + it.shipping }.forEachIndexed { index, offer ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(38.dp).background(PaleBlue, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                                Text(offer.shop.take(1), color = Blue, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(11.dp))
                            Column(Modifier.weight(1f)) {
                                Text(offer.shop, color = Navy, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(offer.note, color = Muted, fontSize = 10.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(currency.format(offer.price + offer.shipping), color = Navy, fontWeight = FontWeight.Bold)
                                if (index == 0) Text("MEILLEUR PRIX", color = Green, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        HorizontalDivider(color = Color(0xFFEEF0F5))
                    }
                }
            }
        }

        alertProduct?.let { product ->
            AlertDialog(
                onDismissRequest = { alertProduct = null },
                title = { Text("Alerte de prix") },
                text = { Text("Les alertes seront activées lorsque les sources de prix autorisées seront connectées au serveur.") },
                confirmButton = { TextButton(onClick = { alertProduct = null }) { Text("Compris") } }
            )
        }

        scannedCode?.let { code ->
            AlertDialog(
                onDismissRequest = { scannedCode = null; scanLookup = null },
                title = { Text("Code-barres détecté") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Code : $code", color = Muted, fontSize = 12.sp)
                        if (scanLoading) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(10.dp))
                                Text("Recherche du produit…", fontSize = 13.sp)
                            }
                        } else if (scanLookup != null) {
                            Text(scanLookup!!.name, color = Navy, fontWeight = FontWeight.Bold)
                            if (scanLookup!!.brands.isNotBlank()) Text("Marque : ${scanLookup!!.brands}", fontSize = 12.sp, color = Muted)
                            Text("Fiche produit trouvée dans Open Food Facts. Les prix des magasins ne sont pas encore connectés.", fontSize = 11.sp)
                        } else {
                            Text("Produit non trouvé dans Open Food Facts, ou service momentanément indisponible.", fontSize = 13.sp)
                            Text("La lecture du code-barres a bien fonctionné.", fontSize = 11.sp, color = Muted)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { scannedCode = null; scanLookup = null }) { Text("Fermer") }
                }
            )
        }
    }
}

@Composable
fun ProductCard(product: Product, favorite: Boolean, onFavorite: () -> Unit, onCompare: () -> Unit, onAlert: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 7.dp),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(74.dp).background(Color(0xFFF1F4FF), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                    Text(product.emoji, fontSize = 35.sp)
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Text(product.category.uppercase(), color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(product.name, color = Navy, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(5.dp))
                    Text(product.trend, color = Green, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
                IconButton(onClick = onFavorite) {
                    Icon(Icons.Default.Favorite, contentDescription = "Favori", tint = if (favorite) Color(0xFFED5573) else Muted)
                }
            }
            Spacer(Modifier.height(13.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text("MEILLEUR PRIX INDICATIF", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(currency.format(product.bestTotal), color = Navy, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text("${product.offers.size} offres", color = Muted, fontSize = 11.sp)
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onCompare, modifier = Modifier.weight(1f), shape = RoundedCornerShape(9.dp), contentPadding = PaddingValues(vertical = 11.dp)) {
                    Text("Comparer les offres", fontSize = 11.sp)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowForward, null, modifier = Modifier.size(14.dp))
                }
                OutlinedButton(onClick = onAlert, shape = RoundedCornerShape(9.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp)) {
                    Icon(Icons.Default.Notifications, contentDescription = "Créer une alerte", modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}


private fun lookupFoodProduct(barcode: String): FoodLookup? {
    var connection: HttpURLConnection? = null
    return try {
        connection = (URL("https://world.openfoodfacts.org/api/v2/product/$barcode.json").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("User-Agent", "PriceRadar/1.1 (Android)")
        }
        if (connection.responseCode != HttpURLConnection.HTTP_OK) return null
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val root = JSONObject(body)
        if (root.optInt("status", 0) != 1) return null
        val product = root.optJSONObject("product") ?: return null
        val name = product.optString("product_name").takeIf { it.isNotBlank() } ?: "Produit sans nom"
        val brands = product.optString("brands")
        val imageUrl = product.optString("image_url").takeIf { it.startsWith("http") }
        FoodLookup(name, brands, imageUrl)
    } catch (_: Exception) {
        null
    } finally {
        connection?.disconnect()
    }
}
