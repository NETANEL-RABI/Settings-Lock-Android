package com.netanel.settingslock;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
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
    private static final String DEMO_PIN = "2580";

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
            if (DEMO_PIN.equals(pinInput.getText().toString())) {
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
