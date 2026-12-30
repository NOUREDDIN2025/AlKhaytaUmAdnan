package com.umadnan.alkhayta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DesignServices
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.lifecycleScope
import com.umadnan.alkhayta.data.local.PatternDatabase
import com.umadnan.alkhayta.data.local.PatternRecordEntity
import com.umadnan.alkhayta.domain.model.PatternType
import com.umadnan.alkhayta.domain.util.DateHelper
import com.umadnan.alkhayta.ui.screens.DraftScreen
import com.umadnan.alkhayta.ui.screens.GuideScreen
import com.umadnan.alkhayta.ui.screens.HistoryScreen
import com.umadnan.alkhayta.ui.screens.HomeScreen
import com.umadnan.alkhayta.ui.theme.AlKhaytaTheme
import com.umadnan.alkhayta.ui.theme.EmeraldDeep
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = PatternDatabase.getInstance(applicationContext)
        val dao = db.patternRecordDao()

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                AlKhaytaTheme {
                    var currentTab by remember { mutableIntStateOf(0) }
                    var selectedPattern by remember { mutableStateOf(PatternType.BASIC_BODICE) }
                    var prefillRecord by remember { mutableStateOf<PatternRecordEntity?>(null) }
                    val records by dao.getAll().collectAsState(initial = emptyList())
                    val count by dao.getCount().collectAsState(initial = 0)
                    val today = remember { DateHelper.now() }

                    Scaffold(
                        bottomBar = {
                            NavigationBar(containerColor = Color.White) {
                                NavigationBarItem(
                                    selected = currentTab == 0,
                                    onClick = { currentTab = 0 },
                                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                                    label = { Text("الرئيسية") },
                                    colors = NavigationBarItemDefaults.colors(selectedIconColor = EmeraldDeep, selectedTextColor = EmeraldDeep)
                                )
                                NavigationBarItem(
                                    selected = currentTab == 1,
                                    onClick = { currentTab = 1 },
                                    icon = { Icon(Icons.Default.DesignServices, contentDescription = null) },
                                    label = { Text("الباترونة") },
                                    colors = NavigationBarItemDefaults.colors(selectedIconColor = EmeraldDeep, selectedTextColor = EmeraldDeep)
                                )
                                NavigationBarItem(
                                    selected = currentTab == 2,
                                    onClick = { currentTab = 2 },
                                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                                    label = { Text("السجل") },
                                    colors = NavigationBarItemDefaults.colors(selectedIconColor = EmeraldDeep, selectedTextColor = EmeraldDeep)
                                )
                                NavigationBarItem(
                                    selected = currentTab == 3,
                                    onClick = { currentTab = 3 },
                                    icon = { Icon(Icons.Default.MenuBook, contentDescription = null) },
                                    label = { Text("الدليل") },
                                    colors = NavigationBarItemDefaults.colors(selectedIconColor = EmeraldDeep, selectedTextColor = EmeraldDeep)
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            when (currentTab) {
                                0 -> HomeScreen(
                                    today = today,
                                    savedCount = count,
                                    onSelectPattern = {
                                        selectedPattern = it
                                        currentTab = 1
                                    },
                                    onOpenGuide = { currentTab = 3 }
                                )
                                1 -> DraftScreen(
                                    selectedType = selectedPattern,
                                    onTypeChange = { selectedPattern = it },
                                    prefillRecord = prefillRecord,
                                    onPrefillConsumed = { prefillRecord = null },
                                    onSaveRecord = { clientName, type, m, res, notes ->
                                        val dates = DateHelper.now()
                                        val summary = res.metrics.joinToString(" | ") { "${it.label}: ${it.valueCm} سم" }
                                        lifecycleScope.launch {
                                            dao.insert(
                                                PatternRecordEntity(
                                                    clientName = clientName,
                                                    patternTypeName = type.name,
                                                    patternTypeTitleAr = type.titleAr,
                                                    gregorianDate = dates.gregorian,
                                                    hijriDate = dates.hijri,
                                                    bustCm = m.bustCm,
                                                    waistCm = m.waistCm,
                                                    hipCm = m.hipCm,
                                                    shoulderWidthCm = m.shoulderWidthCm,
                                                    garmentLengthCm = m.garmentLengthCm,
                                                    sleeveLengthCm = m.sleeveLengthCm,
                                                    neckCm = m.neckCm,
                                                    seamAllowanceCm = m.seamAllowanceCm,
                                                    fabricTypeAr = m.fabricType.titleAr,
                                                    fabricMeters = res.recommendedFabricMeters,
                                                    easeTitleAr = m.easeLevel.titleAr,
                                                    summaryMetricsText = summary,
                                                    notes = notes
                                                )
                                            )
                                        }
                                    }
                                )
                                2 -> HistoryScreen(
                                    records = records,
                                    onReuseRecord = { rec ->
                                        prefillRecord = rec
                                        currentTab = 1
                                    },
                                    onDelete = { record ->
                                        lifecycleScope.launch { dao.delete(record) }
                                    },
                                    onToggleStatus = { record ->
                                        val next = when (record.status) {
                                            "قيد التفصيل" -> "تم القص"
                                            "تم القص" -> "مكتمل"
                                            else -> "قيد التفصيل"
                                        }
                                        lifecycleScope.launch { dao.update(record.copy(status = next)) }
                                    }
                                )
                                3 -> GuideScreen()
                            }
                        }
                    }
                }
            }
        }
    }
}
