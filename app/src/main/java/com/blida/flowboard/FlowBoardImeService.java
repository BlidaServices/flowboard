package com.blida.flowboard;

import android.inputmethodservice.InputMethodService;
import android.inputmethodservice.Keyboard;
import android.inputmethodservice.KeyboardView;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public class FlowBoardImeService extends InputMethodService implements KeyboardView.OnKeyboardActionListener {

    private FlowKeyboardView keyboardView;
    private LinearLayout root;
    private Keyboard keyboardEn;
    private Keyboard keyboardAr;
    private Keyboard keyboardSymbols;
    private boolean isArabic = false;
    private boolean isSymbols = false;
    private boolean isCaps = false;

    @Override
    public View onCreateInputView() {
        root = (LinearLayout) getLayoutInflater().inflate(R.layout.keyboard_view, null);
        keyboardView = root.findViewById(R.id.keyboard);
        keyboardEn = new Keyboard(this, R.xml.keyboard_en);
        keyboardAr = new Keyboard(this, R.xml.keyboard_ar);
        keyboardSymbols = new Keyboard(this, R.xml.keyboard_symbols);
        keyboardView.setKeyboard(keyboardEn);
        keyboardView.setOnKeyboardActionListener(this);
        keyboardView.setPreviewEnabled(false);
        keyboardView.setLongPressDelay(200);
        wireActions(root);
        applyTheme(root);
        applyHeight(root);
        return root;
    }

    @Override
    public void onStartInputView(android.view.inputmethod.EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        isSymbols = false;
        isCaps = false;
        if (keyboardView != null) {
            keyboardView.setShifted(false);
            keyboardView.setKeyboard(isArabic ? keyboardAr : keyboardEn);
        }
        applyTheme(root);
        applyHeight(root);
    }

    private void wireActions(View root) {
        bindAction(root, R.id.action_select_all, () -> sendContextAction(android.R.id.selectAll));
        bindAction(root, R.id.action_cut, () -> sendContextAction(android.R.id.cut));
        bindAction(root, R.id.action_copy, () -> sendContextAction(android.R.id.copy));
        bindAction(root, R.id.action_paste, () -> sendContextAction(android.R.id.paste));
    }

    private interface Action { void run(); }

    private void bindAction(View root, int id, Action action) {
        TextView v = root.findViewById(id);
        if (v == null) return;
        v.setOnClickListener(view -> action.run());
    }

    private void sendContextAction(int action) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.performContextMenuAction(action);
    }

    private void applyTheme(View root) {
        if (root == null) return;
        String theme = getSharedPreferences("flowboard", MODE_PRIVATE).getString("theme", "carbon");
        int bg;
        int keyBg;
        int keyText;
        switch (theme) {
            case "crimson":
                bg = 0xFF2B0B0B; keyBg = 0xFF4A1414; keyText = 0xFFFFFFFF; break;
            case "slate":
                bg = 0xFF263238; keyBg = 0xFF37474F; keyText = 0xFFFFFFFF; break;
            case "sand":
                bg = 0xFFF5F0E6; keyBg = 0xFFE6DCC8; keyText = 0xFF222222; break;
            case "carbon":
            default:
                bg = 0xFF1C1C1C; keyBg = 0xFF333333; keyText = 0xFFFFFFFF; break;
        }
        root.findViewById(R.id.keyboard_root).setBackgroundColor(bg);
        int[] ids = {R.id.action_select_all, R.id.action_cut, R.id.action_copy, R.id.action_paste};
        for (int id : ids) {
            TextView t = root.findViewById(id);
            if (t != null) t.setTextColor(keyText);
        }
        // KeyboardView key colors are limited; keep simple.
        keyboardView.setBackgroundColor(bg);
        // keyBackground is drawable; tint not trivial here, so keep drawable default.
    }

    private void applyHeight(View root) {
        if (root == null || keyboardView == null) return;
        int percent = getSharedPreferences("flowboard", MODE_PRIVATE).getInt("height_percent", 90);
        if (percent < 60) percent = 60;
        if (percent > 140) percent = 140;
        // base height roughly 260dp for 4 rows + action row; scale via layout params
        float density = getResources().getDisplayMetrics().density;
        int base = (int) (260 * density * (percent / 100f));
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) keyboardView.getLayoutParams();
        lp.height = base;
        keyboardView.setLayoutParams(lp);
    }

    @Override
    public void onKey(int primaryCode, int[] keyCodes) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        switch (primaryCode) {
            case Keyboard.KEYCODE_DELETE:
                ic.deleteSurroundingText(1, 0);
                break;
            case Keyboard.KEYCODE_SHIFT:
                if (!isSymbols) {
                    isCaps = !isCaps;
                    keyboardView.setShifted(isCaps);
                    Keyboard current = isArabic ? keyboardAr : keyboardEn;
                    current.setShifted(isCaps);
                    keyboardView.invalidateAllKeys();
                }
                break;
            case Keyboard.KEYCODE_DONE:
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
                break;
            case Keyboard.KEYCODE_MODE_CHANGE:
                isSymbols = !isSymbols;
                if (isSymbols) {
                    keyboardView.setKeyboard(keyboardSymbols);
                } else {
                    keyboardView.setKeyboard(isArabic ? keyboardAr : keyboardEn);
                    keyboardView.setShifted(isCaps);
                }
                break;
            case -100: // language switch
                if (isSymbols) {
                    isSymbols = false;
                }
                isArabic = !isArabic;
                keyboardView.setKeyboard(isArabic ? keyboardAr : keyboardEn);
                keyboardView.setShifted(!isArabic && isCaps);
                break;
            default:
                char code = (char) primaryCode;
                if (Character.isLetter(code) && isCaps && !isArabic) {
                    code = Character.toUpperCase(code);
                }
                ic.commitText(String.valueOf(code), 1);
        }
    }

    @Override public void onPress(int primaryCode) {}
    @Override public void onRelease(int primaryCode) {}
    @Override public void onText(CharSequence text) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(text, 1);
    }
    @Override public void swipeLeft() {}
    @Override public void swipeRight() {}
    @Override public void swipeDown() {}
    @Override public void swipeUp() {}
}
