package com.example.booklibrary.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.booklibrary.ui.components.NavigationDrawerContent
import com.example.booklibrary.viewmodel.AuthViewModel
import com.example.booklibrary.viewmodel.ProfileViewModel
import com.example.booklibrary.viewmodel.BookViewModel
import com.example.booklibrary.repository.StorageRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel,
    onSignOut: () -> Unit,
    onNavigate: (String) -> Unit,
    currentRoute: String?,
    profileViewModel: ProfileViewModel = viewModel(),
    bookViewModel: BookViewModel? = null
) {
    val profileUiState by profileViewModel.uiState.collectAsState()
    val profile = profileUiState.profile
    
    var fullName by remember(profile) { mutableStateOf(profile?.fullName ?: "") }
    var age by remember(profile) { mutableStateOf(profile?.age?.toString() ?: "") }
    var gender by remember(profile) { mutableStateOf(profile?.gender ?: "") }
    var email by remember(profile) { mutableStateOf(profile?.email ?: authViewModel.getCurrentUser()?.email ?: "") }
    var photoUrl by remember(profile) { mutableStateOf(profile?.photoUrl ?: "") }
    
    var showSignOutDialog by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var isUploadingPhoto by remember { mutableStateOf(false) }
    var hasJustSaved by remember { mutableStateOf(false) }
    
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val storageRepository = remember { StorageRepository() }
    val scrollState = rememberScrollState()
    
    // Load profile when screen appears
    LaunchedEffect(Unit) {
        profileViewModel.loadProfile()
    }
    
    // Update local state when profile changes
    LaunchedEffect(profile) {
        profile?.let {
            fullName = it.fullName
            age = it.age.toString()
            gender = it.gender
            email = it.email
            photoUrl = it.photoUrl
        }
    }
    
    // Photo Picker
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedPhotoUri = it
            scope.launch {
                isUploadingPhoto = true
                val result = storageRepository.uploadImageFile(it)
                result.onSuccess { url ->
                    photoUrl = url
                    isUploadingPhoto = false
                }.onFailure { e ->
                    isUploadingPhoto = false
                }
            }
        }
    }
    
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            NavigationDrawerContent(
                currentRoute = currentRoute,
                onItemClick = { route ->
                    scope.launch { drawerState.close() }
                    onNavigate(route)
                },
                onClose = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("📚", style = MaterialTheme.typography.titleLarge)
                            Text("Profile", style = MaterialTheme.typography.titleLarge)
                        }
                    },
                    actions = {
                        if (!showEditProfile) {
                            IconButton(onClick = { showEditProfile = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Profile")
                            }
                        }
                    }
                )
            }
        ) { padding ->
            if (profileUiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Profile Photo
                    Box {
                        if (photoUrl.isNotBlank()) {
                            AsyncImage(
                                model = photoUrl,
                                contentDescription = "Profile Photo",
                                modifier = Modifier
                                    .size(120.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile Photo",
                                modifier = Modifier.size(120.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        if (showEditProfile) {
                            FloatingActionButton(
                                onClick = { imagePickerLauncher.launch("image/*") },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(40.dp),
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                if (isUploadingPhoto) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.PhotoCamera,
                                        contentDescription = "Change Photo",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                    
                    // Profile Information
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Full Name
                            if (showEditProfile) {
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it },
                                    label = { Text("Full Name") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    leadingIcon = {
                                        Icon(Icons.Default.Person, contentDescription = null)
                                    },
                                    enabled = !profileUiState.isSaving
                                )
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Full Name",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = fullName.ifBlank { "Not set" },
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                }
                                Divider()
                            }
                            
                            // Age
                            if (showEditProfile) {
                                OutlinedTextField(
                                    value = age,
                                    onValueChange = { age = it.filter { char -> char.isDigit() } },
                                    label = { Text("Age") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                        keyboardType = KeyboardType.Number
                                    ),
                                    leadingIcon = {
                                        Icon(Icons.Default.CalendarToday, contentDescription = null)
                                    },
                                    enabled = !profileUiState.isSaving
                                )
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Age",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = if (age.toIntOrNull() != null && age.toInt() > 0) age else "Not set",
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                }
                                Divider()
                            }
                            
                            // Gender
                            if (showEditProfile) {
                                var expandedGender by remember { mutableStateOf(false) }
                                ExposedDropdownMenuBox(
                                    expanded = expandedGender,
                                    onExpandedChange = { expandedGender = !expandedGender }
                                ) {
                                    OutlinedTextField(
                                        readOnly = true,
                                        value = gender.ifBlank { "Select Gender" },
                                        onValueChange = {},
                                        label = { Text("Gender") },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor(),
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGender)
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Default.Person, contentDescription = null)
                                        },
                                        enabled = !profileUiState.isSaving
                                    )
                                    ExposedDropdownMenu(
                                        expanded = expandedGender,
                                        onDismissRequest = { expandedGender = false }
                                    ) {
                                        listOf("Male", "Female", "Other").forEach { gen ->
                                            DropdownMenuItem(
                                                text = { Text(gen) },
                                                onClick = {
                                                    gender = gen
                                                    expandedGender = false
                                                }
                                            )
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Gender",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = gender.ifBlank { "Not set" },
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                }
                                Divider()
                            }
                            
                            // Email
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Email",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = email.ifBlank { "Not set" },
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }
                    }
                    
                    // Edit Profile Actions
                    if (showEditProfile) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    showEditProfile = false
                                    // Reset to original values
                                    profile?.let {
                                        fullName = it.fullName
                                        age = it.age.toString()
                                        gender = it.gender
                                        email = it.email
                                        photoUrl = it.photoUrl
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                enabled = !profileUiState.isSaving
                            ) {
                                Text("Cancel")
                            }
                            Button(
                                onClick = {
                                    val updatedProfile = profile?.copy(
                                        fullName = fullName.trim(),
                                        age = age.toIntOrNull() ?: 0,
                                        gender = gender.trim(),
                                        email = email.trim(),
                                        photoUrl = photoUrl
                                    ) ?: com.example.booklibrary.data.UserProfile(
                                        userId = authViewModel.getCurrentUser()?.uid ?: "",
                                        fullName = fullName.trim(),
                                        age = age.toIntOrNull() ?: 0,
                                        gender = gender.trim(),
                                        email = email.trim(),
                                        photoUrl = photoUrl
                                    )
                                    hasJustSaved = true
                                    profileViewModel.saveProfile(updatedProfile)
                                },
                                modifier = Modifier.weight(1f),
                                enabled = !profileUiState.isSaving
                            ) {
                                if (profileUiState.isSaving) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Text("Save")
                                }
                            }
                        }
                        
                        // Show error message
                        profileUiState.errorMessage?.let { error ->
                            Text(
                                text = error,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                        
                        // Auto close edit mode on successful save
                        LaunchedEffect(profileUiState.isSaving, profileUiState.errorMessage, hasJustSaved) {
                            if (hasJustSaved && !profileUiState.isSaving && profileUiState.errorMessage == null) {
                                // Reload profile to get updated data
                                profileViewModel.loadProfile()
                                showEditProfile = false
                                hasJustSaved = false
                            } else if (hasJustSaved && profileUiState.errorMessage != null) {
                                hasJustSaved = false
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Sign Out Button
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        onClick = { showSignOutDialog = true },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Sign Out",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Icon(
                                imageVector = Icons.Default.Logout,
                                contentDescription = "Sign Out",
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
        
        // Sign Out Confirmation Dialog
        if (showSignOutDialog) {
            AlertDialog(
                onDismissRequest = { showSignOutDialog = false },
                title = { Text("Sign Out") },
                text = { Text("Are you sure you want to sign out?") },
                confirmButton = {
                    TextButton(onClick = {
                        authViewModel.signOut()
                        onSignOut()
                        showSignOutDialog = false
                    }) {
                        Text("Sign Out", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSignOutDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

