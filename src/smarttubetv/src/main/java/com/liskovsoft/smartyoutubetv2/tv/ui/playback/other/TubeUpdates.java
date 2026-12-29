package com.liskovsoft.smartyoutubetv2.tv.ui.playback.other;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import com.liskovsoft.smartyoutubetv2.tv.R;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.*;

public final class TubeUpdates {
    static final String REPO="Mundial-45/Mundi-Tube-TV";
    private static final AtomicBoolean busy=new AtomicBoolean();
    private final Activity host;
    private final String[] s;
    private final SharedPreferences prefs;
    private final PackageManager pm;
    private final PackageInfo current;
    private TubeUpdates(Activity a) throws Exception {
        host=a;
        pm=a.getPackageManager();
        current=pm.getPackageInfo(a.getPackageName(),PackageManager.GET_SIGNATURES);
        prefs=a.getSharedPreferences("tube_updates",0);
        s=a.getResources().getStringArray(R.array.tube_update_labels);
    }
    public static void open(Context c) {
        while(c instanceof ContextWrapper && !(c instanceof Activity))c=((ContextWrapper)c).getBaseContext();
        if(!(c instanceof Activity))return;
        try { new TubeUpdates((Activity)c).menu(); }
        catch(Exception ex){ Toast.makeText(c,R.string.app_name,Toast.LENGTH_SHORT).show(); }
    }
    static void atStart(Activity a){
        try {
            TubeUpdates checker=new TubeUpdates(a);
            SharedPreferences p=checker.prefs;
            long delta=System.currentTimeMillis()-p.getLong("checked",0);
            if(!p.getBoolean("startup",true) || (delta>=0 && delta<86400000L) ||
                    !busy.compareAndSet(false,true))return;
            new Thread(()->{
                try {
                    Runnable display=checker.query(true);
                    a.runOnUiThread(()->{
                        try {
                            if(!a.isDestroyed() && !a.isFinishing() && a.hasWindowFocus() &&
                               p.getBoolean("startup",true)){
                                p.edit().putLong("checked",System.currentTimeMillis()).apply();
                                display.run();
                            }
                        } catch (Throwable ignored) {
                        }
                    });
                }catch(Throwable ignored){
                    try {
                        p.edit().putLong("checked",System.currentTimeMillis()-82800000L).apply();
                    } catch (Throwable ignored2) {
                    }
                }finally{busy.set(false);}
            },"tube-startup").start();
        }catch(Throwable ignored){}
    }
    private void menu(){
        new AlertDialog.Builder(host).setTitle(s[0]+" · "+current.versionName)
            .setMultiChoiceItems(new String[]{s[2],s[11]},new boolean[]{prefs.getBoolean("preview",false),prefs.getBoolean("startup",true)},
                (d,i,on)->prefs.edit().putBoolean(i==0?"preview":"startup",on).remove("checked").apply())
            .setPositiveButton(s[1],(d,i)->task(s[3],()->query(false)))
            .setNegativeButton(android.R.string.cancel,null).show();
    }
    private void notice(String text){
        new AlertDialog.Builder(host).setMessage(text).setPositiveButton(android.R.string.ok,null).show();
    }
    private interface Job { Runnable run() throws Exception; }
    private void task(String label,Job job){
        if(!busy.compareAndSet(false,true))return;
        AlertDialog loading=new AlertDialog.Builder(host).setMessage(label).setCancelable(false).show();
        new Thread(()->{
            Runnable result;
            try {result=job.run();}catch(Exception e){result=()->notice(s[9]);}
            final Runnable next=result;
            host.runOnUiThread(()->{
                busy.set(false);
                if(host.isDestroyed()||host.isFinishing())return;
                loading.dismiss();
                next.run();
            });
        },"tube-updates").start();
    }
    private static final class DownloadProgress {
        volatile boolean cancelled;
        volatile long received;
        volatile long total = -1;

        void check() throws InterruptedIOException {
            if (cancelled) throw new InterruptedIOException();
        }
    }

    private void startDownload(String url, String tag, String digest) {
        if (host.isFinishing() || host.isDestroyed() || !busy.compareAndSet(false,true)) return;
        DownloadProgress progress = new DownloadProgress();
        ProgressDialog dialog = new ProgressDialog(host);
        dialog.setMessage(s[6]);
        dialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        dialog.setMax(100);
        dialog.setIndeterminate(true);
        dialog.setButton(DialogInterface.BUTTON_NEGATIVE,
                host.getText(android.R.string.cancel), (view, which) -> progress.cancelled = true);
        dialog.setOnCancelListener(view -> progress.cancelled = true);
        dialog.show();
        android.os.Handler handler = new android.os.Handler(host.getMainLooper());
        Runnable refresh = new Runnable() {
            @Override public void run() {
                if (host.isFinishing() || host.isDestroyed()) {
                    progress.cancelled = true;
                    return;
                }
                if (!dialog.isShowing() || progress.cancelled) return;
                long total = progress.total;
                if (total > 0) {
                    dialog.setIndeterminate(false);
                    dialog.setProgress((int) Math.min(100, 100L * progress.received / total));
                }
                handler.postDelayed(this, 200);
            }
        };
        handler.post(refresh);
        new Thread(() -> {
            Runnable result;
            try {
                result = download(url, tag, digest, progress);
            } catch (Exception failure) {
                result = () -> new AlertDialog.Builder(host).setMessage(s[9])
                        .setPositiveButton(R.string.mundi_update_retry,
                                (view, which) -> startDownload(url, tag, digest))
                        .setNegativeButton(android.R.string.cancel, null).show();
            }
            Runnable completion = result;
            host.runOnUiThread(() -> {
                handler.removeCallbacks(refresh);
                if (dialog.isShowing()) dialog.dismiss();
                if (progress.cancelled || host.isFinishing() || host.isDestroyed()) {
                    new File(new File(host.getCacheDir(), "tube-update"), "candidate.apk").delete();
                    busy.set(false);
                    return;
                }
                busy.set(false);
                completion.run();
            });
        }, "tube-download").start();
    }

    static void get(String url,OutputStream out,long limit) throws Exception {
        get(url, out, limit, null);
    }

    private static void get(String url, OutputStream out, long limit, DownloadProgress progress)
            throws Exception {
        if (progress != null) progress.check();
        HttpURLConnection conn=(HttpURLConnection)new URL(url).openConnection();
        conn.setConnectTimeout(12000);
        conn.setReadTimeout(20000);
        conn.setRequestProperty("User-Agent","Mundi-Tube-TV");
        try(InputStream input=conn.getInputStream()){
            if(conn.getResponseCode()!=200 || !"https".equals(conn.getURL().getProtocol()))throw new IOException();
            long total = conn.getContentLengthLong();
            if (total > limit) throw new IOException();
            if (progress != null) progress.total = total;
            byte[] buf=new byte[32768];
            long received = 0;
            while (true) {
                if (progress != null) progress.check();
                int n = input.read(buf);
                if (n == -1) break;
                if((limit-=n)<0)throw new IOException();
                out.write(buf,0,n);
                received += n;
                if (progress != null) progress.received = received;
            }
            if (total >= 0 && received != total) throw new IOException();
            if (progress != null) progress.check();
        }finally{conn.disconnect();}
    }
    static JSONObject select(JSONArray list,int installed,boolean preview) throws Exception {
        JSONObject best=null;
        for(int i=0;i<list.length();i++){
            JSONObject row=list.getJSONObject(i);
            String tag=row.optString("tag_name");
            if(row.optBoolean("draft")||(!preview&&row.optBoolean("prerelease"))||!tag.matches("v0[.]1[.][1-9][0-9]{0,8}"))continue;
            int version=Integer.parseInt(tag.substring(5));
            if(version>installed){installed=version;best=row;}
        }
        return best;
    }
    private Runnable query(boolean quiet) throws Exception {
        ByteArrayOutputStream data=new ByteArrayOutputStream();
        get("https://api.github.com/repos/"+REPO+"/releases?per_page=30",data,4000000);
        JSONObject release=select(new JSONArray(data.toString("UTF-8")),current.versionCode,prefs.getBoolean("preview",false));
        if(release==null)return ()->{if(!quiet)notice(s[4]);};
        String tag=release.getString("tag_name");
        String notes=release.optString("body","").split("MIT License",2)[0].trim();
        String message=notes.substring(0,Math.min(1500,notes.length()));
        String abi=Build.SUPPORTED_ABIS[0];
        String suffix=abi.equals("arm64-v8a")?"-arm64":abi.equals("armeabi-v7a")?"-armv7":"";
        JSONArray assets=release.getJSONArray("assets");
        for(String variant:new String[]{suffix,""})for(int i=0;i<assets.length();i++){
            JSONObject file=assets.getJSONObject(i);
            String name="Mundi-Tube-TV"+variant+".apk";
            if(!name.equals(file.optString("name")))continue;
            String digest=file.getString("digest");
            if(!digest.matches("sha256:[0-9a-f]{64}"))throw new IOException();
            String url="https://github.com/"+REPO+"/releases/download/"+tag+"/"+name;
            return ()->new AlertDialog.Builder(host).setTitle(tag+" · "+name).setMessage(message)
                .setPositiveButton(s[5],(d,j)->startDownload(url,tag,digest))
                .setNegativeButton(android.R.string.cancel,null).show();
        }
        throw new IOException();
    }
    private Runnable download(String url,String tag,String digest,DownloadProgress progress)throws Exception{
        File dir=new File(host.getCacheDir(),"tube-update");
        dir.mkdirs();
        File apk=new File(dir,"candidate.apk");
        try {
            MessageDigest hash=MessageDigest.getInstance("SHA-256");
            try(OutputStream out=new java.security.DigestOutputStream(new FileOutputStream(apk),hash)){
                get(url,out,220000000,progress);
            }
            StringBuilder actual=new StringBuilder("sha256:");
            for(byte b:hash.digest())actual.append(String.format(java.util.Locale.US,"%02x",b&255));
            PackageInfo p=pm.getPackageArchiveInfo(apk.getPath(),PackageManager.GET_SIGNATURES);
            if(!digest.equals(actual.toString())||p==null||!current.packageName.equals(p.packageName)||
               p.versionCode<=current.versionCode||!tag.equals("v0.1."+p.versionCode)||
               current.signatures==null||current.signatures.length!=1||
               !java.util.Arrays.equals(current.signatures,p.signatures))throw new IOException();
        } catch(Exception e){apk.delete();throw e;}
        return ()->new AlertDialog.Builder(host).setTitle(tag)
            .setMessage(pm.canRequestPackageInstalls()?s[7]+"?":s[8])
            .setPositiveButton(android.R.string.ok,(d,i)->{
                try{
                    if(!pm.canRequestPackageInstalls()){
                        host.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+host.getPackageName())));
                        return;
                    }
                    Uri uri=FileProvider.getUriForFile(host,host.getPackageName()+".tube.updates",apk);
                    host.startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(uri,"application/vnd.android.package-archive")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
                }catch(RuntimeException e){notice(s[10]);}
            }).setNegativeButton(android.R.string.cancel,(d,i)->apk.delete()).show();
    }
}
