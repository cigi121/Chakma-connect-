package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.UserProfileEntity
import com.example.ui.components.ChakmaPrimaryButton
import com.example.ui.theme.*

// Screen 5: Create Profile Step 1 (Basic Info)
@Composable
fun CreateProfileStep1Screen(
    currentProfile: UserProfileEntity?,
    onBackClick: () -> Unit,
    onNextClick: (UserProfileEntity) -> Unit
) {
    var fullName by remember { mutableStateOf(currentProfile?.fullName ?: "Rina Chakma") }
    var gender by remember { mutableStateOf(currentProfile?.gender ?: "Female") }
    var dob by remember { mutableStateOf(currentProfile?.dateOfBirth ?: "12 Mar 1996") }
    var maritalStatus by remember { mutableStateOf(currentProfile?.maritalStatus ?: "Widow") }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back", tint = TextPrimary)
                }
                Text("Complete Your Profile", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Text("Step 1 of 3", color = SecondaryPink, fontSize = 13.sp, modifier = Modifier.padding(start = 12.dp))

            Spacer(modifier = Modifier.height(24.dp))

            // Profile photo upload circle with camera icon
            Box(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.BottomEnd
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.linearGradient(listOf(PrimaryPurple, SecondaryPink))
                        )
                        .border(2.dp, SecondaryPink, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("RC", color = TextPrimary, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                }

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(SecondaryPink)
                        .clickable { /* upload photo */ },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = "Upload", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text("Full Name", color = TextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                modifier = Modifier.fillMaxWidth().testTag("fullname_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = SecondaryPink,
                    unfocusedBorderColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text("Gender", color = TextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(8.dp))

            // Gender Segmented Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("Male", "Female", "Others").forEach { option ->
                    val isSelected = gender == option
                    Button(
                        onClick = { gender = option },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(23.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) SecondaryPink else CardBackground
                        )
                    ) {
                        Text(option, color = TextPrimary, fontSize = 14.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Date of Birth", color = TextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))

            Card(
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(dob, color = TextPrimary, fontSize = 15.sp)
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Marital Status", color = TextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))

            var maritalExpanded by remember { mutableStateOf(false) }
            val maritalOptions = listOf("Widow", "Never Married", "Divorced", "Awaiting Divorce")

            Box {
                Card(
                    onClick = { maritalExpanded = true },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(maritalStatus, color = TextPrimary, fontSize = 15.sp)
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = TextSecondary)
                    }
                }

                DropdownMenu(
                    expanded = maritalExpanded,
                    onDismissRequest = { maritalExpanded = false },
                    modifier = Modifier.background(CardBackground)
                ) {
                    maritalOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option, color = TextPrimary) },
                            onClick = {
                                maritalStatus = option
                                maritalExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            var acceptedTerms by remember { mutableStateOf(true) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { acceptedTerms = !acceptedTerms }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = acceptedTerms,
                    onCheckedChange = { acceptedTerms = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = SecondaryPink,
                        uncheckedColor = TextSecondary
                    )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "I accept Chakma Connect Terms of Service and Privacy Policy",
                    color = TextPrimary,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            ChakmaPrimaryButton(
                text = "Next",
                onClick = {
                    if (acceptedTerms) {
                        val updated = (currentProfile ?: UserProfileEntity()).copy(
                            fullName = fullName,
                            gender = gender,
                            dateOfBirth = dob,
                            maritalStatus = maritalStatus
                        )
                        onNextClick(updated)
                    }
                }
            )

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// Screen 6: Create Profile Step 2 (Location & Occupation)
@Composable
fun CreateProfileStep2Screen(
    currentProfile: UserProfileEntity?,
    onBackClick: () -> Unit,
    onNextClick: (UserProfileEntity) -> Unit
) {
    var village by remember { mutableStateOf(currentProfile?.village ?: "Diyun") }
    var district by remember { mutableStateOf(currentProfile?.district ?: "Changlang") }
    var state by remember { mutableStateOf(currentProfile?.state ?: "Arunachal Pradesh") }
    var education by remember { mutableStateOf(currentProfile?.education ?: "Graduate") }
    var occupation by remember { mutableStateOf(currentProfile?.occupation ?: "Teacher") }
    var aboutMe by remember { mutableStateOf(currentProfile?.aboutMe ?: "I am a simple, honest and family oriented person.") }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back", tint = TextPrimary)
                }
                Text("Complete Your Profile", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Text("Step 2 of 3", color = SecondaryPink, fontSize = 13.sp, modifier = Modifier.padding(start = 12.dp))

            Spacer(modifier = Modifier.height(24.dp))

            Text("Village", color = TextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = village,
                onValueChange = { village = it },
                modifier = Modifier.fillMaxWidth().testTag("village_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("District", color = TextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = district,
                onValueChange = { district = it },
                modifier = Modifier.fillMaxWidth().testTag("district_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("State", color = TextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = state,
                onValueChange = { state = it },
                modifier = Modifier.fillMaxWidth().testTag("state_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Education", color = TextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = education,
                onValueChange = { education = it },
                modifier = Modifier.fillMaxWidth().testTag("education_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Occupation", color = TextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = occupation,
                onValueChange = { occupation = it },
                modifier = Modifier.fillMaxWidth().testTag("occupation_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("About Me", color = TextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = aboutMe,
                onValueChange = { aboutMe = it },
                modifier = Modifier.fillMaxWidth().height(100.dp).testTag("aboutme_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(32.dp))

            ChakmaPrimaryButton(
                text = "Next",
                onClick = {
                    val updated = (currentProfile ?: UserProfileEntity()).copy(
                        village = village,
                        district = district,
                        state = state,
                        education = education,
                        occupation = occupation,
                        aboutMe = aboutMe
                    )
                    onNextClick(updated)
                }
            )

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// Screen 7: Create Profile Step 3 (Add Photos)
@Composable
fun CreateProfileStep3PhotosScreen(
    onBackClick: () -> Unit,
    onFinishClick: () -> Unit
) {
    val photoColors = listOf("#8A2BE2", "#FF2E84", "#3498DB", "#9B59B6", "#E67E22", "#1ABC9C", "#2ECC71", "#E74C3C")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 24.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.height(40.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back", tint = TextPrimary)
                }
                Text("Add Photos", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Text("Step 3 of 3", color = SecondaryPink, fontSize = 13.sp, modifier = Modifier.padding(start = 12.dp))

            Spacer(modifier = Modifier.height(12.dp))

            Text("Add up to 10 photos", color = TextSecondary, fontSize = 14.sp)

            Spacer(modifier = Modifier.height(20.dp))

            // Photo Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(photoColors) { hex ->
                    val color = try { Color(android.graphics.Color.parseColor(hex)) } catch (e: Exception) { PrimaryPurple }
                    Card(
                        modifier = Modifier.aspectRatio(0.85f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.8f))
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(36.dp))
                        }
                    }
                }

                // Add photo tile
                item {
                    Card(
                        modifier = Modifier
                            .aspectRatio(0.85f)
                            .border(1.dp, SecondaryPink, RoundedCornerShape(12.dp))
                            .clickable { /* add */ },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = CardBackground)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Add, contentDescription = "Add", tint = SecondaryPink, modifier = Modifier.size(32.dp))
                        }
                    }
                }
            }

            Text(
                text = "You can add or remove later",
                color = TextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
            )

            ChakmaPrimaryButton(
                text = "Finish & Continue",
                onClick = onFinishClick
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
