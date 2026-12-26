package com.liskovsoft.smartyoutubetv2.tv.ui.playback.other;

import android.app.*;
import android.os.Bundle;
import com.bumptech.glide.Glide;
import com.bumptech.glide.MemoryCategory;
import com.liskovsoft.smartyoutubetv2.common.misc.LiteMemoryPolicy;
import com.liskovsoft.smartyoutubetv2.tv.ui.browse.BrowseActivity;

public final class TvResources implements Application.ActivityLifecycleCallbacks {
    static boolean lite;
    static long memory;
    static int cores;
    private boolean configured;
    public static void install(Application app){
        try {
            ActivityManager am=app.getSystemService(ActivityManager.class);
            ActivityManager.MemoryInfo info=new ActivityManager.MemoryInfo();
            am.getMemoryInfo(info);
            memory=info.totalMem/1048576L;
            cores=Runtime.getRuntime().availableProcessors();
            lite=LiteMemoryPolicy.useLite(am.isLowRamDevice(), memory, am.getMemoryClass());
            app.registerActivityLifecycleCallbacks(new TvResources());
        } catch (Throwable ignored) {
        }
    }
    public void onActivityCreated(Activity a,Bundle b){
        if(!configured && lite){
            configured=true;
            try {
                Glide.get(a.getApplicationContext()).setMemoryCategory(MemoryCategory.LOW);
            } catch (Throwable ignored) {
            }
        }
    }
    public void onActivityResumed(Activity a){
        if(a instanceof BrowseActivity) a.getWindow().getDecorView().postDelayed(()->{
            if(!a.isFinishing() && !a.isDestroyed() && a.hasWindowFocus())TubeUpdates.atStart(a);
        },lite?7000:3500);
    }
    public void onActivityStarted(Activity a){}
    public void onActivityPaused(Activity a){}
    public void onActivityStopped(Activity a){}
    public void onActivityDestroyed(Activity a){}
    public void onActivitySaveInstanceState(Activity a,Bundle b){}
}
