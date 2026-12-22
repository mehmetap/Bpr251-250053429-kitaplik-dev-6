package com.mehmetcansutsatan.kitapligimcompose.ekranlar

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mehmetcansutsatan.kitapligimcompose.KitapViewModel
import com.mehmetcansutsatan.kitapligimcompose.ag.AramaDurumu
import com.mehmetcansutsatan.kitapligimcompose.ag.KitapSonucu
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitapBulEkrani(
    viewModel: KitapViewModel,
    onKitapSecildi: (Int) -> Unit,
    onGeriDon: () -> Unit
) {
    val context = LocalContext.current
    var aramaMetni by rememberSaveable { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val aramaDurumu by viewModel.aramaDurumu.collectAsStateWithLifecycle()
    val kütüphaneKitaplari by viewModel.filtrelenmisKitaplar.collectAsStateWithLifecycle()

    var secilenKitapDto by remember { mutableStateOf<KitapSonucu?>(null) }
    var sayfaSayisiInput by remember { mutableStateOf("") }
    var sayfaHata by remember { mutableStateOf(false) }

    if (secilenKitapDto != null) {
        AlertDialog(
            onDismissRequest = { secilenKitapDto = null },
            title = { Text("Sayfa Sayısı Girin") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("«${secilenKitapDto!!.title}» için sayfa sayısı belirtin:")
                    OutlinedTextField(
                        value = sayfaSayisiInput,
                        onValueChange = {
                            sayfaSayisiInput = it
                            sayfaHata = false
                        },
                        label = { Text("Sayfa Sayısı") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = sayfaHata,
                        singleLine = true
                    )
                    if (sayfaHata) {
                        Text(
                            text = "Sayfa sayısı 1 ile 5000 arasında olmalıdır",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val sayfa = sayfaSayisiInput.toIntOrNull()
                        if (sayfa == null || sayfa !in 1..5000) {
                            sayfaHata = true
                        } else {
                            val dto = secilenKitapDto!!
                            secilenKitapDto = null
                            sayfaSayisiInput = ""
                            scope.launch {
                                val ad = dto.title
                                val yazar = dto.authorName?.firstOrNull() ?: "Yazar bilinmiyor"
                                viewModel.kitapEkle(
                                    ad = ad,
                                    yazar = yazar,
                                    tur = "Diğer",
                                    sayfaSayisi = sayfa,
                                    openLibraryAnahtari = dto.key
                                ) { yeniId ->
                                    Toast.makeText(context, "Kitap eklendi", Toast.LENGTH_SHORT).show()
                                    onKitapSecildi(yeniId)
                                }
                            }
                        }
                    }
                ) {
                    Text("Ekle")
                }
            },
            dismissButton = {
                TextButton(onClick = { secilenKitapDto = null }) {
                    Text("İptal")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kitap Bul", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onGeriDon) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = aramaMetni,
                    onValueChange = { aramaMetni = it },
                    label = { Text("Kitap veya Yazar Ara (en az 2 karakter)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = {
                        if (aramaMetni.length >= 2) {
                            viewModel.kitapAraOnline(aramaMetni)
                        } else {
                            Toast.makeText(context, "En az 2 karakter girmelisiniz", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Ara")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ara")
                }
            }

            when (val durum = aramaDurumu) {
                is AramaDurumu.Bekliyor -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Aramak istediğiniz kitabı veya yazarını yukarıya yazın.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                is AramaDurumu.Yukleniyor -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is AramaDurumu.Basarili -> {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(durum.sonuclar) { kitapDto ->
                            val kütüphanedeVar = kütüphaneKitaplari.any { it.openLibraryAnahtari == kitapDto.key }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = kitapDto.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        val yazarMetni = kitapDto.authorName?.joinToString(", ") ?: "Yazar bilinmiyor"
                                        Text(text = yazarMetni, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        val yilMetni = kitapDto.firstPublishYear?.toString() ?: "Yıl bilinmiyor"
                                        Text(text = "Yıl: $yilMetni", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    if (kütüphanedeVar) {
                                        Text(
                                            text = "✓ Kitaplığında",
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    } else {
                                        Button(
                                            onClick = {
                                                secilenKitapDto = kitapDto
                                                sayfaSayisiInput = ""
                                                sayfaHata = false
                                            }
                                        ) {
                                            Text("Kitaplığa ekle")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                is AramaDurumu.Hata -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = durum.mesaj, color = MaterialTheme.colorScheme.error)
                            Button(onClick = { viewModel.kitapAraOnline(aramaMetni) }) {
                                Text("Tekrar dene")
                            }
                        }
                    }
                }
            }
        }
    }
}
