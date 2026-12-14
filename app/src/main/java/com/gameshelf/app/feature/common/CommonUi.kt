package com.gameshelf.app.feature.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PageTitle(title: String, subtitle: String, accent: Color) {
    Column(modifier = Modifier.padding(bottom = 18.dp)) {
        Text(
            title,
            color = Color.White,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )
        Text(subtitle, color = accent, fontSize = 13.sp)
    }
}

@Composable
fun SummaryCard(
    title: String,
    value: String,
    accent: Color,
    surface: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(surface, RoundedCornerShape(16.dp))
            .padding(13.dp)
    ) {
        Text(
            value,
            color = accent,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(title, color = Color.LightGray, fontSize = 11.sp)
    }
}

@Composable
fun StatsLine(title: String, count: Int, accent: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = Color.LightGray)
        Text(count.toString(), color = accent, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SettingsSection(title: String) {
    Text(
        title,
        color = Color.White,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 10.dp, bottom = 8.dp)
    )
}

@Composable
fun SettingSwitch(
    title: String,
    checked: Boolean,
    accent: Color,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            color = Color.White,
            modifier = Modifier.weight(1f),
            fontSize = 14.sp
        )

        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = accent,
                checkedTrackColor = accent.copy(alpha = 0.35f)
            )
        )
    }
}

@Composable
fun EmptyMessage(title: String, subtitle: String, accent: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.SportsEsports,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(45.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(title, color = Color.White, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Color.Gray, fontSize = 12.sp)
    }
}
