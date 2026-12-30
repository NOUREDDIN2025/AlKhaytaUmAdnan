package com.umadnan.alkhayta.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.umadnan.alkhayta.data.local.PatternRecordEntity
import com.umadnan.alkhayta.ui.theme.*

@Composable
fun HistoryScreen(
    records: List<PatternRecordEntity>,
    onReuseRecord: (PatternRecordEntity) -> Unit = {},
    onDelete: (PatternRecordEntity) -> Unit,
    onToggleStatus: (PatternRecordEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(records, query) {
        if (query.isBlank()) records
        else records.filter {
            it.clientName.contains(query, ignoreCase = true) ||
                it.patternTypeTitleAr.contains(query, ignoreCase = true) ||
                it.hijriDate.contains(query, ignoreCase = true) ||
                it.gregorianDate.contains(query, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBg)
            .padding(16.dp)
    ) {
        Text(
            text = "سجل الأعمال والزبونات (${records.size})",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = EmeraldDeep
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            label = { Text("ابحث باسم الزبونة، نوع الباترونة، أو التاريخ") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("لا توجد باترونات مسجلة بعد.", color = TextSecondary)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(item.clientName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text(item.patternTypeTitleAr, fontSize = 13.sp, color = EmeraldDeep, fontWeight = FontWeight.SemiBold)
                                }
                                AssistChip(
                                    onClick = { onToggleStatus(item) },
                                    label = { Text(item.status, fontSize = 11.sp) }
                                )
                            }

                            Text(
                                text = "هجري: ${item.hijriDate}  |  ميلادي: ${item.gregorianDate}",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = "الصدر: ${item.bustCm} | الخصر: ${item.waistCm} | الأرداف: ${item.hipCm} | الطول: ${item.garmentLengthCm} سم",
                                fontSize = 12.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = "القماش المقترح: ${item.fabricMeters} متر (${item.fabricTypeAr}) | الوسع: ${item.easeTitleAr}",
                                fontSize = 12.sp,
                                color = GoldChampagne,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (item.notes.isNotBlank()) {
                                Text("ملاحظات: ${item.notes}", fontSize = 12.sp, color = TextSecondary)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TextButton(onClick = { onReuseRecord(item) }) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = EmeraldDeep, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("استخدام القياسات", color = EmeraldDeep, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                TextButton(onClick = { onDelete(item) }) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = DangerRed, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("حذف", color = DangerRed, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}