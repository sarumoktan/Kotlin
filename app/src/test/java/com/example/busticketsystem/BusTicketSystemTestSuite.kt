package com.example.busticketsystem

import com.example.busticketsystem.model.UserModel
import com.example.busticketsystem.repository.UserRepo
import com.example.busticketsystem.view.BusRoute
import com.example.busticketsystem.viewmodel.UserViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.eq

class BusTicketSystemTestSuite {

    @Mock
    lateinit var repo: UserRepo

    private lateinit var viewModel: UserViewModel

    private val allRoutes = listOf(
        BusRoute("Express Liner", "08:00 AM", "Kathmandu", "Pokhara", "Rs. 1200"),
        BusRoute("Super Deluxe", "10:30 AM", "Kathmandu", "Chitwan", "Rs. 900"),
        BusRoute("Night Queen", "07:00 PM", "Kathmandu", "Butwal", "Rs. 1500")
    )

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        viewModel = UserViewModel(repo)
    }

    // --- 1. Login Success Test ---
    @Test
    fun login_Successful_ReturnsTrue() {
        val email = "test@example.com"
        val password = "password123"
        `when`(repo.login(eq(email), eq(password), any())).thenAnswer {
            val callback = it.getArgument<(Boolean, String) -> Unit>(2)
            callback.invoke(true, "Login Success")
        }
        var result = false
        viewModel.login(email, password) { success, _ -> result = success }
        assertEquals(true, result)
    }

    // --- 2. Login Failure Test ---
    @Test
    fun login_Failure_ReturnsFalse() {
        `when`(repo.login(any(), any(), any())).thenAnswer {
            val callback = it.getArgument<(Boolean, String) -> Unit>(2)
            callback.invoke(false, "Error")
        }
        var result = true
        viewModel.login("wrong", "wrong") { success, _ -> result = success }
        assertEquals(false, result)
    }

    // --- 3. Registration Test ---
    @Test
    fun register_Successful_ReturnsUid() {
        `when`(repo.register(any(), any(), any())).thenAnswer {
            val callback = it.getArgument<(Boolean, String, String) -> Unit>(2)
            callback.invoke(true, "Success", "uid_123")
        }
        var capturedUid = ""
        viewModel.register("new@test.com", "pass") { _, _, uid -> capturedUid = uid }
        assertEquals("uid_123", capturedUid)
    }

    // --- 4. Forget Password Success ---
    @Test
    fun forgetPassword_Successful_ReturnsSuccessMessage() {
        val email = "user@test.com"
        `when`(repo.forgetPassword(eq(email), any())).thenAnswer {
            val callback = it.getArgument<(Boolean, String) -> Unit>(1)
            callback.invoke(true, "Link Sent")
        }
        var msg = ""
        viewModel.forgetPassword(email) { _, m -> msg = m }
        assertEquals("Link Sent", msg)
    }

    // --- 5. Forget Password Failure ---
    @Test
    fun forgetPassword_Failure_ReturnsErrorMessage() {
        `when`(repo.forgetPassword(any(), any())).thenAnswer {
            val callback = it.getArgument<(Boolean, String) -> Unit>(1)
            callback.invoke(false, "User not found")
        }
        var msg = ""
        viewModel.forgetPassword("invalid@test.com") { _, m -> msg = m }
        assertEquals("User not found", msg)
    }

    // --- 6. Update Profile Test ---
    @Test
    fun updateProfile_Successful_ReturnsSuccess() {
        val user = UserModel("1", "test@test.com", "Name")
        `when`(repo.updateProfile(any(), any(), any())).thenAnswer {
            val callback = it.getArgument<(Boolean, String) -> Unit>(2)
            callback.invoke(true, "Updated")
        }
        var result = ""
        viewModel.updateProfile("1", user) { _, m -> result = m }
        assertEquals("Updated", result)
    }

    // --- 7. Delete User Test ---
    @Test
    fun deleteUser_Successful_ReturnsTrue() {
        `when`(repo.deleteUser(any(), any())).thenAnswer {
            val callback = it.getArgument<(Boolean, String) -> Unit>(1)
            callback.invoke(true, "Deleted")
        }
        var successResult = false
        viewModel.deleteUser("123") { success, _ -> successResult = success }
        assertTrue(successResult)
    }

    // --- 8. Add User To Database Test ---
    @Test
    fun addUserToDatabase_Successful_ReturnsSuccess() {
        val user = UserModel("1", "test@test.com")
        `when`(repo.addUserToDatabase(any(), any(), any())).thenAnswer {
            val callback = it.getArgument<(Boolean, String) -> Unit>(2)
            callback.invoke(true, "Saved")
        }
        var message = ""
        viewModel.addUserToDatabase("1", user) { _, m -> message = m }
        assertEquals("Saved", message)
    }

    // --- 9. UserModel Data Integrity Test ---
    @Test
    fun userModel_toMap_containsCorrectEmail() {
        val user = UserModel(email = "check@test.com")
        val map = user.toMap()
        assertEquals("check@test.com", map["email"])
    }

    // --- 10. Search Filtering Logic Test ---
    @Test
    fun search_by_destination_returnsCorrectRoute() {
        val query = "Chitwan"
        val filtered = allRoutes.filter { it.destination.contains(query, true) }
        assertEquals(1, filtered.size)
        assertEquals("Super Deluxe", filtered[0].busName)
    }
}
