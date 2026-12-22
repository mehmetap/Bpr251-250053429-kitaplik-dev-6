package com.mehmetcansutsatan.kitapligimcompose.ekranlar

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mehmetcansutsatan.kitapligimcompose.KitapViewModel
import com.mehmetcansutsatan.kitapligimcompose.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EkleEkrani(
    viewModel: KitapViewModel,
    onKitapEklendi: (Int) -> Unit,
    onGeriDon: () -> Unit
) {
    val context = LocalContext.current

    var ad by rememberSaveable { mutableStateOf("") }
    var yazar by rememberSaveable { mutableStateOf("") }
    var sayfaSayisiStr by rememberSaveable { mutableStateOf("") }
    var secilenTur by rememberSaveable { mutableStateOf(viewModel.turler.first()) }

    var adHata by rememberSaveable { mutableStateOf(false) }
    var yazarHata by rememberSaveable { mutableStateOf(false) }
    var sayfaHata by rememberSaveable { mutableStateOf(false) }

    val kaydetAktif = ad.trim().isNotBlank() && yazar.trim().isNotBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.kitap_ekle), fontWeight = FontWeight.Bold) },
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = ad,
                onValueChange = {
                    ad = it
                    adHata = false
                },
                label = { Text(stringResource(R.string.kitap_adi_hint)) },
                isError = adHata,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (adHata) {
                Text(
                    text = stringResource(R.string.kitap_adi_bos_hata),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
            }

            OutlinedTextField(
                value = yazar,
                onValueChange = {
                    yazar = it
                    yazarHata = false
                },
                label = { Text(stringResource(R.string.yazar_hint)) },
                isError = yazarHata,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (yazarHata) {
                Text(
                    text = stringResource(R.string.yazar_bos_hata),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
            }

            Text(
                text = stringResource(R.string.tur_hint),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                for (tur in viewModel.turler) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (secilenTur == tur),
                            onClick = { secilenTur = tur }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = tur)
                    }
                }
            }

            OutlinedTextField(
                value = sayfaSayisiStr,
                onValueChange = {
                    sayfaSayisiStr = it
                    sayfaHata = false
                },
                label = { Text(stringResource(R.string.sayfa_sayisi_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = sayfaHata,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (sayfaHata) {
                Text(
                    text = stringResource(R.string.sayfa_sayisi_hata),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    var hatali = false
                    if (ad.trim().isEmpty()) {
                        adHata = true
                        hatali = true
                    }
                    if (yazar.trim().isEmpty()) {
                        yazarHata = true
                        hatali = true
                    }
                    val sayfa = sayfaSayisiStr.toIntOrNull()
                    if (sayfa == null || sayfa !in 1..5000) {
                        sayfaHata = true
                        hatali = true
                    }

                    if (hatali) return@Button

                    viewModel.kitapEkle(ad, yazar, secilenTur, sayfa!!) { yeniId ->
                        Toast.makeText(context, "Kitap eklendi", Toast.LENGTH_SHORT).show()
                        onKitapEklendi(yeniId)
                    }
                },
                enabled = kaydetAktif,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.kaydet))
            }
        }
    }
}
