package com.mehmetcansutsatan.kitapligimcompose.bilesenler

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mehmetcansutsatan.kitapligimcompose.R
import com.mehmetcansutsatan.kitapligimcompose.veri.KitapKaydi

@Composable
fun KitapKarti(
    kitap: KitapKaydi,
    onItemClick: () -> Unit
) {
    val bitti = kitap.okunduMu()
    val cardContainerColor = if (bitti) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .clickable { onItemClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardContainerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = kitap.ad,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = kitap.tur,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = kitap.yazar,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            val ilerleme = if (kitap.sayfaSayisi > 0) {
                kitap.okunanSayfa.toFloat() / kitap.sayfaSayisi.toFloat()
            } else 0f

            LinearProgressIndicator(
                progress = { ilerleme },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            val durumMetni = when {
                bitti -> {
                    val yildizlar = if (kitap.puan != null && kitap.puan > 0) {
                        stringResource(R.string.yildiz).repeat(kitap.puan)
                    } else ""
                    if (yildizlar.isNotEmpty()) "${stringResource(R.string.okundu)} $yildizlar" else stringResource(R.string.okundu)
                }
                kitap.okunanSayfa > 0 -> {
                    val yuzde = (kitap.okunanSayfa * 100) / kitap.sayfaSayisi
                    stringResource(R.string.sayfa_durumu, kitap.okunanSayfa, kitap.sayfaSayisi, yuzde)
                }
                else -> {
                    stringResource(R.string.henuz_baslanmadi)
                }
            }

            Text(
                text = durumMetni,
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun KitapKartiPreview() {
    MaterialTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            KitapKarti(
                kitap = KitapKaydi(id = 1, ad = "Simyacı", yazar = "Paulo Coelho", tur = "Felsefe", sayfaSayisi = 184, okunanSayfa = 184, puan = 5)
            ) {}
            Spacer(modifier = Modifier.height(8.dp))
            KitapKarti(
                kitap = KitapKaydi(id = 2, ad = "Suç ve Ceza", yazar = "Dostoyevski", tur = "Roman", sayfaSayisi = 400, okunanSayfa = 150, puan = null)
            ) {}
        }
    }
}
