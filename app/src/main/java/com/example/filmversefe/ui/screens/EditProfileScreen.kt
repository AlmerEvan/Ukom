package com.example.filmversefe.ui.screens

import android.net.Uri
import android.widget.Toast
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
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.ui.components.ButtonShimmerText
import com.example.filmversefe.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    onBackClick: () -> Unit = {},
    onSaveClick: (String, String, String, Boolean) -> Unit = { _, _, _, _ -> }
) {
    val context = LocalContext.current
    val userPrefs = remember { UserPreferences(context) }
    
    var username by remember { mutableStateOf(userPrefs.username ?: "Demo User") }
    var bio by remember { mutableStateOf(
        userPrefs.bio.let { if (it == "None") "" else it }
    ) }
    var selectedTheme by remember { mutableStateOf("English") }
    var isPublicProfile by remember { mutableStateOf(true) }
    var profileImageUri by remember { mutableStateOf<Uri?>(null) }
    // Existing remote avatar URL (from prefs), cleared if user picks new photo
    var existingAvatarUrl by remember { mutableStateOf(userPrefs.avatarUrl) }
    var isSaving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        profileImageUri = uri
        if (uri != null) existingAvatarUrl = null // local photo overrides remote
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
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = FilmverseOffWhite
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
                    } else if (!existingAvatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = existingAvatarUrl,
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
        
        Spacer(modifier = Modifier.height(32.dp))

        // Save Button (desain minimalis tanpa border, sama seperti tombol logout di Profile)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !isSaving) {
                    isSaving = true
                    val trimmedName = username.trim().ifBlank { userPrefs.username ?: "FilmVerse User" }
                    val trimmedBio = bio.trim().ifBlank { "None" }

                    // Immediate local update so UI transitions with latest state
                    userPrefs.username = trimmedName
                    userPrefs.bio = trimmedBio

                    scope.launch {
                        try {
                            val nameBody = trimmedName.toRequestBody("text/plain".toMediaTypeOrNull())
                            val bioBody = trimmedBio.toRequestBody("text/plain".toMediaTypeOrNull())

                            val avatarPart = profileImageUri?.let { uri ->
                                withContext(Dispatchers.IO) {
                                    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                                    if (bytes != null && bytes.isNotEmpty()) {
                                        val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
                                        val reqFile = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
                                        MultipartBody.Part.createFormData("avatar", "avatar.jpg", reqFile)
                                    } else null
                                }
                            }

                            // Perform real API call to update profile on backend & DB
                            val response = withContext(Dispatchers.IO) {
                                RetrofitClient.getAuthApiService().updateProfile(
                                    name = nameBody,
                                    bio = bioBody,
                                    avatar = avatarPart
                                )
                            }

                            val userDto = response.user
                            if (response.success && userDto != null) {
                                userPrefs.username = userDto.name
                                userPrefs.bio = userDto.bio ?: trimmedBio
                                if (!userDto.avatarUrl.isNullOrBlank()) {
                                    userPrefs.avatarUrl = userDto.avatarUrl
                                }
                                Toast.makeText(context, "Profil berhasil disimpan", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, response.message ?: "Profil disimpan secara lokal", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            // On network error, local prefs are already kept
                            Toast.makeText(context, "Disimpan lokal: ${e.localizedMessage ?: "Offline"}", Toast.LENGTH_SHORT).show()
                        } finally {
                            isSaving = false
                            onSaveClick(userPrefs.username ?: trimmedName, userPrefs.bio, selectedTheme, isPublicProfile)
                            onBackClick()
                        }
                    }
                }
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSaving) {
                ButtonShimmerText(
                    text = "Saving Changes...",
                    color = FilmverseOffWhite
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Save Changes",
                    tint = FilmverseOffWhite.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Save Changes",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Light,
                    color = FilmverseOffWhite,
                    letterSpacing = 0.5.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(60.dp))
    }
}

/** Simulasi proses penyimpanan profil (ms). */
private const val SAVE_DELAY_MS = 500L
