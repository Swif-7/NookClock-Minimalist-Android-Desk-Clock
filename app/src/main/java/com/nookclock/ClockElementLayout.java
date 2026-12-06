package com.nookclock;

public final class ClockElementLayout {
    public boolean positioned;
    public float x = 0.5f;
    public float y = 0.5f;
    public float scale = 1f;

    public void reset() {
        positioned = false;
        x = 0.5f;
        y = 0.5f;
        scale = 1f;
    }
}
