package com.mehmetcansutsatan.kitapligimcompose.ekranlar

import android.util.Log
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mehmetcansutsatan.kitapligimcompose.KitapViewModel
import com.mehmetcansutsatan.kitapligimcompose.R
import com.mehmetcansutsatan.kitapligimcompose.bilesenler.KitapKarti

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListeEkrani(
    viewModel: KitapViewModel,
    onKitapClick: (Int) -> Unit,
    onEkleClick: () -> Unit,
    onKitapBulClick: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        val kimlik = context.getString(R.string.odev_kimlik)
        Log.d("ODEV", kimlik)
    }

    val filtrelenmisKitaplar by viewModel.filtrelenmisKitaplar.collectAsStateWithLifecycle()
    val secilenTur by viewModel.secilenTur.collectAsStateWithLifecycle()

    val toplamKitap = filtrelenmisKitaplar.size
    val okunanKitap = filtrelenmisKitaplar.count { it.okunduMu() }
    val toplamOkunanSayfa = filtrelenmisKitaplar.sumOf { it.okunanSayfa }

    val ozetMetin = stringResource(R.string.ozet_format, toplamKitap, okunanKitap, toplamOkunanSayfa)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.kitapligim_baslik), fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onKitapBulClick) {
                        Icon(Icons.Default.Search, contentDescription = "Kitap Bul")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onEkleClick) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.kitap_ekle))
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // İstatistik Özeti
            Text(
                text = ozetMetin,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            // Tür Filtreleri (Yatay Kaydırılabilir)
            val turler = mutableListOf("Tümü")
            turler.addAll(viewModel.turler)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (tur in turler) {
                    val secili = (secilenTur == tur)
                    FilterChip(
                        selected = secili,
                        onClick = { viewModel.turSec(tur) },
                        label = { Text(text = if (tur == "Tümü") stringResource(R.string.tumu) else tur) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Liste veya Boş Durum
            if (filtrelenmisKitaplar.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.bu_secimde_kitap_yok),
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = filtrelenmisKitaplar,
                        key = { it.id }
                    ) { kitap ->
                        KitapKarti(kitap = kitap) {
                            onKitapClick(kitap.id)
                        }
                    }
                }
            }

            // En alttaki zorunlu öğrenci bilgisi
            Text(
                text = stringResource(R.string.odev_kimlik),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}
