package com.kamuradar.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

data class Ilan(
    val kurum: String?, val baslik: String?, val kadro: Int?, val sehirler: String?,
    val baslangic: String?, val bitis: String?, val kaynak: String?, val tur: String?,
    val url: String?, val aktif: Boolean?, val kalanGun: Int?
)

suspend fun fetchIlanlar(): List<Ilan> = withContext(Dispatchers.IO) {
    val c = URL(BuildConfig.API_BASE_URL + "api/ilanlar").openConnection() as HttpURLConnection
    c.connectTimeout = 10000; c.readTimeout = 15000
    val arr = JSONArray(c.inputStream.bufferedReader().readText())
    List(arr.length()) { i ->
        val o = arr.getJSONObject(i)
        fun s(k: String) = if (o.isNull(k)) null else o.getString(k)
        Ilan(s("kurum"), s("baslik"), if (o.isNull("kadro_sayisi")) null else o.getInt("kadro_sayisi"),
            s("sehirler"), s("baslangic"), s("bitis"), s("kaynak"), s("tur"), s("url"),
            if (o.isNull("aktif")) null else o.getBoolean("aktif"),
            if (o.isNull("kalan_gun")) null else o.getInt("kalan_gun"))
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { Surface { KamuRadarApp() } } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KamuRadarApp() {
    var tab by remember { mutableIntStateOf(0) }
    var list by remember { mutableStateOf<List<Ilan>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        try { list = fetchIlanlar() } catch (e: Exception) { error = "Veriler alınamadı: ${e.message}" }
        loading = false
    }
    val tabs = listOf("Güncel İlanlar", "Sınav Duyuruları", "Merkezi Atama")
    val shown = when (tab) {
        0 -> list.filter { it.tur == "alim" && it.aktif == true }
        1 -> list.filter { it.tur == "sinav" }
        else -> list.filter { it.tur == "merkezi_atama" }
    }
    Scaffold(topBar = { TopAppBar(title = { Text("KamuRadar", fontWeight = FontWeight.Bold) }) }) { pad ->
        Column(Modifier.padding(pad)) {
            TabRow(selectedTabIndex = tab) {
                tabs.forEachIndexed { i, t -> Tab(tab == i, { tab = i }, text = { Text(t) }) }
            }
            when {
                loading -> Box(Modifier.fillMaxSize()) { CircularProgressIndicator(Modifier.padding(32.dp)) }
                error != null -> Text(error!!, Modifier.padding(16.dp))
                shown.isEmpty() -> Text("Bu kategoride şu an ilan yok.", Modifier.padding(16.dp))
                else -> LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(shown) { IlanKarti(it) }
                }
            }
        }
    }
}

@Composable
fun IlanKarti(i: Ilan) {
    val ctx = LocalContext.current
    val nb = "Belirtilmemiş"
    Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(i.kurum ?: nb, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(i.baslik ?: nb, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("Kadro: ${i.kadro?.toString() ?: nb}")
            Text("Şehir: ${i.sehirler ?: nb}")
            Text("Başvuru: ${i.baslangic ?: nb} - ${i.bitis ?: nb}")
            Text("Kaynak: ${i.kaynak ?: nb}")
            Text(if (i.aktif == true) "Durum: Başvurular devam ediyor" else "Durum: $nb")
            if (i.kalanGun != null) Text("Son başvuruya ${i.kalanGun} gün kaldı", fontWeight = FontWeight.Bold)
            Button(onClick = { i.url?.let { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(it))) } },
                enabled = i.url != null, modifier = Modifier.fillMaxWidth()) { Text("RESMÎ İLANA GİT") }
        }
    }
}
