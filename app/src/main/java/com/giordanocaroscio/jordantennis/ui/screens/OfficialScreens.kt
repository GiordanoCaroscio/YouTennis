package com.giordanocaroscio.jordantennis.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.giordanocaroscio.jordantennis.data.TvGuide
import com.giordanocaroscio.jordantennis.ui.ScreenTitle
import com.giordanocaroscio.jordantennis.ui.TvGuideDialog
import com.giordanocaroscio.jordantennis.ui.color
import com.giordanocaroscio.jordantennis.ui.theme.BallInk
import com.giordanocaroscio.jordantennis.ui.Segmented
import com.giordanocaroscio.jordantennis.ui.theme.Ball
import com.giordanocaroscio.jordantennis.ui.theme.NavDark
import com.giordanocaroscio.jordantennis.ui.theme.CardDark
import com.giordanocaroscio.jordantennis.ui.theme.Line
import com.giordanocaroscio.jordantennis.ui.theme.Muted

private const val CLEAR = "clear-history"

/** Pagine ufficiali mostrate nelle schermate. */
private object Official {
    const val ATP_RANKING = "https://www.atptour.com/en/rankings/singles"
    const val WTA_RANKING = "https://www.wtatennis.com/rankings/singles"
    const val ATP_SCORES = "https://www.atptour.com/en/scores/current"
    const val WTA_SCORES = "https://www.wtatennis.com/scores"

    /** Restano dentro la cornice solo le pagine dei siti ufficiali; il resto si apre nel browser. */
    fun isOfficial(host: String?): Boolean {
        val h = host?.lowercase() ?: return false
        return h == "atptour.com" || h.endsWith(".atptour.com") || h == "wtatennis.com" || h.endsWith(".wtatennis.com")
    }
}

@Composable
fun RankingScreen(contentPadding: PaddingValues, refreshTick: Int) {
    var tour by rememberSaveable { mutableStateOf("Uomini ATP") }
    OfficialFrame(
        title = "Classifica", subtitle = "Fonte ufficiale",
        options = listOf("Uomini ATP", "Donne WTA"), selected = tour, onSelect = { tour = it },
        url = if (tour == "Uomini ATP") Official.ATP_RANKING else Official.WTA_RANKING,
        contentPadding = contentPadding, refreshTick = refreshTick,
    )
}

@Composable
fun MatchesScreen(contentPadding: PaddingValues, refreshTick: Int, favorites: List<String>) {
    var tour by rememberSaveable { mutableStateOf("ATP") }
    OfficialFrame(
        title = "Incontri", subtitle = "Risultati e tabelloni ufficiali",
        options = listOf("ATP", "WTA"), selected = tour, onSelect = { tour = it },
        url = if (tour == "ATP") Official.ATP_SCORES else Official.WTA_SCORES,
        contentPadding = contentPadding, refreshTick = refreshTick,
        favorites = favorites, showTv = true,
    )
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun OfficialFrame(
    title: String,
    subtitle: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    url: String,
    contentPadding: PaddingValues,
    refreshTick: Int,
    favorites: List<String> = emptyList(),
    showTv: Boolean = false,
) {
    val context = LocalContext.current
    var pageInfo by remember { mutableStateOf(url) }
    var showGuide by remember { mutableStateOf(false) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var progress by remember { mutableIntStateOf(0) }
    var canGoBack by remember { mutableStateOf(false) }
    var shownHost by remember { mutableStateOf(Uri.parse(url).host.orEmpty().removePrefix("www.")) }
    var loadedUrl by remember { mutableStateOf<String?>(null) }

    // Pallina gialla in alto: ricarica la pagina ufficiale
    var seenTick by rememberSaveable { mutableIntStateOf(refreshTick) }
    LaunchedEffect(refreshTick) {
        if (refreshTick != seenTick) { seenTick = refreshTick; webView?.reload() }
    }

    // Il tasto Indietro del telefono torna alla pagina precedente dentro la cornice
    BackHandler(enabled = canGoBack) { webView?.goBack() }

    Column(Modifier.fillMaxSize().padding(contentPadding)) {
        ScreenTitle(title, subtitle)
        Segmented(options, selected, onSelect)
        Spacer(Modifier.height(8.dp))
        // Giocatori preferiti: toccando il nome viene evidenziato nella pagina ufficiale
        if (favorites.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                favorites.forEach { name ->
                    Text(
                        name, color = Ball, fontWeight = FontWeight.Medium, fontSize = 13.sp,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).border(1.dp, Color(0x59E8DCC4), RoundedCornerShape(8.dp))
                            .clickable {
                                webView?.let { wv ->
                                    wv.setFindListener { _, count, done ->
                                        if (done) Toast.makeText(
                                            context,
                                            if (count > 0) "$name: trovato $count volte, evidenziato" else "$name non è in questa pagina",
                                            Toast.LENGTH_SHORT,
                                        ).show()
                                    }
                                    wv.findAllAsync(name)
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
            }
        }

        Column(
            Modifier.fillMaxWidth().weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, Line, RoundedCornerShape(14.dp))
                .background(Color.White),
        ) {
            // Barra della cornice: sito, indietro, ricarica
            Row(
                Modifier.fillMaxWidth().background(CardDark).padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (canGoBack) {
                    IconButton(onClick = { webView?.goBack() }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Pagina precedente", tint = Color.White)
                    }
                } else {
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.Lock, null, tint = Color(0xB3FFFFFF), modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    shownHost, color = Color(0xD9FFFFFF), fontSize = 12.sp, maxLines = 1,
                    overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { webView?.reload() }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Filled.Refresh, "Ricarica", tint = Color.White)
                }
            }
            if (showTv) {
                // Dove vedere il torneo della pagina aperta: in chiaro o a pagamento
                val tv = TvGuide.match(pageInfo)
                Row(
                    Modifier.fillMaxWidth().background(CardDark).clickable { showGuide = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("TV", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "${tv.name}: ${tv.channels}", color = Color.White, fontSize = 12.sp, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        tv.access.label, color = Color(0xFF1A1A1A), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(tv.access.color())
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
            if (progress in 1..99) {
                LinearProgressIndicator(
                    progress = { progress / 100f }, color = Ball, trackColor = Color(0x22000000),
                    modifier = Modifier.fillMaxWidth().height(3.dp),
                )
            }
            Box(Modifier.fillMaxSize()) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true      // i siti ufficiali caricano i dati con JavaScript
                            settings.domStorageEnabled = true
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                            CookieManager.getInstance().setAcceptCookie(true)
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                                    val target = request.url
                                    if (Official.isOfficial(target.host)) return false
                                    // Link esterni (social, biglietti, ecc.): browser del telefono
                                    runCatching { view.context.startActivity(Intent(Intent.ACTION_VIEW, target)) }
                                    return true
                                }

                                override fun onPageStarted(view: WebView, u: String?, favicon: Bitmap?) {
                                    shownHost = Uri.parse(u ?: "").host.orEmpty().removePrefix("www.")
                                    pageInfo = u.orEmpty()
                                }

                                override fun onPageFinished(view: WebView, u: String?) {
                                    pageInfo = "${u.orEmpty()} ${view.title.orEmpty()}"
                                }

                                override fun doUpdateVisitedHistory(view: WebView, u: String?, isReload: Boolean) {
                                    if (view.tag == CLEAR) { view.clearHistory(); view.tag = null }
                                    canGoBack = view.canGoBack()
                                }
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView, newProgress: Int) {
                                    progress = newProgress
                                }
                            }
                            webView = this
                        }
                    },
                    update = { view ->
                        // Cambio ATP/WTA: carica la nuova pagina e azzera la cronologia
                        if (loadedUrl != url) {
                            loadedUrl = url
                            view.tag = CLEAR
                            view.loadUrl(url)
                            canGoBack = false
                        }
                    },
                    onRelease = { it.destroy() },
                )
            }
        }
    }
    if (showGuide) TvGuideDialog { showGuide = false }
}
