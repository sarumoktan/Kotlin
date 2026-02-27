package com.example.busticketsystem.view

import android.app.DatePickerDialog
import android.content.Intent
import android.icu.util.Calendar
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.busticketsystem.R
import com.example.busticketsystem.model.UserModel
import com.example.busticketsystem.repository.UserRepoImpl
import com.example.busticketsystem.viewmodel.UserViewModel

class Registration : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { RegistrationBody() }
    }
}

@Composable
fun RegistrationBody() {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var termsAccepted by remember { mutabl  eStateOf(false) }

    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    
    // Initialize ViewModel
    val userViewModel = remember { UserViewModel(UserRepoImpl()) }

    val datePicker = DatePickerDialog(
        context,
        { _, y, m, d -> selectedDate = "$d/${m + 1}/$y" },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    val darkBlue = Color(0xFF1E3C72)

    Scaffold(containerColor = darkBlue) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            Text(
                text = "Sign Up",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 60.dp)
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.75f)
                    .background(darkBlue)
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {


                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = { Text("Email", color = Color.White.copy(0.7f)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(15.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF223F73),
                        unfocusedContainerColor = Color(0xFF223F73),
                        focusedBorderColor = Color(0xFF4F83CC),
                        unfocusedBorderColor = Color(0xFF4F83CC),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))


                OutlinedTextField(
                    value = selectedDate,
                    onValueChange = {},
                    enabled = false,
                    placeholder = { Text("dd/mm/yyyy", color = Color.White.copy(0.7f)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { datePicker.show() },
                    shape = RoundedCornerShape(15.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledContainerColor = Color(0xFF223F73),
                        disabledBorderColor = Color(0xFF4F83CC),
                        disabledTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))


                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = { Text("Password", color = Color.White.copy(0.7f)) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                painter = painterResource(
                                    if (passwordVisible)
                                        R.drawable.baseline_visibility_24
                                    else
                                        R.drawable.baseline_visibility_off_24
                                ),
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible)
                        VisualTransformation.None
                    else
                        PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(15.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF223F73),
                        unfocusedContainerColor = Color(0xFF223F73),
                        focusedBorderColor = Color(0xFF4F83CC),
                        unfocusedBorderColor = Color(0xFF4F83CC),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))


                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = termsAccepted,
                        onCheckedChange = { termsAccepted = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color(0xFF4F83CC),
                            uncheckedColor = Color.White
                        )
                    )
                    Text(
                        "I agree to terms & Conditions",
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))


                Button(
                    onClick = {
                        if (email.isEmpty() || password.isEmpty() || selectedDate.isEmpty()) {
                            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                        } else if (!termsAccepted) {
                            Toast.makeText(context, "Please agree to terms & conditions", Toast.LENGTH_LONG).show()
                        } else {
                            // Call Firebase Registration
                            userViewModel.register(email, password) { success, message, uid ->
                                if (success) {
                                    val model = UserModel(
                                        userId = uid,
                                        email = email,
                                        dob = selectedDate
                                    )
                                    // Save extra data to Realtime Database
                                    userViewModel.addUserToDatabase(uid, model) { dbSuccess, dbMessage ->
                                        if (dbSuccess) {
                                            Toast.makeText(context, "Account Created!", Toast.LENGTH_SHORT).show()
                                            context.startActivity(Intent(context, Login::class.java))
                                        } else {
                                            Toast.makeText(context, dbMessage, Toast.LENGTH_LONG).show()
                                        }
                                    }
                                } else {
                                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2A5298)
                    )
                ) {
                    Text("Sign Up", fontSize = 18.sp, color = Color.White)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    buildAnnotatedString {
                        append("Already have account? ")
                        withStyle(SpanStyle(color = Color(0xFF4F83CC))) {
                            append("Sign In")
                        }
                    },
                    color = Color.White,
                    modifier = Modifier.clickable {
                        context.startActivity(
                            Intent(context, Login::class.java)
                        )
                    }
                )
            }
        }
    }
}
