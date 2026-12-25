package com.pakistanopportunityhub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { OpportunityApp() }
    }
}

@Composable
fun OpportunityApp() {
    val navy = Color(0xFF102A43)
    val green = Color(0xFF16845B)
    val categories = listOf("Jobs", "Scholarships", "Internships", "Admissions")

    var selected by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF4F7F6))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(navy)
                    .padding(20.dp)
            ) {
                Text(
                    "Pakistan Opportunity Hub",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Jobs • Scholarships • Internships • Admissions",
                    color = Color.White,
                    fontSize = 13.sp
                )
            }

            ScrollableTabRow(
                selectedTabIndex = if (selected == "All") 0 else categories.indexOf(selected) + 1,
                containerColor = Color.White
            ) {
                (listOf("All") + categories).forEach { category ->
                    Tab(
                        selected = selected == category,
                        onClick = { selected = category },
                        text = { Text(category) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        "Find Your Next Opportunity",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = navy
                    )
                    Text(
                        "Explore opportunities across Pakistan.",
                        color = Color.Gray
                    )
                }

                item {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search opportunities") },
                        singleLine = true
                    )
                }

                item {
                    Text(
                        "Browse by Category",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(categories.filter {
                    (selected == "All" || selected == it) &&
                    it.contains(search, ignoreCase = true)
                }) { category ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                category,
                                modifier = Modifier.weight(1f),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 17.sp
                            )
                            Text("Explore", color = green)
                        }
                    }
                }

                item {
                    Text(
                        "Latest Opportunities",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Verified listings will appear here.",
                        color = Color.Gray
                    )
                }
            }
        }
    }
}
