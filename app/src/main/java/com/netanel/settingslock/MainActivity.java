package com.netanel.settingslock;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    // Demonstration gate only: a PIN embedded in an APK can be extracted.
    // Do not use this as real security or as a device lock.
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

    private void showPinScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(28, 48, 28, 28);

        TextView title = new TextView(this);
        title.setText("Settings Lock");
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView subtitle = new TextView(this);
        subtitle.setText("הזן קוד מנהל כדי להיכנס");
        subtitle.setTextSize(17);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 28, 0, 18);
        root.addView(subtitle, new LinearLayout.LayoutParams(-1, -2));

        EditText pinInput = new EditText(this);
        pinInput.setHint("קוד מנהל");
        pinInput.setSingleLine(true);
        pinInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pinInput.setGravity(Gravity.CENTER);
        root.addView(pinInput, new LinearLayout.LayoutParams(-1, -2));

        TextView message = new TextView(this);
        message.setTextSize(14);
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

        TextView warning = new TextView(this);
        warning.setText("חשוב: זהו מסך הדגמה בלבד. הקוד נמצא בתוך קובץ האפליקציה ולכן אינו אמצעי אבטחה אמיתי. בשלב זה האפליקציה אינה נועלת את הגדרות המכשיר.");
        warning.setTextSize(13);
        warning.setPadding(0, 28, 0, 0);
        root.addView(warning, new LinearLayout.LayoutParams(-1, -2));

        setContentView(root);
    }

    private void showDashboard() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 40, 28, 28);
        root.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("Settings Lock");
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        status = new TextView(this);
        status.setTextSize(17);
        status.setPadding(0, 32, 0, 24);
        root.addView(status, new LinearLayout.LayoutParams(-1, -2));

        Button refresh = new Button(this);
        refresh.setText("בדוק מצב מכשיר");
        refresh.setOnClickListener(v -> refreshStatus());
        root.addView(refresh, new LinearLayout.LayoutParams(-1, -2));

        Button back = new Button(this);
        back.setText("יציאה");
        back.setOnClickListener(v -> showPinScreen());
        root.addView(back, new LinearLayout.LayoutParams(-1, -2));

        TextView note = new TextView(this);
        note.setText("Android אינו מאפשר באופן אחיד לנעול את Developer options ולהשאיר USB debugging פעיל. האפליקציה אינה משנה הגדרות בשלב זה.");
        note.setTextSize(14);
        note.setPadding(0, 28, 0, 0);
        root.addView(note, new LinearLayout.LayoutParams(-1, -2));

        setContentView(root);
        refreshStatus();
    }

    private void refreshStatus() {
        boolean owner = dpm != null && dpm.isDeviceOwnerApp(getPackageName());
        boolean active = dpm != null && dpm.isAdminActive(admin);
        status.setText("Device Owner: " + (owner ? "כן" : "לא") +
                "\\nמנהל מכשיר פעיל: " + (active ? "כן" : "לא") +
                "\\n\\nמצב: בדיקת אב-טיפוס. לא בוצעו שינויים בהגדרות המכשיר.");
    }
}
