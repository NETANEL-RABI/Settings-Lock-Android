package com.netanel.settingslock;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.app.AlertDialog;
import android.widget.Toast;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    // Demonstration gate only. A PIN embedded in an APK is not real security.
    private static final String PREFS = "settings_lock_prefs";
    private static final String PIN_KEY = "admin_pin";
    private String getPin() { return getSharedPreferences(PREFS, MODE_PRIVATE).getString(PIN_KEY, "2580"); }

    private DevicePolicyManager dpm;
    private ComponentName admin;
    private TextView status;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        admin = new ComponentName(this, AdminReceiver.class);
        showPinScreen();
    }

    private LinearLayout createRoot() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(28, 40, 28, 28);
        return root;
    }

    private TextView makeText(String value, float size) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        return view;
    }

    private void showPinScreen() {
        LinearLayout root = createRoot();

        TextView title = makeText("Settings Lock", 28);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView subtitle = makeText("הזן קוד מנהל כדי להיכנס", 17);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 28, 0, 18);
        root.addView(subtitle, new LinearLayout.LayoutParams(-1, -2));

        EditText pinInput = new EditText(this);
        pinInput.setHint("קוד מנהל");
        pinInput.setSingleLine(true);
        pinInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pinInput.setGravity(Gravity.CENTER);
        root.addView(pinInput, new LinearLayout.LayoutParams(-1, -2));

        TextView message = makeText("", 14);
        message.setPadding(0, 14, 0, 14);
        root.addView(message, new LinearLayout.LayoutParams(-1, -2));

        Button enter = new Button(this);
        enter.setText("כניסה");
        enter.setOnClickListener(v -> {
            if (getPin().equals(pinInput.getText().toString())) {
                showDashboard();
            } else {
                message.setText("הקוד שגוי. נסה שוב.");
                pinInput.setText("");
            }
        });
        root.addView(enter, new LinearLayout.LayoutParams(-1, -2));

        TextView warning = makeText(
                "חשוב: זהו מסך הדגמה בלבד. הקוד נמצא בתוך קובץ האפליקציה ולכן אינו אמצעי אבטחה אמיתי. בשלב זה האפליקציה אינה נועלת את הגדרות המכשיר.",
                13);
        warning.setPadding(0, 28, 0, 0);
        root.addView(warning, new LinearLayout.LayoutParams(-1, -2));
        setContentView(root);
    }

    private void showDashboard() {
        LinearLayout root = createRoot();

        TextView title = makeText("Settings Lock", 28);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        status = makeText("", 16);
        status.setPadding(0, 28, 0, 24);
        root.addView(status, new LinearLayout.LayoutParams(-1, -2));

        Button refresh = new Button(this);
        refresh.setText("רענן בדיקת מכשיר");
        refresh.setOnClickListener(v -> refreshStatus());
        root.addView(refresh, new LinearLayout.LayoutParams(-1, -2));

        Button changePin = new Button(this);
        changePin.setText("שינוי קוד כניסה");
        changePin.setOnClickListener(v -> showChangePinDialog());
        root.addView(changePin, new LinearLayout.LayoutParams(-1, -2));

        Button appSettings = new Button(this);
        appSettings.setText("פתיחת הגדרות האפליקציה להסרה");
        appSettings.setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        });
        root.addView(appSettings, new LinearLayout.LayoutParams(-1, -2));

        Button back = new Button(this);
        back.setText("יציאה");
        back.setOnClickListener(v -> showPinScreen());
        root.addView(back, new LinearLayout.LayoutParams(-1, -2));

        TextView note = makeText(
                "מצב תאימות בלבד: האפליקציה קוראת מידע בסיסי ואינה משנה הגדרות. האפשרויות לניהול מכשיר משתנות לפי יצרן, גרסת Android ואופן הגדרת המכשיר.",
                14);
        note.setPadding(0, 24, 0, 0);
        root.addView(note, new LinearLayout.LayoutParams(-1, -2));

        setContentView(root);
        refreshStatus();
    }


    private void showChangePinDialog() {
        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setPadding(24, 8, 24, 0);
        EditText newPin = new EditText(this);
        newPin.setHint("קוד חדש (4 עד 12 ספרות)");
        newPin.setSingleLine(true);
        newPin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        fields.addView(newPin);
        EditText confirm = new EditText(this);
        confirm.setHint("אימות הקוד החדש");
        confirm.setSingleLine(true);
        confirm.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        fields.addView(confirm);
        new AlertDialog.Builder(this).setTitle("שינוי קוד כניסה").setView(fields)
                .setNegativeButton("ביטול", null)
                .setPositiveButton("שמור", (d, w) -> {
                    String a = newPin.getText().toString();
                    String b = confirm.getText().toString();
                    if (!a.matches("[0-9]{4,12}")) {
                        Toast.makeText(this, "הקוד חייב להכיל 4 עד 12 ספרות", Toast.LENGTH_LONG).show();
                    } else if (!a.equals(b)) {
                        Toast.makeText(this, "הקודים אינם תואמים", Toast.LENGTH_LONG).show();
                    } else {
                        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(PIN_KEY, a).apply();
                        Toast.makeText(this, "הקוד עודכן בהצלחה", Toast.LENGTH_SHORT).show();
                    }
                }).show();
    }

    private void refreshStatus() {
        boolean owner = dpm != null && dpm.isDeviceOwnerApp(getPackageName());
        boolean activeAdmin = dpm != null && dpm.isAdminActive(admin);

        String adbState;
        try {
            int enabled = Settings.Global.getInt(getContentResolver(), Settings.Global.ADB_ENABLED, 0);
            adbState = enabled == 1 ? "פעיל" : "כבוי";
        } catch (Exception e) {
            adbState = "לא ניתן לקרוא במכשיר זה";
        }

        String manufacturer = Build.MANUFACTURER == null ? "לא ידוע" : Build.MANUFACTURER;
        String model = Build.MODEL == null ? "לא ידוע" : Build.MODEL;
        String androidVersion = Build.VERSION.RELEASE == null ? "לא ידוע" : Build.VERSION.RELEASE;

        String report =
                "פרטי המכשיר\n" +
                "יצרן: " + manufacturer + "\n" +
                "דגם: " + model + "\n" +
                "גרסת Android: " + androidVersion + "\n" +
                "API: " + Build.VERSION.SDK_INT + "\n\n" +
                "מצב ניהול\n" +
                "Device Owner: " + (owner ? "כן" : "לא") + "\n" +
                "מנהל מכשיר פעיל: " + (activeAdmin ? "כן" : "לא") + "\n" +
                "USB Debugging: " + adbState + "\n\n" +
                "לא בוצעו שינויים בהגדרות המכשיר.";
        status.setText(report);
    }
}
