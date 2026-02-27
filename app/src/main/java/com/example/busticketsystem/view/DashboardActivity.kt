package com.example.busticketsystem.view

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.busticketsystem.R
import com.example.busticketsystem.model.UserModel
import com.example.busticketsystem.repository.UserRepoImpl
import com.example.busticketsystem.ui.theme.BusTicketSystemTheme
import com.example.busticketsystem.viewmodel.UserViewModel

// Dummy Data Class for UI
data class BusRoute(
    val busName: String,
    val departureTime: String,
    val source: String,
    val destination: String,
    val price: String
)

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BusTicketSystemTheme {
                DashboardScreen()
            }
        }
    }
}

@Composable
fun DashboardScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val myBookings = remember { mutableStateListOf<BusRoute>() }
    
    val context = LocalContext.current
    val userViewModel = remember { UserViewModel(UserRepoImpl()) }
    
    // Fetch current user data
    LaunchedEffect(Unit) {
        val currentUser = userViewModel.getCurrentUser()
        currentUser?.uid?.let { userViewModel.getUserById(it) }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.List, contentDescription = "My Bookings") },
                    label = { Text("My Bookings") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> HomeScreen(myBookings, userViewModel)
                1 -> MyBookingsScreen(myBookings)
                2 -> ProfileScreen(userViewModel)
            }
        }
    }
}

@Composable
fun HomeScreen(myBookings: SnapshotStateList<BusRoute>, viewModel: UserViewModel) {
    val context = LocalContext.current
    val user by viewModel.users.observeAsState()
    
    val gradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF1E3C72), Color(0xFF2A5298))
    )

    var searchQuery by remember { mutableStateOf("") }

    val allRoutes = remember {
        listOf(
            BusRoute("Express Liner", "08:00 AM", "Kathmandu", "Pokhara", "Rs. 1200"),
            BusRoute("Super Deluxe", "10:30 AM", "Kathmandu", "Chitwan", "Rs. 900"),
            BusRoute("Night Queen", "07:00 PM", "Kathmandu", "Butwal", "Rs. 1500"),
            BusRoute("Yatra Travels", "06:00 AM", "Pokhara", "Kathmandu", "Rs. 1100"),
            BusRoute("Sajha Yatayat", "09:00 AM", "Kathmandu", "Lumbini", "Rs. 1300")
        )
    }

    val filteredRoutes = remember(searchQuery) {
        allRoutes.filter {
            it.busName.contains(searchQuery, ignoreCase = true) ||
            it.source.contains(searchQuery, ignoreCase = true) ||
            it.destination.contains(searchQuery, ignoreCase = true)
        }
    }

    val isAnyBusBooked = myBookings.isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "Welcome, ${user?.firstName ?: "Traveler"}!",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Where are you going today?",
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search by bus name, city...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = Color.Transparent,
                focusedBorderColor = Color.Transparent
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (searchQuery.isEmpty()) "Available Routes" else "Search Results",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (filteredRoutes.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(top = 40.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Text(
                    text = "No routes found for \"$searchQuery\"",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 16.sp
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(filteredRoutes) { route ->
                    val isThisBusBooked = myBookings.any { it.busName == route.busName }

                    BusRouteCard(
                        route = route,
                        isBooked = isThisBusBooked,
                        enabled = !isAnyBusBooked
                    ) {
                        myBookings.add(route)
                        Toast.makeText(context, "Ticket Booked: ${route.busName}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}

@Composable
fun BusRouteCard(
    route: BusRoute, 
    isBooked: Boolean, 
    enabled: Boolean, 
    onBookClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = route.busName, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(text = route.price, color = Color(0xFF1E3C72), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = route.source, color = Color.Gray)
                Text(text = " → ", color = Color.Gray)
                Text(text = route.destination, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Departs: ${route.departureTime}", fontSize = 14.sp, color = Color.DarkGray)
            
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onBookClick,
                enabled = enabled,
                modifier = Modifier.align(Alignment.End),
                shape = RoundedCornerShape(8.dp),
                colors = if (isBooked) 
                    ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50),
                        disabledContainerColor = Color(0xFF4CAF50),
                        disabledContentColor = Color.White
                    ) 
                else 
                    ButtonDefaults.buttonColors()
            ) {
                Text(if (isBooked) "Booked" else "Book Now")
            }
        }
    }
}

@Composable
fun MyBookingsScreen(myBookings: SnapshotStateList<BusRoute>) {
    val context = LocalContext.current
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "My Bookings",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (myBookings.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No booking history yet.", fontSize = 18.sp, color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(myBookings) { booking ->
                    BookingItemCard(booking) {
                        myBookings.remove(booking)
                        Toast.makeText(context, "Booking Cancelled", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}

@Composable
fun BookingItemCard(booking: BusRoute, onDeleteClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = booking.busName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = "${booking.source} to ${booking.destination}", color = Color.DarkGray)
                Text(text = "Time: ${booking.departureTime}", fontSize = 14.sp, color = Color.Gray)
                Text(text = "Status: Confirmed", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
            }
            
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Booking",
                    tint = Color(0xFFFF5252)
                )
            }
        }
    }
}

@Composable
fun ProfileScreen(viewModel: UserViewModel) {
    val user by viewModel.users.observeAsState()
    val context = LocalContext.current
    val activity = context as Activity
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val gradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF1E3C72), Color(0xFF2A5298))
    )

    if (showEditDialog && user != null) {
        EditProfileDialog(
            user = user!!,
            onDismiss = { showEditDialog = false },
            onSave = { updatedUser ->
                viewModel.updateProfile(updatedUser.userId, updatedUser) { success, message ->
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    if (success) {
                        showEditDialog = false
                        viewModel.getUserById(updatedUser.userId) // Refresh data
                    }
                }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Account") },
            text = { Text("Are you sure you want to delete your account? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val userId = user?.userId ?: ""
                        viewModel.deleteUser(userId) { success, message ->
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                            if (success) {
                                val sharedPreferences = context.getSharedPreferences("LoginPrefs", Context.MODE_PRIVATE)
                                sharedPreferences.edit().clear().apply()
                                context.startActivity(Intent(context, Login::class.java))
                                activity.finish()
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
    ) {
        // Top Header Section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(gradient)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = "Profile Picture",
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(8.dp),
                        contentScale = ContentScale.Fit
                    )
                    Surface(
                        modifier = Modifier.size(32.dp).clickable { showEditDialog = true },
                        shape = CircleShape,
                        color = Color(0xFF2196F3),
                        tonalElevation = 4.dp
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = Color.White,
                            modifier = Modifier.padding(6.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "${user?.firstName ?: "Loading..."} ${user?.lastName ?: ""}",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = user?.email ?: "",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
            }
        }

        // Stats Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .offset(y = (-30).dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ProfileStatItem("Bookings", "12")
                Divider(modifier = Modifier.width(1.dp).height(40.dp))
                ProfileStatItem("Rewards", "450")
                Divider(modifier = Modifier.width(1.dp).height(40.dp))
                ProfileStatItem("Status", "Gold")
            }
        }

        // Options List
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Account Information",
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            ProfileOptionItem(Icons.Default.Person, "Personal Details", user?.dob ?: "Not set")
            ProfileOptionItem(Icons.Default.Email, "Email Address", user?.email ?: "")
            ProfileOptionItem(Icons.Default.Face, "Gender", user?.gender ?: "Not specified")
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = {
                    val sharedPreferences = context.getSharedPreferences("LoginPrefs", Context.MODE_PRIVATE)
                    sharedPreferences.edit().clear().apply()
                    context.startActivity(Intent(context, Login::class.java))
                    activity.finish()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Out", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { showDeleteDialog = true },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Delete Account", fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun EditProfileDialog(
    user: UserModel,
    onDismiss: () -> Unit,
    onSave: (UserModel) -> Unit
) {
    var firstName by remember { mutableStateOf(user.firstName) }
    var lastName by remember { mutableStateOf(user.lastName) }
    var dob by remember { mutableStateOf(user.dob) }
    var gender by remember { mutableStateOf(user.gender) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = firstName, onValueChange = { firstName = it }, label = { Text("First Name") })
                OutlinedTextField(value = lastName, onValueChange = { lastName = it }, label = { Text("Last Name") })
                OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("Date of Birth") })
                OutlinedTextField(value = gender, onValueChange = { gender = it }, label = { Text("Gender") })
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(user.copy(firstName = firstName, lastName = lastName, dob = dob, gender = gender))
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ProfileStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E3C72))
        Text(text = label, fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
fun ProfileOptionItem(icon: ImageVector, title: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFE3F2FD)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = Color(0xFF2196F3),
                modifier = Modifier.padding(8.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = title, fontSize = 12.sp, color = Color.Gray)
            Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.weight(1f))
        Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color.LightGray)
    }
}
