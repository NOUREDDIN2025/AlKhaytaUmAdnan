package com.umadnan.alkhayta.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.umadnan.alkhayta.R
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.umadnan.alkhayta.domain.model.PatternType
import com.umadnan.alkhayta.domain.util.DualDate
import com.umadnan.alkhayta.ui.theme.*

@Composable
fun HomeScreen(
    today: DualDate,
    savedCount: Int,
    onSelectPattern: (PatternType) -> Unit,
    onOpenGuide: () -> Unit
) {
    val grouped = PatternType.entries.groupBy { it.categoryAr }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            // بطاقة الترحيب الملكية
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.hero_atelier),
                    contentDescription = "الخيطة ام عدنان",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    EmeraldDeep.copy(alpha = 0.88f),
                                    EmeraldMedium.copy(alpha = 0.72f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "الخيطة ام عدنان",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "استوديو الباترونة والقياسات الدقيقة (بدون نت)",
                                color = GoldSoft,
                                fontSize = 12.sp
                            )
                        }
                        Icon(
                            Icons.Default.ContentCut,
                            contentDescription = null,
                            tint = GoldChampagne,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.2f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("هجري: ${today.hijri}", color = Color.White, fontSize = 12.sp)
                        Text("ميلادي: ${today.gregorian}", color = GoldSoft, fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("الأعمال المسجلة", color = TextSecondary, fontSize = 12.sp)
                        Text("$savedCount", color = EmeraldDeep, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenGuide() },
                    colors = CardDefaults.cardColors(containerColor = GoldSoft),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("دليل العمل", color = EmeraldDeep, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = EmeraldDeep, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("قواعد القياس", color = EmeraldDeep, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        grouped.forEach { (category, types) ->
            item {
                Text(
                    text = category,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldDeep,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(types) { type ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectPattern(type) },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(type.titleAr, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text(type.subtitleAr, fontSize = 12.sp, color = TextSecondary)
                        }
                        Icon(Icons.Default.ArrowBackIosNew, contentDescription = null, tint = GoldChampagne, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
