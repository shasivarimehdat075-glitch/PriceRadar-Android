package com.priceradar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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

private val Navy = Color(0xFF101B36)
private val Blue = Color(0xFF4169F5)
private val PaleBlue = Color(0xFFEDF1FF)
private val Muted = Color(0xFF778198)
private val Green = Color(0xFF168653)
private val currency = NumberFormat.getCurrencyInstance(Locale.FRANCE)

data class Offer(val shop: String, val price: Double, val shipping: Double, val note: String)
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

private val sampleProducts = listOf(
    Product(1, "Apple iPhone 16 — 128 Go", "Smartphones", "📱", 899.0,
        listOf(Offer("TechMarket",789.0,0.0,"Livraison offerte"), Offer("MegaShop",809.0,4.99,"Livraison 2–3 jours"), Offer("PhoneStore",829.0,0.0,"En stock")), "−12 % en 30 jours"),
    Product(2, "Sony WH-1000XM5", "Audio", "🎧", 399.0,
        listOf(Offer("AudioZone",279.0,0.0,"Livraison offerte"), Offer("MegaShop",289.0,3.99,"Livraison 2–3 jours"), Offer("TechMarket",299.0,0.0,"En stock")), "−8 % en 30 jours"),
    Product(3, "Dyson V12 Detect Slim", "Maison", "🧹", 649.0,
        listOf(Offer("HomePlus",499.0,0.0,"Livraison offerte"), Offer("MegaShop",519.0,0.0,"Livraison 2–3 jours"), Offer("TechMarket",539.0,5.90,"En stock")), "−15 % en 30 jours"),
    Product(4, "Samsung Galaxy Tab S10", "Tablettes", "📲", 999.0,
        listOf(Offer("MegaShop",849.0,0.0,"Livraison offerte"), Offer("TechMarket",869.0,0.0,"En stock"), Offer("PhoneStore",889.0,4.99,"Livraison 2–3 jours")), "−6 % en 30 jours"),
    Product(5, "JBL Flip 6", "Audio", "🔊", 149.0,
        listOf(Offer("AudioZone",89.0,0.0,"Livraison offerte"), Offer("MegaShop",94.0,3.99,"Livraison 2–3 jours")), "−10 % en 30 jours")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PriceRadarApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriceRadarApp() {
    var search by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Tout") }
    var favorites by remember { mutableStateOf(setOf<Int>()) }
    var selected by remember { mutableStateOf<Product?>(null) }
    var showFavorites by remember { mutableStateOf(false) }
    var alertProduct by remember { mutableStateOf<Product?>(null) }

    val categories = listOf("Tout", "Smartphones", "Audio", "Maison", "Tablettes")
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
                        Text("Sélection de démonstration", color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.height(15.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            categories.forEach { item ->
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
                    item { Text("Aucun produit trouvé.", color = Muted, modifier = Modifier.padding(22.dp)) }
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
                    Text("PriceRadar · Prototype 1.0 · Prix fictifs de démonstration", color = Muted, fontSize = 10.sp, modifier = Modifier.fillMaxWidth().padding(15.dp))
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
                    Text("Offres fictives de démonstration — aucun achat réel possible.", color = Color(0xFF936314), fontSize = 11.sp)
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
                text = { Text("Les alertes automatiques pour ${product.name} seront activées dans une prochaine version connectée à un serveur.") },
                confirmButton = { TextButton(onClick = { alertProduct = null }) { Text("Compris") } }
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
