package com.blida.flowboard;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText(R.string.settings_title);
        title.setTextSize(22f);
        root.addView(title);

        TextView themeTitle = new TextView(this);
        themeTitle.setText(R.string.theme_title);
        themeTitle.setTextSize(16f);
        themeTitle.setPadding(0, pad, 0, pad / 2);
        root.addView(themeTitle);

        RadioGroup group = new RadioGroup(this);
        addThemeOption(group, "carbon", getString(R.string.theme_carbon));
        addThemeOption(group, "crimson", getString(R.string.theme_crimson));
        addThemeOption(group, "slate", getString(R.string.theme_slate));
        addThemeOption(group, "sand", getString(R.string.theme_sand));
        root.addView(group);

        SharedPreferences prefs = getSharedPreferences("flowboard", MODE_PRIVATE);
        String current = prefs.getString("theme", "carbon");
        for (int i = 0; i < group.getChildCount(); i++) {
            RadioButton rb = (RadioButton) group.getChildAt(i);
            if (rb.getTag().equals(current)) {
                rb.setChecked(true);
                break;
            }
        }

        group.setOnCheckedChangeListener((g, checkedId) -> {
            RadioButton rb = g.findViewById(checkedId);
            if (rb != null) {
                prefs.edit().putString("theme", (String) rb.getTag()).apply();
            }
        });

        TextView hint = new TextView(this);
        hint.setText("\nFlowBoard v1.0.0\n• Arabic + English (AZERTY)\n• Western digits (Arabic on long press)\n• Height 90% default\n• Long press 200ms\n• No autocorrect / no gestures");
        hint.setTextSize(14f);
        root.addView(hint);

        setContentView(root);
    }

    private void addThemeOption(RadioGroup group, String value, String label) {
        RadioButton rb = new RadioButton(this);
        rb.setText(label);
        rb.setTag(value);
        group.addView(rb);
    }
}
