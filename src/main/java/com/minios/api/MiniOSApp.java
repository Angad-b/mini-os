package com.minios.api;

import com.minios.core.WindowManager;

public interface MiniOSApp {
    String id();
    String name();
    void start(WindowManager wm);
}