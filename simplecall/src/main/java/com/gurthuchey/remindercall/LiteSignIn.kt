package com.gurthuchey.remindercall

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.gurthuchey.design.screens.SignInScreen
import com.gurthuchey.design.screens.SignInState
import com.gurthuchey.design.theme.RemindMeTheme

/** Hosts the Material 3 sign-in screen inside the View-based MainActivity (lite build). */
class LiteSignIn(context: Context, private val actions: Actions) {
    interface Actions {
        fun sendOtp(phone: String)
        fun verify(code: String)
        fun truecaller()
    }

    private var state by mutableStateOf(SignInState())
    private val ticker = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            if (state.resendInSeconds <= 0) return
            state = state.copy(resendInSeconds = state.resendInSeconds - 1)
            ticker.postDelayed(this, 1_000L)
        }
    }

    val view: ComposeView = ComposeView(context).apply {
        setContent {
            RemindMeTheme(dynamic = false) {
                // Android 15+ draws edge-to-edge, so the keyboard inset must be applied here; older
                // versions resize the window instead.
                val keyboard = if (Build.VERSION.SDK_INT >= 35) Modifier.imePadding() else Modifier
                Box(Modifier.fillMaxSize().then(keyboard)) {
                    SignInScreen(
                        title = "Remind me",
                        state = state,
                        onPhone = { state = state.copy(phone = it, error = null) },
                        onSendOtp = ::sendOtp,
                        onCode = {
                            state = state.copy(code = it, error = null)
                            if (it.length == 6 && !state.busy) verify()
                        },
                        onVerify = ::verify,
                        onResend = ::sendOtp,
                        onTruecaller = {
                            state = state.copy(busy = true, error = null)
                            actions.truecaller()
                        },
                        icon = { AppIcon() },
                        onChangeNumber = ::changeNumber,
                    )
                }
            }
        }
    }

    fun setTruecallerAvailable(available: Boolean) {
        state = state.copy(truecallerAvailable = available)
    }

    fun codeSent() {
        state = state.copy(otpSent = true, code = "", busy = false, error = null, resendInSeconds = 30)
        ticker.removeCallbacks(tick)
        ticker.postDelayed(tick, 1_000L)
    }

    fun busy() {
        state = state.copy(busy = true, error = null)
    }

    fun error(message: String) {
        state = state.copy(busy = false, error = message)
    }

    fun reset() {
        ticker.removeCallbacks(tick)
        state = SignInState(truecallerAvailable = state.truecallerAvailable)
    }

    private fun sendOtp() {
        if (state.busy) return
        state = state.copy(busy = true, error = null)
        actions.sendOtp(state.phone)
    }

    private fun verify() {
        if (state.busy || state.code.length != 6) return
        state = state.copy(busy = true, error = null)
        actions.verify(state.code)
    }

    private fun changeNumber() {
        reset()
    }
}

@Composable
private fun AppIcon() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(72.dp).background(colorResource(R.color.launcher_sky), CircleShape),
    ) {
        Image(painterResource(R.drawable.ic_launcher_foreground), contentDescription = null, modifier = Modifier.size(108.dp))
    }
}
