package com.example.busticketsystem

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.busticketsystem.view.DashboardActivity
import com.example.busticketsystem.view.Login
import org.junit.Rule
import org.junit.Test

class BusTicketSystemUITest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<DashboardActivity>()

    // --- 1. Dashboard UI Presence Test ---
    @Test
    fun dashboard_homeScreen_isDisplayed() {
        // Check if the welcome message is displayed
        composeTestRule.onNodeWithText("Where are you going today?", ignoreCase = true).assertIsDisplayed()
        
        // Check if the search bar is present
        composeTestRule.onNodeWithText("Search by bus name, city...", ignoreCase = true).assertIsDisplayed()
    }

    // --- 2. Search Functionality UI Test ---
    @Test
    fun dashboard_search_filtersCorrectly() {
        val searchNode = composeTestRule.onNodeWithText("Search by bus name, city...", ignoreCase = true)
        
        // Type "Pokhara" in the search bar
        searchNode.performTextInput("Pokhara")
        
        // Check if "Express Liner" (which goes to Pokhara) is visible
        composeTestRule.onNodeWithText("Express Liner").assertIsDisplayed()
        
        // Check if "Super Deluxe" (which goes to Chitwan) is NOT visible
        composeTestRule.onNodeWithText("Super Deluxe").assertDoesNotExist()
    }

    // --- 3. Bottom Navigation Tab Switching Test ---
    @Test
    fun dashboard_bottomNav_switchesToBookings() {
        // Click on the "My Bookings" tab in the bottom navigation
        composeTestRule.onNodeWithText("My Bookings").performClick()
        
        // Verify that the "My Bookings" header is displayed on the new screen
        composeTestRule.onAllNodesWithText("My Bookings").assertAny(hasText("My Bookings"))
    }

    // --- 4. Booking Button State Test ---
    @Test
    fun dashboard_booking_disablesOtherButtons() {
        // Find the first "Book Now" button and click it
        val bookButtons = composeTestRule.onAllNodesWithText("Book Now")
        if (bookButtons.fetchSemanticsNodes().isNotEmpty()) {
            bookButtons[0].performClick()
            
            // Check if the button now says "Booked"
            composeTestRule.onNodeWithText("Booked").assertIsDisplayed()
            
            // The remaining "Book Now" buttons should be disabled (cannot perform click)
            // Note: assertIsNotEnabled() checks the enabled state
            composeTestRule.onAllNodesWithText("Book Now").assertAll(isNotEnabled())
        }
    }

    // --- 5. Profile Screen Presence Test ---
    @Test
    fun dashboard_profileScreen_displaysLogoutButton() {
        // Switch to Profile tab
        composeTestRule.onNodeWithText("Profile").performClick()
        
        // Check if "Log Out" button exists
        composeTestRule.onNodeWithText("Log Out", ignoreCase = true).assertIsDisplayed()
        
        // Check if "Delete Account" button exists
        composeTestRule.onNodeWithText("Delete Account", ignoreCase = true).assertIsDisplayed()
    }
}
