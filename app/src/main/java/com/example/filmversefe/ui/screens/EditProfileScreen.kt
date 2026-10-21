package com.example.filmversefe.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    onBackClick: () -> Unit = {},
    onSaveClick: (String, String, String, Boolean) -> Unit = { _, _, _, _ -> }
) {
    val context = LocalContext.current
    val userPrefs = remember { UserPreferences(context) }
    
    var username by remember { mutableStateOf(userPrefs.username ?: "Demo User") }
    var bio by remember { mutableStateOf("Movie enthusiast | Lover of cinema | Always discovering new stories") }
    var selectedTheme by remember { mutableStateOf("English") }
    var isPublicProfile by remember { mutableStateOf(true) }
    var profileImageUri by remember { mutableStateOf<Uri?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        profileImageUri = uri
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
            .verticalScroll(rememberScrollState())
    ) {
        // Top Navigation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 32.dp, bottom = 32.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
                    contentDescription = "Back",
                    tint = FilmverseOffWhite.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Text(
                text = "Edit Profile",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = FilmverseOffWhite.copy(alpha = 0.75f)
            )
            
            Spacer(modifier = Modifier.width(40.dp))
        }
        
        // Profile Photo Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .padding(bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(128.dp)
            ) {
                // Avatar with gradient border
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    FilmverseOffWhite.copy(alpha = 0.2f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(1.dp)
                ) {
                    if (profileImageUri != null) {
                        AsyncImage(
                            model = profileImageUri,
                            contentDescription = "Profile",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Color(0xFF1A1A1A)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "Avatar",
                                tint = FilmverseOffWhite.copy(alpha = 0.6f),
                                modifier = Modifier.size(64.dp)
                            )
                        }
                    }
                }
                
                // Camera button
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = (-4).dp, y = (-4).dp)
                        .clip(CircleShape)
                        .background(FilmverseOffWhite)
                        .clickable { imagePickerLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PhotoCamera,
                        contentDescription = "Change Photo",
                        tint = FilmverseMidnightBlack,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        
        // Form Fields
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            // Full Name
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Full Name",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FilmverseOffWhite.copy(alpha = 0.4f),
                    letterSpacing = 0.5.sp
                )
                TextField(
                    value = username,
                    onValueChange = { username = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = LocalTextStyle.current.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Light,
                        color = FilmverseOffWhite,
                        letterSpacing = 0.5.sp
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = FilmverseOffWhite.copy(alpha = 0.3f),
                        unfocusedIndicatorColor = FilmverseOffWhite.copy(alpha = 0.1f),
                        cursorColor = FilmverseOffWhite
                    ),
                    placeholder = {
                        Text(
                            text = "Enter your name",
                            color = FilmverseOffWhite.copy(alpha = 0.3f)
                        )
                    },
                    singleLine = true
                )
            }
            
            // Bio
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Bio",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FilmverseOffWhite.copy(alpha = 0.4f),
                    letterSpacing = 0.5.sp
                )
                TextField(
                    value = bio,
                    onValueChange = { bio = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    textStyle = LocalTextStyle.current.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Light,
                        color = FilmverseOffWhite.copy(alpha = 0.7f),
                        lineHeight = 22.sp
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = FilmverseOffWhite.copy(alpha = 0.3f),
                        unfocusedIndicatorColor = FilmverseOffWhite.copy(alpha = 0.1f),
                        cursorColor = FilmverseOffWhite
                    ),
                    placeholder = {
                        Text(
                            text = "Tell us about your cinematic taste...",
                            color = FilmverseOffWhite.copy(alpha = 0.3f)
                        )
                    },
                    maxLines = 4
                )
            }
            
            // Language and Profile Visibility Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Language Preference
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Language",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FilmverseOffWhite.copy(alpha = 0.4f),
                        letterSpacing = 0.5.sp
                    )
                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(
                            onClick = { 
                                selectedTheme = if (selectedTheme == "English") "Indonesian" else "English"
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(0.dp),
                            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 0.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedTheme,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Light,
                                    color = FilmverseOffWhite
                                )
                                Icon(
                                    imageVector = Icons.Filled.ExpandMore,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = FilmverseOffWhite.copy(alpha = 0.4f)
                                )
                            }
                        }
                    }
                }
                
                // Profile Visibility
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Visibility",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FilmverseOffWhite.copy(alpha = 0.4f),
                        letterSpacing = 0.5.sp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Public",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Light,
                            color = FilmverseOffWhite
                        )
                        Switch(
                            checked = isPublicProfile,
                            onCheckedChange = { isPublicProfile = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = FilmverseOffWhite,
                                checkedTrackColor = FilmverseOffWhite.copy(alpha = 0.3f),
                                uncheckedThumbColor = FilmverseOffWhite.copy(alpha = 0.5f),
                                uncheckedTrackColor = FilmverseOffWhite.copy(alpha = 0.1f)
                            )
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(60.dp))

        // Save Button
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = {
                    if (isSaving) return@Button

                    isSaving = true
                    // Save to preferences
                    userPrefs.username = username
                    onSaveClick(username, bio, selectedTheme, isPublicProfile)

                    scope.launch {
                        delay(SAVE_DELAY_MS)
                        isSaving = false
                        onBackClick()
                    }
                },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FilmverseCrimsonRed,
                    contentColor = Color.White,
                    disabledContainerColor = FilmverseCrimsonRed.copy(alpha = 0.5f),
                    disabledContentColor = Color.White.copy(alpha = 0.7f)
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp
                )
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = "Save Changes",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/** Simulasi proses penyimpanan profil (ms). */
private const val SAVE_DELAY_MS = 500L
