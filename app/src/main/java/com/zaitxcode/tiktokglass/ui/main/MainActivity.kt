package com.zaitxcode.tiktokglass.ui.main

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaitxcode.tiktokglass.R
import com.zaitxcode.tiktokglass.ui.miuix.*
import com.zaitxcode.tiktokglass.ui.settings.SettingsActivity
import com.zaitxcode.tiktokglass.ui.theme.TikTokGlassTheme
import com.zaitxcode.tiktokglass.utils.AppRestartHelper

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TikTokGlassTheme {
                androidx.compose.material3.Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.ui.graphics.Color.Black
                ) {
                    MainScreen()
                }
            }
        }
    }
    
    private fun enableEdgeToEdge() {
        window.setStatusBarColor(Color.Transparent.toArgb())
        window.setNavigationBarColor(Color.Transparent.toArgb())
        window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
    }
}

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Miuix Header with Logo
        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                painterResource(id = R.mipmap.ic_launcher).let { painter ->
                    Image(
                        painter = painter,
                        contentDescription = "TikTokGlass Logo",
                        modifier = Modifier.size(100.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                androidx.compose.material3.Text(
                    text = "TikTokGlass",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MiuixColors.HyperBlue
                )
                
                androidx.compose.material3.Text(
                    text = "Xiaomi HyperOS (Miuix) Floating Glass Bar",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MiuixColors.HyperBlue
                )
            }
        }

        // Miuix Feature Cards
        MiuixCard(title = "Liquid Glass Engine") {
            MiuixItem(
                label = "iOS 26 & HyperOS Glass",
                description = "Soft blur, specular highlights, lens refraction and dynamic tint background",
                trailing = {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = MiuixColors.HyperBlue
                    )
                }
            )
        }
        
        MiuixCard(title = "Floating Bottom Navigation Bar") {
            MiuixItem(
                label = "Capsule & Pill Bar",
                description = "Smooth spring physics tab switching, shrink on scroll down, drag to switch tabs",
                trailing = {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        tint = MiuixColors.HyperBlue
                    )
                }
            )
        }
        
        MiuixCard(title = "Supported Apps") {
            MiuixItem(
                label = "TikTok & Douyin",
                description = "TikTok Global (musically, trill) & Douyin (aweme, lite, speed)",
                trailing = {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.Info,
                        tint = MiuixColors.HyperBlue,
                        contentDescription = null
                    )
                }
            )
        }
        
        // Miuix Action Buttons
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MiuixButton(
                text = "Open Settings",
                onClick = {
                    val intent = Intent(context, SettingsActivity::class.java)
                    context.startActivity(intent)
                },
                icon = Icons.Default.Settings,
                isPrimary = true
            )
            
            MiuixButton(
                text = "Restart TikTok / Douyin",
                onClick = {
                    AppRestartHelper.restartTikTokApps(context)
                },
                icon = Icons.Default.Refresh,
                isPrimary = false
            )
        }

        // Footer Status
        MiuixCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                androidx.compose.material3.Text(
                    text = "Requires: Android 13+, Root, LSPosed/Vector (API 102)",
                    fontSize = 12.sp,
                    color = MiuixColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
                androidx.compose.material3.Text(
                    text = "HyperOS (Miuix) Design • Not affiliated with TikTok or ByteDance",
                    fontSize = 11.sp,
                    color = MiuixColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
