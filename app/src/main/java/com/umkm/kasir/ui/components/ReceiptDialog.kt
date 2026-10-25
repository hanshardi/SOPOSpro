package com.umkm.kasir.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.umkm.kasir.data.model.TransactionDetail
import com.umkm.kasir.data.model.toRupiah

@Composable
fun ReceiptDialog(
    detail: TransactionDetail,
    cashierName: String = "",
    onDismiss: () -> Unit
) {
    val tx = detail.transaction
    var showProofViewer by remember { mutableStateOf(false) }

    val userIdTag = "#${if (tx.userId > 0L) tx.userId else 1}"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Struk Penjualan", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Header: App Name on Left & Minimalist User ID on Right (#1)
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "KASIR UMKM",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = userIdTag,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End
                    )
                }

                Text(
                    text = "----------------------------------------",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("No Invoice:", style = MaterialTheme.typography.bodySmall)
                    Text(tx.invoiceNumber, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                }
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Waktu:", style = MaterialTheme.typography.bodySmall)
                    Text(tx.formattedDate, style = MaterialTheme.typography.bodySmall)
                }
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Metode Pembayaran:", style = MaterialTheme.typography.bodySmall)
                    Text(tx.paymentMethod, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                detail.items.forEach { item ->
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("${item.productName} x${item.quantity}", modifier = Modifier.weight(1f))
                        Text(item.subtotal.toRupiah(), fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                if (tx.taxAmount > 0.0) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Subtotal Barang", style = MaterialTheme.typography.bodySmall)
                        Text(tx.subtotalAmount.toRupiah(), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Pajak PPN (11%)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("+${tx.taxAmount.toRupiah()}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    }
                }

                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Total Tagihan", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(tx.totalAmount.toRupiah(), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                }
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Dibayar", style = MaterialTheme.typography.bodySmall)
                    Text(tx.paidAmount.toRupiah(), style = MaterialTheme.typography.bodySmall)
                }
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Kembalian Uang", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Text(tx.changeAmount.toRupiah(), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                }

                if (tx.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Catatan: ${tx.notes}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                if (tx.proofImagePath.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = { showProofViewer = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("📷 Lihat Bukti Foto (${tx.paymentMethod})")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("--- Terima Kasih ---", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontFamily = FontFamily.Monospace)
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Selesai")
            }
        }
    )

    if (showProofViewer && tx.proofImagePath.isNotBlank()) {
        ProofViewerDialog(
            imagePath = tx.proofImagePath,
            title = "Bukti Pembayaran - ${tx.invoiceNumber}",
            onDismiss = { showProofViewer = false }
        )
    }
}
