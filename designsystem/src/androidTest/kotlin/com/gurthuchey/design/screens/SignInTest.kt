package com.gurthuchey.design.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.gurthuchey.design.theme.RemindMeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SignInTest {
    @get:Rule val rule = createComposeRule()

    private var state by mutableStateOf(SignInState())
    private var sent = 0
    private var verified = 0
    private var resent = 0
    private var changed = 0

    private fun show() = rule.setContent {
        RemindMeTheme(dynamic = false) {
            SignInScreen(
                title = "Sign in with mobile",
                state = state,
                onPhone = { state = state.copy(phone = it) },
                onSendOtp = { sent++ },
                onCode = { state = state.copy(code = it) },
                onVerify = { verified++ },
                onResend = { resent++ },
                onTruecaller = {},
                onChangeNumber = { changed++ },
            )
        }
    }

    @Test fun sendOtpDisabledUntilTenDigits() {
        show()
        rule.onNodeWithTag("sendOtp").assertIsNotEnabled()
        rule.onNodeWithTag("phoneField").performTextInput("98765")
        rule.onNodeWithTag("sendOtp").assertIsNotEnabled()
        rule.onNodeWithTag("phoneField").performTextInput("43210")
        rule.onNodeWithTag("sendOtp").assertIsEnabled().performClick()
        assertEquals(1, sent)
    }

    @Test fun phoneAcceptsOnlyDigitsUpToTen() {
        show()
        rule.onNodeWithTag("phoneField").performTextInput("98a76-5432109999")
        rule.runOnIdle { assertEquals("9876543210", state.phone) }
    }

    @Test fun codeFieldAppearsAfterOtpSent() {
        state = SignInState(phone = "9876543210")
        show()
        rule.onNodeWithTag("otpField").assertDoesNotExist()
        rule.runOnIdle { state = state.copy(otpSent = true) }
        rule.onNodeWithTag("otpField").assertIsDisplayed()
        rule.onNodeWithTag("verify").assertIsNotEnabled()
        rule.onNodeWithTag("otpField").performTextInput("12345")
        rule.onNodeWithTag("verify").assertIsNotEnabled()
        rule.onNodeWithTag("otpField").performTextInput("6789")
        rule.runOnIdle { assertEquals("123456", state.code) }
        rule.onNodeWithTag("verify").assertIsEnabled().performClick()
        assertEquals(1, verified)
    }

    @Test fun resendShowsCountdown() {
        state = SignInState(phone = "9876543210", otpSent = true, resendInSeconds = 24)
        show()
        rule.onNodeWithText("Resend OTP in 24s").assertIsDisplayed()
        rule.onNodeWithTag("resend").assertIsNotEnabled()
        rule.runOnIdle { state = state.copy(resendInSeconds = 0) }
        rule.onNodeWithText("Resend OTP").assertIsDisplayed()
        rule.onNodeWithTag("resend").assertIsEnabled().performClick()
        assertEquals(1, resent)
    }

    @Test fun errorShownAsSupportingText() {
        state = SignInState(phone = "9876543210", error = "Number not registered")
        show()
        rule.onNodeWithText("Number not registered").assertIsDisplayed()
    }

    @Test fun truecallerButtonOnlyWhenAvailable() {
        show()
        rule.onNodeWithText("Continue with Truecaller").assertDoesNotExist()
        rule.runOnIdle { state = state.copy(truecallerAvailable = true) }
        rule.onNodeWithText("Continue with Truecaller").assertIsDisplayed()
    }

    @Test fun tappingBoxesFocusesOtpField() {
        state = SignInState(phone = "9876543210", otpSent = true)
        show()
        rule.onNodeWithTag("otpField").performClick()
        rule.onNodeWithTag("otpField").assertIsFocused()
    }

    @Test fun phoneLockedAfterOtpSent() {
        state = SignInState(phone = "9876543210", otpSent = true)
        show()
        rule.onNodeWithTag("phoneField").assertIsNotEnabled()
        rule.onNodeWithTag("changeNumber").performClick()
        assertEquals(1, changed)
    }
}
