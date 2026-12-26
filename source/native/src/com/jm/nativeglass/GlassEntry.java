package com.jm.nativeglass;

import android.app.Activity;
import android.os.Build;

/** Version-gated entry point so older Android releases never load the RenderNode/RuntimeShader classes. */
public final class GlassEntry {
    private GlassEntry() {}

    public static void attach(Activity activity) {
        try {
            if (activity == null || Build.VERSION.SDK_INT < 29) return;
            GlassOverlay.attach(activity);
        } catch (Throwable ignored) {
        }
    }
}
