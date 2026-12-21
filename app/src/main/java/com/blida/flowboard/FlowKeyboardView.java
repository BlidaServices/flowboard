package com.blida.flowboard;

import android.content.Context;
import android.inputmethodservice.KeyboardView;
import android.util.AttributeSet;
import android.view.MotionEvent;

public class FlowKeyboardView extends KeyboardView {
    private long longPressDelay = 200;

    public FlowKeyboardView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public FlowKeyboardView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setLongPressDelay(int ms) {
        this.longPressDelay = ms;
    }

    @Override
    public boolean onLongPress(android.inputmethodservice.Keyboard.Key popupKey) {
        return super.onLongPress(popupKey);
    }
}
