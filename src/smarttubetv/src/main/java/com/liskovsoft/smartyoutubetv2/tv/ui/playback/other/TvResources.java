package com.liskovsoft.smartyoutubetv2.tv.ui.playback.other;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.Application;
import android.content.ComponentCallbacks2;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;

import com.bumptech.glide.Glide;
import com.bumptech.glide.MemoryCategory;
import com.google.android.exoplayer2.audio.MundiProcessor;
import com.liskovsoft.smartyoutubetv2.common.misc.LiteMemoryPolicy;
import com.liskovsoft.smartyoutubetv2.tv.ui.browse.BrowseActivity;

public final class TvResources implements Application.ActivityLifecycleCallbacks, ComponentCallbacks2 {
    private static final String PREFERENCES = "mundi_performance";
    private static final String MODE = "mode";
    static boolean lite;
    static long memory;
    static int cores;
    static int heapLimit;
    private static boolean constrained;
    private static MemoryCategory appliedCategory;
    private Runnable pendingUpdate;
    private View updateView;

    public static void install(Application app) {
        ActivityManager manager = app.getSystemService(ActivityManager.class);
        if (manager == null) return;
        ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
        manager.getMemoryInfo(info);
        memory = info.totalMem / 1048576L;
        cores = Runtime.getRuntime().availableProcessors();
        heapLimit = manager.getMemoryClass();
        constrained = LiteMemoryPolicy.useLite(manager.isLowRamDevice(), memory, heapLimit);
        TvResources callbacks = new TvResources();
        app.registerActivityLifecycleCallbacks(callbacks);
        app.registerComponentCallbacks(callbacks);
    }

    static int mode(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getInt(MODE, 0);
    }

    static void setMode(Context context, int mode) {
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putInt(MODE, mode).apply();
        applyMode(context);
    }

    private static void applyMode(Context context) {
        int selected = mode(context);
        lite = selected == 2 || (selected == 0 && constrained);
        MundiProcessor.deviceLightAudio = selected == 2;
        MemoryCategory category = lite ? MemoryCategory.LOW : MemoryCategory.NORMAL;
        if (appliedCategory != category) {
            Glide.get(context.getApplicationContext()).setMemoryCategory(category);
            appliedCategory = category;
        }
    }

    @Override public void onActivityCreated(Activity activity, Bundle state) {
        applyMode(activity);
    }

    @Override public void onActivityResumed(Activity activity) {
        if (!(activity instanceof BrowseActivity)) return;
        cancelUpdate();
        updateView = activity.getWindow().getDecorView();
        pendingUpdate = () -> {
            pendingUpdate = null;
            updateView = null;
            if (!activity.isFinishing() && !activity.isDestroyed() && activity.hasWindowFocus()) {
                TubeUpdates.atStart(activity);
            }
        };
        updateView.postDelayed(pendingUpdate, lite ? 7000 : 3500);
    }

    private void cancelUpdate() {
        if (updateView != null && pendingUpdate != null) {
            updateView.removeCallbacks(pendingUpdate);
        }
        updateView = null;
        pendingUpdate = null;
    }

    @Override public void onActivityPaused(Activity activity) {
        if (activity instanceof BrowseActivity) cancelUpdate();
    }

    @Override public void onTrimMemory(int level) {
        if (level == TRIM_MEMORY_RUNNING_CRITICAL) MundiProcessor.onMemoryPressure();
    }

    @Override public void onLowMemory() {
        MundiProcessor.onMemoryPressure();
    }

    @Override public void onConfigurationChanged(Configuration configuration) {}
    @Override public void onActivityStarted(Activity activity) {}
    @Override public void onActivityStopped(Activity activity) {}
    @Override public void onActivityDestroyed(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
}
