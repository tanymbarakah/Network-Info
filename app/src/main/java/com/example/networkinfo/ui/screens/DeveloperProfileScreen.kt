package com.example.networkinfo.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.networkinfo.data.DeveloperConfig
import com.example.networkinfo.ui.theme.*

@Composable
fun DeveloperProfileScreen(navController: NavController) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val profileResId = remember {
        context.resources.getIdentifier("developer_profile", "drawable", context.packageName)
    }

    fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TelecomDarkBackground)
            .statusBarsPadding()
    ) {
        // Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = TelecomSurface,
            tonalElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TelecomPrimary)
                }
                Text(
                    text = "Developer Profile",
                    color = TelecomTextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Circular Developer Profile Picture
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .clip(CircleShape)
                    .background(TelecomSurfaceVariant)
                    .border(BorderStroke(2.dp, TelecomPrimary), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (profileResId != 0) {
                    Image(
                        painter = painterResource(id = profileResId),
                        contentDescription = "Developer Portrait",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Fallback Avatar",
                        modifier = Modifier.size(64.dp),
                        tint = TelecomPrimary
                    )
                }
            }

            // Name & Title
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = DeveloperConfig.DEVELOPER_NAME,
                    color = TelecomTextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = DeveloperConfig.PROFESSIONAL_TITLE,
                    color = TelecomPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }

            // Glassmorphism Bio Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = TelecomSurface.copy(alpha = 0.75f)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "About",
                        color = TelecomPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = DeveloperConfig.DEVELOPER_BIO,
                        color = TelecomTextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    HorizontalDivider(color = TelecomSurfaceVariant)
                    Text(
                        text = DeveloperConfig.APP_ATTRIBUTION,
                        color = TelecomTextSecondary,
                        fontSize = 12.sp,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }

            // Social Links Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = TelecomSurface.copy(alpha = 0.75f)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Connect & Portfolio",
                        color = TelecomPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    SocialLinkRow(
                        icon = Icons.Default.Code,
                        label = "GitHub Repository",
                        onClick = { openUrl(DeveloperConfig.GITHUB_URL) }
                    )
                    SocialLinkRow(
                        icon = Icons.Default.Work,
                        label = "LinkedIn Profile",
                        onClick = { openUrl(DeveloperConfig.LINKEDIN_URL) }
                    )
                    SocialLinkRow(
                        icon = Icons.Default.Language,
                        label = "Personal Portfolio",
                        onClick = { openUrl(DeveloperConfig.PORTFOLIO_URL) }
                    )
                    SocialLinkRow(
                        icon = Icons.Default.Public,
                        label = "Facebook",
                        onClick = { openUrl(DeveloperConfig.FACEBOOK_URL) }
                    )
                    SocialLinkRow(
                        icon = Icons.Default.Share,
                        label = "Instagram",
                        onClick = { openUrl(DeveloperConfig.INSTAGRAM_URL) }
                    )
                }
            }
        }
    }
}

@Composable
fun SocialLinkRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        color = TelecomSurfaceVariant.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = TelecomPrimary, modifier = Modifier.size(20.dp))
            Text(text = label, color = TelecomTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TelecomTextSecondary, modifier = Modifier.size(18.dp))
        }
    }
}
