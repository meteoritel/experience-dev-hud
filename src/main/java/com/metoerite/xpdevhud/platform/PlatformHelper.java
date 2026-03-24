package com.metoerite.xpdevhud.platform;

public final class PlatformHelper {

    private static final IPlatformHelper INSTANCE = new NeoForgePlatformHelper();

    private PlatformHelper() {}

    public static IPlatformHelper get() {
        return INSTANCE;
    }
}
