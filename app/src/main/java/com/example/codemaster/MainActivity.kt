package com.example.codemaster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codemaster.ui.theme.CodeMasterTheme

private val Ink = Color(0xFF21143D)
private val Purple = Color(0xFF7452C8)
private val Lavender = Color(0xFFF1ECFF)
private val MutedText = Color(0xFF777184)
private val PageBackground = Color(0xFFF8F7FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val displayName = intent.getStringExtra("display_name")
            ?.takeIf { it.isNotBlank() }
            ?: "Coder"

        setContent {
            CodeMasterTheme(dynamicColor = false) {
                CodeMasterHomeScreen(displayName = displayName)
            }
        }
    }
}

@Composable
fun CodeMasterHomeScreen(displayName: String) {
    Scaffold(
        containerColor = PageBackground,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "CODE MASTER",
                    color = Ink,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp
                )
                Surface(color = Lavender, shape = CircleShape) {
                    Text(
                        text = "CM",
                        color = Purple,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Ink)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "YOUR CODING ADVENTURE",
                        color = Color(0xFFD6C9FF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.3.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Welcome to Code Master, $displayName!",
                        color = Color.White,
                        fontSize = 25.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Learn coding step by step through fun challenges and games.",
                        color = Color(0xFFE2DDF0),
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "YOUR JOURNEY",
                            color = Color(0xFFD6C9FF),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "0 / 4 stages",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp),
                        color = Color(0xFF51456C),
                        shape = CircleShape
                    ) {}
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "LEARNING PATH",
                    color = Ink,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Four stages to build your coding skills.",
                    color = MutedText,
                    fontSize = 13.sp
                )
                StageCard(
                    number = "01",
                    title = "Variables",
                    description = "Build your character by putting different parts together.",
                    concept = "STORE INFORMATION",
                    accent = Color(0xFF7452C8)
                )
                StageCard(
                    number = "02",
                    title = "Conditionals",
                    description = "Guide your character through a maze using decisions.",
                    concept = "MAKE DECISIONS",
                    accent = Color(0xFF258B83)
                )
                StageCard(
                    number = "03",
                    title = "Loops",
                    description = "Use repeat blocks to complete actions more efficiently.",
                    concept = "REPEAT ACTIONS",
                    accent = Color(0xFFD18A32)
                )
                StageCard(
                    number = "04",
                    title = "Functions",
                    description = "Create reusable instructions to make things happen.",
                    concept = "REUSE CODE",
                    accent = Color(0xFFD05C79)
                )
            }

            Text(
                text = "Learn by creating. Improve with every challenge.",
                color = MutedText,
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun StageCard(
    number: String,
    title: String,
    description: String,
    concept: String,
    accent: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = accent.copy(alpha = 0.12f),
                shape = RoundedCornerShape(15.dp)
            ) {
                Text(
                    text = number,
                    color = accent,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 15.dp)
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            ) {
                Text(
                    text = concept,
                    color = accent,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = title,
                    color = Ink,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    color = MutedText,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CodeMasterHomePreview() {
    CodeMasterTheme(dynamicColor = false) {
        CodeMasterHomeScreen(displayName = "Coder")
    }
}
