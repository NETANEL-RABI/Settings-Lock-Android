package com.netanel.settingslock;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    // Demo PIN only. A value embedded in an APK is extractable and is not secure.
    private static final String ADMIN_PIN = "2580";
    private DevicePolicyManager dpm;
    private ComponentName admin;
    private TextView status;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        admin = new ComponentName(this, AdminReceiver.class);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 40, 28, 28);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView title = new TextView(this);
        title.setText("Settings Lock"); title.setTextSize(28); title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));
        status = new TextView(this); status.setTextSize(17); status.setPadding(0, 32, 0, 24);
        root.addView(status, new LinearLayout.LayoutParams(-1, -2));
        Button refresh = new Button(this); refresh.setText("בדוק מצב מכשיר"); refresh.setOnClickListener(v -> refreshStatus());
        root.addView(refresh, new LinearLayout.LayoutParams(-1, -2));
        TextView note = new TextView(this);
        note.setText("Android אינו מאפשר באופן אחיד לנעול את Developer options ולהשאיר USB debugging פעיל. האפליקציה אינה משנה הגדרות בשלב זה.");
        note.setTextSize(14); note.setPadding(0, 28, 0, 0);
        root.addView(note, new LinearLayout.LayoutParams(-1, -2));
        setContentView(root); refreshStatus();
    }

    private void refreshStatus() {
        boolean owner = dpm != null && dpm.isDeviceOwnerApp(getPackageName());
        boolean active = dpm != null && dpm.isAdminActive(admin);
        status.setText("Device Owner: " + (owner ? "כן" : "לא") +
                "\nמנהל מכשיר פעיל: " + (active ? "כן" : "לא") +
                "\n\nמצב: בדיקת אב-טיפוס. לא בוצעו שינויים בהגדרות המכשיר.");
    }
}
