package com.umadnan.alkhayta.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.umadnan.alkhayta.R
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.umadnan.alkhayta.data.GuideContent
import com.umadnan.alkhayta.ui.theme.CreamBg
import com.umadnan.alkhayta.ui.theme.EmeraldDeep
import com.umadnan.alkhayta.ui.theme.GoldSoft
import com.umadnan.alkhayta.ui.theme.TextPrimary

@Composable
fun GuideScreen() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = GoldSoft),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.banner_guide),
                        contentDescription = "أدوات الباترونة والقياس",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    )
                    Column(Modifier.padding(16.dp)) {
                    Text(
                        text = "دليل العمل - الخيطة ام عدنان",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDeep
                    )
                    Text(
                        text = "مرجعك الكامل لأخذ القياسات بدقة وتفادي الأخطاء في القص والخياطة (يعمل بدون نت).",
                        fontSize = 13.sp,
                        color = TextPrimary
                    )
                    }
                }
            }
        }

        items(GuideContent.sections) { section ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(section.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = EmeraldDeep)
                    section.points.forEach { point ->
                        Text("• $point", fontSize = 13.sp, color = TextPrimary, lineHeight = 20.sp)
                    }
                }
            }
        }
    }
}
