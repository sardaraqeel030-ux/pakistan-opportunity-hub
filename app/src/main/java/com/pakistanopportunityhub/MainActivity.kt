
package com.pakistanopportunityhub

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.google.firebase.firestore.FirebaseFirestore

data class Opportunity(
    val id: String = "",
    val title: String = "",
    val category: String = "",
    val organization: String = "",
    val province: String = "",
    val education: String = "",
    val description: String = "",
    val officialUrl: String = "",
    val sourceUrl: String = ""
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OpportunityApp(
                onOpenUrl = { url ->
                    try {
                        startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        )
                    } catch (_: Exception) {
                    }
                }
            )
        }
    }
}

@Composable
fun OpportunityApp(onOpenUrl: (String) -> Unit) {
    val navy = Color(0xFF102A43)
    val green = Color(0xFF16845B)

    val categories = listOf(
        "Jobs", "Scholarships", "Internships", "Admissions"
    )

    var selected by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }
    var opportunities by remember { mutableStateOf<List<Opportunity>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var selectedOpportunity by remember { mutableStateOf<Opportunity?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseFirestore.getInstance()
            .collection("opportunities")
            .whereEqualTo("status", "published")
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) {
                    error = exception.message ?: "Unable to load data"
                    loading = false
                } else {
                    opportunities = snapshot?.documents?.map { doc ->
                        Opportunity(
                            id = doc.id,
                            title = doc.getString("title") ?: "",
                            category = doc.getString("category") ?: "",
                            organization = doc.getString("organization") ?: "",
                            province = doc.getString("province") ?: "",
                            education = doc.getString("education") ?: "",
                            description = doc.getString("description") ?: "",
                            officialUrl = doc.getString("officialUrl") ?: "",
                            sourceUrl = doc.getString("sourceUrl") ?: ""
                        )
                    } ?: emptyList()
                    error = ""
                    loading = false
                }
            }

        onDispose {
            listener.remove()
        }
    }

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

            if (selectedOpportunity != null) {
                val opportunity = selectedOpportunity!!

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text(
                        "← Back",
                        color = green,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { selectedOpportunity = null }
                            .padding(vertical = 12.dp)
                    )

                    Text(
                        opportunity.title,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = navy
                    )

                    Text(
                        opportunity.category,
                        color = green,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text("Organization", fontWeight = FontWeight.Bold)
                    Text(opportunity.organization)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Province", fontWeight = FontWeight.Bold)
                    Text(opportunity.province)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Education Required", fontWeight = FontWeight.Bold)
                    Text(opportunity.education)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Description", fontWeight = FontWeight.Bold)
                    Text(opportunity.description)

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val url = opportunity.officialUrl
                            if (url.startsWith("https://") || url.startsWith("http://")) {
                                onOpenUrl(url)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = green
                        ),
                        enabled = opportunity.officialUrl.startsWith("https://") ||
                            opportunity.officialUrl.startsWith("http://")
                    ) {
                        Text("Apply Now")
                    }

                    if (opportunity.sourceUrl.isNotBlank()) {
                        TextButton(
                            onClick = {
                                val url = opportunity.sourceUrl
                                if (url.startsWith("https://") || url.startsWith("http://")) {
                                    onOpenUrl(url)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("View Source")
                        }
                    }
                }
            } else {
                ScrollableTabRow(
                    selectedTabIndex =
                        if (selected == "All") 0
                        else categories.indexOf(selected) + 1,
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
                            placeholder = {
                                Text("Search opportunities")
                            },
                            singleLine = true
                        )
                    }

                    item {
                        Text(
                            "Latest Opportunities",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (loading) {
                        item {
                            CircularProgressIndicator()
                            Text("Loading opportunities...")
                        }
                    } else if (error.isNotEmpty()) {
                        item {
                            Text(error, color = Color.Red)
                        }
                    } else {
                        val filtered = opportunities.filter {
                            (selected == "All" ||
                                it.category.equals(selected, true)) &&
                                (
                                    it.title.contains(search, true) ||
                                    it.organization.contains(search, true) ||
                                    it.province.contains(search, true)
                                )
                        }

                        if (filtered.isEmpty()) {
                            item {
                                Text(
                                    "No opportunities found.",
                                    color = Color.Gray
                                )
                            }
                        } else {
                            items(filtered) { opportunity ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedOpportunity = opportunity
                                        },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color.White
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement =
                                            Arrangement.spacedBy(7.dp)
                                    ) {
                                        Text(
                                            opportunity.title,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = navy
                                        )

                                        Text(
                                            opportunity.category,
                                            color = green,
                                            fontWeight = FontWeight.SemiBold
                                        )

                                        Text("Organization: ${opportunity.organization}")
                                        Text("Province: ${opportunity.province}")
                                        Text("Education: ${opportunity.education}")

                                        Text(
                                            "View Details →",
                                            color = green,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
