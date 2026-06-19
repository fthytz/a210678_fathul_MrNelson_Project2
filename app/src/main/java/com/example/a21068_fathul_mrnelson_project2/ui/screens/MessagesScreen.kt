package com.example.a21068_fathul_mrnelson_project2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.a21068_fathul_mrnelson_project2.navigation.Routes
import com.example.a21068_fathul_mrnelson_project2.ui.components.CustomBottomBar
import com.example.a21068_fathul_mrnelson_project2.viewmodel.UserViewModel

data class Message(val sender: String, val content: String, val time: String, val isMe: Boolean)
data class Conversation(val id: Int, val jobTitle: String, val company: String, val lastMessage: String, val messages: List<Message>)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagesScreen(navController: NavController, viewModel: UserViewModel) {
    val user by viewModel.userProfile.collectAsState()
    var selectedConversation by remember { mutableStateOf<Conversation?>(null) }

    val conversations = listOf(
        Conversation(
            id = 1,
            jobTitle = "Retail Assistant",
            company = "Mitsui Outlet",
            lastMessage = "Hi, can you tell me more about the shifts?",
            messages = listOf(
                Message("System", "You applied for Retail Assistant", "10:00 AM", false),
                Message("Me", "Hi, can you tell me more about the shifts?", "10:05 AM", true),
                Message("Mitsui Manager", "Sure! We have morning (8am-4pm) and evening (2pm-10pm) shifts.", "10:30 AM", false)
            )
        ),
        Conversation(
            id = 2,
            jobTitle = "Tea Barista",
            company = "ZUS Coffee",
            lastMessage = "Is there training provided?",
            messages = listOf(
                Message("Me", "Is there training provided?", "Yesterday", true),
                Message("ZUS Coffee", "Yes, we provide 2 days of paid training.", "Yesterday", false)
            )
        )
    )

    if (selectedConversation == null) {
        // List View
        Scaffold(
            topBar = {
                TopAppBar(title = { Text("Messages", fontWeight = FontWeight.Bold) })
            },
            bottomBar = { CustomBottomBar(navController) }
        ) { padding ->
            if (!user.isLoggedIn) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Log masuk untuk melihat mesej anda.", color = MaterialTheme.colorScheme.outline)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { navController.navigate(Routes.LOGIN) }) {
                            Text("Log Masuk")
                        }
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
                    items(conversations) { convo ->
                        ListItem(
                            modifier = Modifier.clickable { selectedConversation = convo },
                            headlineContent = { Text(convo.jobTitle, fontWeight = FontWeight.Bold) },
                            supportingContent = { Text(convo.lastMessage, maxLines = 1) },
                            overlineContent = { Text(convo.company) },
                            leadingContent = {
                                Box(
                                    modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(convo.company.take(1), fontWeight = FontWeight.Bold)
                                }
                            }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    }
                }
            }
        }
    } else {
        // Detail Chat View
        val convo = selectedConversation!!
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(convo.jobTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(convo.company, fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { selectedConversation = null }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            Column(modifier = Modifier.padding(padding).fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier.weight(1f).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(convo.messages) { msg ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = if (msg.isMe) Alignment.CenterEnd else Alignment.CenterStart
                        ) {
                            Surface(
                                color = if (msg.isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(
                                    topStart = 12.dp,
                                    topEnd = 12.dp,
                                    bottomStart = if (msg.isMe) 12.dp else 0.dp,
                                    bottomEnd = if (msg.isMe) 0.dp else 12.dp
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = msg.content,
                                        color = if (msg.isMe) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = msg.time,
                                        fontSize = 10.sp,
                                        color = if (msg.isMe) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.align(Alignment.End)
                                    )
                                }
                            }
                        }
                    }
                }
                
                // Mock Input Field
                Surface(tonalElevation = 2.dp) {
                    Row(
                        modifier = Modifier.padding(8.dp).fillMaxWidth().navigationBarsPadding(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = "",
                            onValueChange = {},
                            placeholder = { Text("Type a message...") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = {}, shape = CircleShape) {
                            Text("Send")
                        }
                    }
                }
            }
        }
    }
}

