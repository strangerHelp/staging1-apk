package com.strangerhelp.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.strangerhelp.app.ui.components.StrangerHelpHeader

@Composable
fun LandingScreen(onLoginClick: () -> Unit, onExploreClick: () -> Unit = onLoginClick) {
    val navy = Color(0xFF101828)
    val saffron = Color(0xFFF5A623)
    Column(
        Modifier.fillMaxSize().background(Color(0xFFFAF9F6))
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            StrangerHelpHeader(logoSize = 32.dp, textSize = 21.sp)
            TextButton(onClick = onLoginClick) { Text("Log in", color = navy) }
        }
        Surface(color = Color(0xFFFDF0D7), shape = RoundedCornerShape(50)) {
            Text("LOCAL TASKS. REAL PEOPLE.", Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                color = navy, style = MaterialTheme.typography.labelMedium)
        }
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("A little help.\nA lot closer.", style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold, color = navy)
            Text("Find someone nearby for the errands you can't get to. Or put your local knowledge to work.",
                style = MaterialTheme.typography.bodyLarge, color = Color(0xFF475467))
            Button(onClick = onExploreClick, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = navy)) {
                Icon(Icons.Outlined.Search, null)
                Spacer(Modifier.width(8.dp))
                Text("Browse tasks", fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(onClick = onLoginClick, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, navy)) {
                Text("Post a task", color = navy, fontWeight = FontWeight.SemiBold)
            }
            Text("Explore all locations. Choose nearby when you're ready.",
                style = MaterialTheme.typography.bodySmall, color = Color(0xFF667085))
        }
        HorizontalDivider(color = Color(0xFFE4E7EC))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("What could someone help with?", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold, color = navy)
            Text("Examples to get you started", style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF667085))
            ExampleTask(Icons.Outlined.Description, "Submit a document", "Drop off a form at a nearby office.", onExploreClick)
            ExampleTask(Icons.Outlined.LocalShipping, "Pick up a parcel", "Collect a package while you're in the area.", onExploreClick)
            ExampleTask(Icons.Outlined.PhotoCamera, "Check something locally", "Share a current photo or an on-site update.", onExploreClick)
        }
        Surface(color = navy, shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("From to-do to done.", color = Color.White,
                    style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                listOf("1" to "Describe the task and agree a budget.",
                    "2" to "Choose a helper and confirm the details.",
                    "3" to "Review the proof and confirm completion.").forEach { (number, detail) ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(number, color = saffron, fontWeight = FontWeight.Bold)
                        Text(detail, color = Color(0xFFEAECF0), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        Text("Your neighbourhood, a little more connected.", color = Color(0xFF667085),
            style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 16.dp))
    }
}

@Composable
private fun ExampleTask(icon: ImageVector, title: String, detail: String, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE4E7EC)),
        colors = CardDefaults.outlinedCardColors(containerColor = Color.White)) {
        Row(Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Color(0xFFB56A09), modifier = Modifier.size(28.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, fontWeight = FontWeight.SemiBold, color = Color(0xFF101828))
                Text(detail, style = MaterialTheme.typography.bodySmall, color = Color(0xFF667085))
            }
        }
    }
}
