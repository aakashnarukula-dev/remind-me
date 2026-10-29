package com.gurthuchey.design.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.animateContentSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gurthuchey.design.LocalStrings
import com.gurthuchey.design.format
import com.gurthuchey.design.icons.Symbol
import com.gurthuchey.design.icons.SymbolGlyph

data class SignInState(
    val phone: String = "",
    val otpSent: Boolean = false,
    val code: String = "",
    val busy: Boolean = false,
    val error: String? = null,
    val resendInSeconds: Int = 0,
    val truecallerAvailable: Boolean = false,
)

private const val PHONE_DIGITS = 10
private const val CODE_DIGITS = 6

/** Shared sign-in screen: Indian mobile number, then a 6-digit SMS code. [icon] is the app's launcher icon. */
@Composable
fun SignInScreen(
    title: String,
    state: SignInState,
    onPhone: (String) -> Unit,
    onSendOtp: () -> Unit,
    onCode: (String) -> Unit,
    onVerify: () -> Unit,
    onResend: () -> Unit,
    onTruecaller: () -> Unit,
    icon: @Composable (() -> Unit)? = null,
    onChangeNumber: (() -> Unit)? = null,
) {
    val s = LocalStrings.current
    Scaffold { padding ->
        Column(
            Modifier.padding(padding).fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp).animateContentSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (icon != null) icon()
            Text(title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
            Text(
                s.get("Use the number that Admin assigned to you."),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())

            OutlinedTextField(
                value = state.phone,
                onValueChange = { onPhone(nextPhoneValue(state.phone, it)) },
                enabled = !state.busy && !state.otpSent,
                modifier = Modifier.fillMaxWidth().testTag("phoneField"),
                label = { Text(s.get("Mobile number")) },
                prefix = { Text("+91") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { if (state.phone.length == PHONE_DIGITS && !state.busy) onSendOtp() }),
                isError = state.error != null && !state.otpSent,
                supportingText = if (state.error != null && !state.otpSent) {
                    { Text(state.error) }
                } else null,
            )

            if (!state.otpSent) {
                Button(
                    onClick = onSendOtp,
                    enabled = state.phone.length == PHONE_DIGITS && !state.busy,
                    modifier = Modifier.fillMaxWidth().testTag("sendOtp"),
                ) { Text(s.get(if (state.busy) "Please wait…" else "Send OTP")) }
            } else {
                if (onChangeNumber != null) {
                    TextButton(onClick = onChangeNumber, modifier = Modifier.testTag("changeNumber")) {
                        Text(s.get("Use another number"))
                    }
                }
                OtpField(state.code, onCode, onVerify, enabled = !state.busy)
                if (state.error != null) {
                    Text(
                        state.error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Button(
                    onClick = onVerify,
                    enabled = state.code.length == CODE_DIGITS && !state.busy,
                    modifier = Modifier.fillMaxWidth().testTag("verify"),
                ) { Text(s.get(if (state.busy) "Please wait…" else "Verify")) }
                val counting = state.resendInSeconds > 0
                TextButton(
                    onClick = onResend,
                    enabled = !counting && !state.busy,
                    modifier = Modifier.testTag("resend"),
                ) {
                    Text(if (counting) s.format("Resend OTP in %ds", state.resendInSeconds) else s.get("Resend OTP"))
                }
            }

            if (state.truecallerAvailable) {
                FilledTonalButton(
                    onClick = onTruecaller,
                    enabled = !state.busy,
                    modifier = Modifier.fillMaxWidth().testTag("truecaller"),
                ) {
                    Symbol(SymbolGlyph.PHONE_ANDROID, size = ButtonDefaults.IconSize)
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text(s.get("Continue with Truecaller"))
                }
            }
        }
    }
}

/** Keeps digits, drops a pasted +91 / 91 / 0 prefix, and caps at ten digits. */
internal fun normalizeIndianPhone(input: String): String {
    var d = input.filter(Char::isDigit)
    if (d.length > PHONE_DIGITS) {
        if (d.startsWith("91")) d = d.drop(2) else if (d.length == PHONE_DIGITS + 1 && d.startsWith("0")) d = d.drop(1)
    }
    return d.take(PHONE_DIGITS)
}

/** Strips a country prefix only when several digits arrive at once (paste/autofill); a typed extra digit is rejected. */
internal fun nextPhoneValue(current: String, input: String): String {
    val digits = input.filter(Char::isDigit)
    return if (digits.length - current.length > 1) normalizeIndianPhone(input) else digits.take(PHONE_DIGITS)
}

/** Six visible boxes driven by one [BasicTextField] (so paste, autofill and the IME all work). */
@Composable
private fun OtpField(code: String, onCode: (String) -> Unit, onVerify: () -> Unit, enabled: Boolean) {
    val s = LocalStrings.current
    val focus = remember { FocusRequester() }
    val description = s.get("Verification code")
    val progress = s.format("%1\$d of %2\$d", code.length, CODE_DIGITS)
    LaunchedEffect(Unit) { focus.requestFocus() }
    BasicTextField(
        value = code,
        onValueChange = { onCode(it.filter(Char::isDigit).take(CODE_DIGITS)) },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().focusRequester(focus).testTag("otpField").semantics {
            contentType = ContentType.SmsOtpCode
            contentDescription = description
            stateDescription = progress
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { if (code.length == CODE_DIGITS) onVerify() }),
        cursorBrush = SolidColor(Color.Transparent),
        decorationBox = { innerTextField ->
            Box(Modifier.size(0.dp)) { innerTextField() }
            Row(
                Modifier.fillMaxWidth().clickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null,
                ) { focus.requestFocus() },
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                repeat(CODE_DIGITS) { i ->
                    val active = i == code.length.coerceAtMost(CODE_DIGITS - 1)
                    Surface(
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        border = BorderStroke(
                            if (active) 2.dp else 1.dp,
                            if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        ),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(code.getOrNull(i)?.toString() ?: "", style = MaterialTheme.typography.headlineSmall)
                        }
                    }
                }
            }
        },
    )
}
