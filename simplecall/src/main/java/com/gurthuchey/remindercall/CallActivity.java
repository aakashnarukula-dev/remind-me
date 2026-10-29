package com.gurthuchey.remindercall;

import android.annotation.SuppressLint;
import android.app.TimePickerDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import java.util.Calendar;

public final class CallActivity extends androidx.activity.ComponentActivity {
    private final BroadcastReceiver updates = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) { render(); }
    };
    private boolean registered;
    private boolean optionSubmitting;
    private CallScreenHost screen;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        configureCallWindow();
        handleLaunchAction(getIntent());
        render();
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleLaunchAction(intent);
    }

    private void handleLaunchAction(Intent intent) {
        if (intent == null || !CallService.ACTION_ANSWER.equals(intent.getAction())) return;
        intent.setAction(null);
        send(CallService.ACTION_ANSWER, -1);
    }

    private void configureCallWindow() {
        Window window = getWindow();
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND
                | WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
        View decor = window.getDecorView();
        boolean dark = (getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        int lightSystemBars = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | (dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                        | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false);
        }
        // Window#getInsetsController can throw on some Samsung builds before the decor view is
        // attached. The decor flags are available on every supported Android version and avoid
        // that launch-time crash while preserving light system-bar icons.
        decor.setSystemUiVisibility(lightSystemBars);
        if (Build.VERSION.SDK_INT >= 29) {
            window.setStatusBarContrastEnforced(false);
            window.setNavigationBarContrastEnforced(false);
        }
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Override protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter(CallService.ACTION_STATE_CHANGED);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(updates, filter, RECEIVER_NOT_EXPORTED);
        else registerReceiver(updates, filter);
        registered = true;
        render();
    }

    @Override protected void onStop() {
        if (registered) {
            unregisterReceiver(updates);
            registered = false;
        }
        super.onStop();
    }

    @Override protected void onResume() {
        super.onResume();
        send(CallService.ACTION_CALL_SCREEN_VISIBLE, -1);
        render();
    }

    @Override protected void onPause() {
        if (CallService.session(this).getBoolean("active", false)) {
            send(CallService.ACTION_CALL_SCREEN_HIDDEN, -1);
        }
        super.onPause();
    }

    @SuppressWarnings("deprecation")
    @Override public void onBackPressed() {
        moveTaskToBack(true);
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        int key = event.getKeyCode();
        if (event.getAction() == KeyEvent.ACTION_DOWN
                && (key == KeyEvent.KEYCODE_VOLUME_UP
                || key == KeyEvent.KEYCODE_VOLUME_DOWN
                || key == KeyEvent.KEYCODE_VOLUME_MUTE)) {
            send(CallService.ACTION_SILENCE, -1);
        }
        return super.dispatchKeyEvent(event);
    }

    private void render() {
        optionSubmitting = false;
        SharedPreferences session = CallService.session(this);
        if (!session.getBoolean("active", false)) {
            finishAndRemoveTask();
            return;
        }
        if (screen == null) screen = new CallScreenHost(this, actions);
        java.util.List<String> answers = new java.util.ArrayList<>();
        for (String key : new String[]{"answerA", "answerB", "answerC", "answerD"}) {
            String answer = session.getString(key, "");
            if (answer != null && !answer.isEmpty()) answers.add(answer);
        }
        screen.update(new CallUiState(
                session.getBoolean("answered", false),
                AppLanguage.caller(CallService.UI_LANGUAGE),
                session.getString("reminderTitle",
                        AppLanguage.ui(CallService.UI_LANGUAGE, "Reminder call")),
                session.getLong("connectedAtMillis", 0L),
                session.getBoolean("speakerOn", true),
                session.getInt("step", 0),
                session.getString("question", ""),
                answers,
                session.getString("remindLaterLabel", "Remind me later"),
                session.getBoolean("showRemindLater", false),
                session.getBoolean("showDelayOptions", false)
                        && !session.getBoolean("finalizing", false),
                session.getBoolean("showTextContinue", false),
                false));
        if (screen.getView().getParent() == null) setContentView(screen.getView());
    }

    private final CallScreenHost.Actions actions = new CallScreenHost.Actions() {
        @Override public void answer() { send(CallService.ACTION_ANSWER, -1); }
        @Override public void decline() { send(CallService.ACTION_REJECT, -1); }
        @Override public void hangUp() { send(CallService.ACTION_END, -1); }
        @Override public void toggleSpeaker() { send(CallService.ACTION_TOGGLE_SPEAKER, -1); }
        @Override public void option(int index, int step) { dispatchOption(index, step); }
        @Override public void delay(int index, int step) { dispatchDelay(index, step); }
        @Override public void chooseTime(int step) { showDelayTimePicker(step); }
        @Override public void skipToday() { send(CallService.ACTION_SKIP_TODAY, -1); }
        @Override public void continueText(int step) {
            startService(new Intent(CallActivity.this, CallService.class)
                    .setAction(CallService.ACTION_CONTINUE)
                    .putExtra(CallService.EXTRA_OPTION_STEP, step));
        }
    };

    private void showDelayTimePicker(int expectedStep) {
        if (optionSubmitting) return;
        Calendar now = Calendar.getInstance();
        Calendar suggested = (Calendar) now.clone();
        suggested.add(Calendar.MINUTE, 5);
        suggested.set(Calendar.SECOND, 0);
        suggested.set(Calendar.MILLISECOND, 0);

        new TimePickerDialog(this, (picker, hour, minute) -> {
            long selectedAt = ReminderScheduler.selectedDelayAt(
                    System.currentTimeMillis(), hour, minute);
            if (!ReminderScheduler.isAllowedDelayTime(
                    System.currentTimeMillis(), selectedAt)) {
                Toast.makeText(this, "Choose a future time within 24 hours.",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            optionSubmitting = true;
            dispatchDelayAt(selectedAt, expectedStep);
        }, suggested.get(Calendar.HOUR_OF_DAY), suggested.get(Calendar.MINUTE),
                android.text.format.DateFormat.is24HourFormat(this)).show();
    }

    private void dispatchOption(int option, int expectedStep) {
        Intent intent = new Intent(this, CallService.class).setAction(CallService.ACTION_OPTION)
                .putExtra(CallService.EXTRA_OPTION, option)
                .putExtra(CallService.EXTRA_OPTION_STEP, expectedStep);
        startService(intent);
    }

    private void dispatchDelay(int option, int expectedStep) {
        Intent intent = new Intent(this, CallService.class).setAction(CallService.ACTION_DELAY)
                .putExtra(CallService.EXTRA_OPTION, option)
                .putExtra(CallService.EXTRA_OPTION_STEP, expectedStep);
        startService(intent);
    }

    private void dispatchDelayAt(long at, int expectedStep) {
        Intent intent = new Intent(this, CallService.class).setAction(CallService.ACTION_DELAY_AT)
                .putExtra(CallService.EXTRA_DELAY_AT, at)
                .putExtra(CallService.EXTRA_OPTION_STEP, expectedStep);
        startService(intent);
    }

    private void send(String action, int option) {
        Intent intent = new Intent(this, CallService.class).setAction(action);
        if (option >= 0) intent.putExtra(CallService.EXTRA_OPTION, option);
        startService(intent);
    }
}
