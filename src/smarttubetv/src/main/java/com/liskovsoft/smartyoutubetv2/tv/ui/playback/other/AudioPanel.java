package com.liskovsoft.smartyoutubetv2.tv.ui.playback.other;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.*;
import com.google.android.exoplayer2.audio.MundiProcessor;
import com.liskovsoft.smartyoutubetv2.tv.R;
import java.util.*;

public final class AudioPanel {
    private static final int[][] presets = {
        new int[28], {1,80,-3,2,0,50,1,0,0,0,20,0,0,0,-2,0,0,2,1,0,0}, {1,60,-2,1,1,45,0,0,0,0},
        {1,55,1,1,0,65,0,0,0,0}, {1,45,-1,2,1,30,1,0,0,0},
        {1,75,-4,2,0,55,1,0,0,0}, {1,0,2,0,2,10,0,0,0,0},
        {1,35,-1,1,2,45,1,0,0,0}, {1,65,-6,1,-2,95,1,-5,0,0}
    };
    private static final int[] min = {0,0,-12,-12,-12,0,0,-12,-100,0,0,-12,-12,-12,-12,-12,-12,-12,-12,-12,-12,0,-20,0,0,0,0,0};
    private static final int[] max = {1,100,12,12,12,100,100,12,100,1,100,12,12,12,12,12,12,12,12,12,12,100,10,1,6,1,1,1};
    private static String[] scopes = {null,null,null,"app"};
    private final Context context;
    private final SharedPreferences prefs;
    private final LinearLayout list;
    private final String[] labels;
    private String[] keys = scopes;

    public static void openSettings(Context context) {
        AudioPanel panel = new AudioPanel(context);
        panel.settingsPanel = true;
        panel.keys = new String[]{null,null,null,"app"};
        panel.selected=panel.prefs.getString("app",panel.prefs.getString("last","0"));
        panel.values = resolve(panel.prefs,panel.selected);
        panel.show();
    }
    private static String active;
    private String selected;
    private int[] values;
    private Button profile;
    private boolean settingsPanel;

    private static SharedPreferences store(Context c) {
        return c.getSharedPreferences("mundi_audio",0);
    }

    private static int[] read(SharedPreferences prefs, String key) {
        String[] parts = (key.startsWith("snapshot:") ? key.substring(9) : prefs.getString(key,"")).split(",");
        int[] v = new int[28];
        if (parts.length == 10 || parts.length == 11 || parts.length == 21 || parts.length == 22 || parts.length == 23 || parts.length == 24 || parts.length == 26 || parts.length == v.length) {
            try {
                for (int i=0;i<parts.length;i++)
                    v[i] = Math.max(min[i],Math.min(max[i],Integer.parseInt(parts[i])));
                if (parts.length < 23 && v[6] == 1) v[6] = 100;
            } catch (NumberFormatException ignored) { return new int[28]; }
        }
        return v;
    }

    public static void load(Context c,String video,String channel,String type) {
        MundiProcessor.compareOriginal = false;
        scopes = new String[]{video == null ? null : "v:"+video,
                channel == null ? null : "c:"+channel,"t:"+type,"app"};
        SharedPreferences p = store(c);
        for (String key : scopes) {
            if (key == null || !p.contains(key)) continue;
            String name = p.getString(key,"");
            if (name.startsWith("user:") && !p.contains(name)) continue;
            active=name;
            MundiProcessor.settings = resolve(p,name);
            return;
        }
        active=p.getString("last","0");
        MundiProcessor.settings = resolve(p,active);
    }

    private static int[] resolve(SharedPreferences p,String name) {
        for (int i=0;i<presets.length;i++) if (name.equals(""+i)) {
            int[] preset = Arrays.copyOf(presets[i],28);
            preset[6] = 0;
            return preset;
        }
        return read(p,name);
    }

    AudioPanel(Context c) {
        context=c;
        prefs=store(c);
        labels=c.getResources().getStringArray(R.array.mundi);
        selected=active==null ? prefs.getString("last","0") : active;
        values=Arrays.copyOf(MundiProcessor.settings,28);
        list=new LinearLayout(c);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(24,18,24,24);
        list.setBackgroundColor(0xf4111929);
    }

    private String title(String id) {
        if (id.startsWith("user:")) return id.substring(5);
        for (int i=0;i<presets.length;i++) if (id.equals(""+i)) return labels[11+i];
        return labels[20];
    }

    static String binding(String selected,int[] values) {
        return selected.equals("custom") ? "snapshot:"+Arrays.toString(values).replaceAll("[^0-9,-]","") : selected;
    }

    private void save(String name) {
        if (settingsPanel) values[24] = 0;
        selected=active=name;
        MundiProcessor.settings=values.clone();
        SharedPreferences.Editor edit=prefs.edit().putString("last",name);
        if (name.startsWith("user:") || name.equals("custom"))
            edit.putString(name,Arrays.toString(values).replaceAll("[^0-9,-]",""));
        edit.apply();
        if (profile != null) profile.setText(labels[0]+" · "+title(name));
    }

    private Button button(String text,Runnable run) {
        Button b=new Button(context);
        b.setText(text);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setBackgroundColor(0xff203049);
        b.setOnFocusChangeListener((v,focus)->v.setBackgroundColor(focus ? 0xff00776b : 0xff203049));
        b.setOnClickListener(v->run.run());
        list.addView(b);
        return b;
    }

    private void choose() {
        List<String> names=new ArrayList<>();
        for(int i=0;i<presets.length;i++) names.add(""+i);
        if (prefs.contains("custom")) names.add("custom");
        for(String name:prefs.getAll().keySet()) if(name.startsWith("user:")) names.add(name);
        String[] titles=new String[names.size()];
        for(int i=0;i<titles.length;i++) titles[i]=title(names.get(i));
        new AlertDialog.Builder(context).setItems(titles,(d,i)->{
            values=resolve(prefs,names.get(i));
            save(names.get(i));
            render();
        }).show();
    }

    private static final String[] EQ={"31 Hz","63 Hz","125 Hz","250 Hz","500 Hz","1 kHz","2 kHz","4 kHz","8 kHz","16 kHz"};
    private String label(int i){return i==21?labels[35]:i>=11?EQ[i-11]:labels[i==10?31:i+1];}
    private boolean expanded,advanced;
    private void slider(int i) {
        TextView text=new TextView(context);
        text.setTextColor(Color.WHITE);
        list.addView(text);
        SeekBar bar=new SeekBar(context);
        bar.setMax(max[i]-min[i]);
        bar.setProgress(values[i]-min[i]);
        bar.setKeyProgressIncrement(max[i]>20 && min[i]==0 ? 5 : 1);
        String suffix=i==1||i==5||i==6||i==8||i==10||i==21 ? "%" : i==22 ? (values[25] == 1 ? " LUFS" : " dBFS") : " dB";
        text.setText((i==22 ? (values[25] == 1 ? "LUFS" : "RMS") : label(i))+"   "+(i==22 ? values[i]-20 : values[i])+suffix);
        bar.setContentDescription(i==22 ? (values[25] == 1 ? "LUFS" : "RMS") : label(i));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onStartTrackingTouch(SeekBar s){}
            public void onStopTrackingTouch(SeekBar s){}
            public void onProgressChanged(SeekBar s,int n,boolean user){
                if (!user) return;
                values[i]=n+min[i];
                if(i==21)((Button)list.getChildAt(0)).setText((values[21]>0?"✓  ":"")+labels[36]);
                text.setText((i==22 ? (values[25] == 1 ? "LUFS" : "RMS") : label(i))+"   "+(i==22 ? values[i]-20 : values[i])+suffix);
                save("custom");
            }
        });
        list.addView(bar);
    }

    // Existing PCM settings used by the quick presets.
    private static final int[][] QUICK_AUDIO = {
            {0, 0, 0, 0},     // Original
            {15, 15, 0, 1},   // Simple: mild DSP
            {30, 30, 0, 1},   // Light: stronger DSP
            {25, 30, 45, 0},  // Medium: RNNoise and DSP
            {35, 40, 65, 0},
            {45, 50, 85, 0},
    };

    private void applyQuickPreset(int preset) {
        int automaticVolume = values[6];
        int target = values[22];
        int meter = values[25];
        int[] tuning = QUICK_AUDIO[preset];
        values = new int[28];
        values[0] = preset != 0 || automaticVolume != 0 ? 1 : 0;
        values[1] = tuning[0];
        values[5] = tuning[1];
        values[6] = automaticVolume;
        values[21] = tuning[2];
        values[22] = target;
        values[23] = tuning[3];
        values[24] = preset + 1;
        values[25] = meter;
        save("custom");
    }

    private void renderQuick() {
        String[] names = context.getResources().getStringArray(R.array.mundi_quick_presets);
        android.widget.RadioGroup choices = new android.widget.RadioGroup(context);
        choices.setOrientation(LinearLayout.VERTICAL);
        for (String name : names) {
            android.widget.RadioButton item = new android.widget.RadioButton(context);
            item.setId(View.generateViewId());
            item.setText(name);
            item.setTextColor(Color.WHITE);
            choices.addView(item);
        }
        int preset = values[0] == 0 ? 0 : values[24] - 1;
        if (preset >= 0 && preset < choices.getChildCount()) {
            choices.check(choices.getChildAt(preset).getId());
        }
        choices.setOnCheckedChangeListener((group, id) -> {
            View selectedPreset = group.findViewById(id);
            if (selectedPreset != null) applyQuickPreset(group.indexOfChild(selectedPreset));
        });
        list.addView(choices);

        CheckBox automatic = new CheckBox(context);
        automatic.setText(label(6));
        automatic.setTextColor(Color.WHITE);
        automatic.setChecked(values[0] != 0 && values[6] > 0);
        automatic.setOnCheckedChangeListener((view, on) -> {
            if (values[0] == 0 && on) {
                values[6] = 100;
                applyQuickPreset(0);
                choices.check(choices.getChildAt(0).getId());
            } else {
                values[6] = on ? (values[6] > 0 ? values[6] : 100) : 0;
                if (values[24] == 1) values[0] = on ? 1 : 0;
                save("custom");
            }
        });
        list.addView(automatic);
    }

    private void render() {
        list.removeAllViews();
        if (!settingsPanel) {
            renderQuick();
            return;
        }
        Button quick=button((values[0]!=0 && values[21]>0?"✓  ":"")+labels[36],()->{
            if(values[0]!=0 && values[21]>0)values[21]=0;
            else {values[0]=1;values[21]=85;values[23]=0;}
            save("custom");
            render();
        });
        CheckBox comparison = new CheckBox(context);
        comparison.setText(R.string.mundi_compare_original);
        comparison.setTextColor(Color.WHITE);
        comparison.setChecked(MundiProcessor.compareOriginal);
        comparison.setOnCheckedChangeListener((view, checked) -> MundiProcessor.compareOriginal = checked);
        list.addView(comparison);
        CheckBox light = new CheckBox(context);
        light.setText(R.string.mundi_light_audio);
        light.setTextColor(Color.WHITE);
        light.setChecked(values[23] == MundiProcessor.LIGHT_ENGINE);
        light.setOnCheckedChangeListener((view, checked) -> {
            values[23] = checked ? MundiProcessor.LIGHT_ENGINE : 0;
            save("custom");
        });
        list.addView(light);
        TextView status=new TextView(context);
        status.setTextColor(0xff78ead8);
        list.addView(status);
        Runnable update=new Runnable(){
            public void run(){
                if(status.getParent()!=list)return;
                boolean missing=MundiProcessor.lastPcm==0 || android.os.SystemClock.elapsedRealtime()-MundiProcessor.lastPcm>2000;
                status.setText(labels[21]+"\n"+labels[missing?22:MundiProcessor.mode==1?38:MundiProcessor.mode==2?39:40]
                        + (MundiProcessor.bufferedAudioUs > 0
                        ? " · " + (MundiProcessor.bufferedAudioUs / 1000) + " ms" : ""));
                if(status.isAttachedToWindow())status.postDelayed(this,1000);
            }
        };
        status.post(update);
        if(values[0]!=0){
            slider(21);
            slider(1);
        }
        profile=button(labels[0]+" · "+title(selected),this::choose);
        button(labels[29],()->{values=new int[28];save("0");render();});
        button((advanced?"− ":"+ ")+labels[37],()->{
            advanced=!advanced;
            render();
            list.findViewWithTag("advanced").requestFocus();
        }).setTag("advanced");
        if(!advanced){quick.requestFocus();return;}
        for(int i=0;i<21;i++){
            if(i==1)continue;
            if(i==10 && values[9]!=0)continue;
            if(i==11 && values[0]!=0){
                button((expanded?"− ":"+ ")+labels[32],()->{
                    expanded=!expanded;
                    render();
                    list.findViewWithTag("bands").requestFocus();
                }).setTag("bands");
                if(!expanded)break;
            }
            final int k=i;
            if(max[i]!=1) {
                if(values[0]!=0) {
                    slider(i);
                    if (i==6) {
                        CheckBox loudness = new CheckBox(context);
                        loudness.setText(R.string.mundi_loudness_meter);
                        loudness.setTextColor(Color.WHITE);
                        loudness.setChecked(values[25] == 1);
                        loudness.setOnCheckedChangeListener((view, checked) -> {
                            values[25] = checked ? 1 : 0;
                            save("custom");
                            render();
                            View meterControl = list.findViewWithTag("loudness");
                            if (meterControl != null) meterControl.requestFocus();
                        });
                        loudness.setTag("loudness");
                        list.addView(loudness);
                        slider(22);
                    }
                }
            } else if(i==0 || values[0]!=0) {
                CheckBox box=new CheckBox(context);
                box.setTag("toggle"+k);
                box.setTextColor(Color.WHITE);
                box.setText(label(i));
                box.setChecked(values[i]!=0);
                box.setOnCheckedChangeListener((v,on)->{
                    values[k]=on?1:0;
                    save("custom");
                    if(k==0 || k==9) { render(); list.findViewWithTag("toggle"+k).requestFocus(); }
                });
                list.addView(box);
            }
        }
        if (values[0] != 0) {
            addAudioSwitch(R.string.mundi_audio_night, 26);
            addAudioSwitch(R.string.mundi_audio_bass, 27);
        }
        if(expanded && values[0]!=0)button(labels[33],()->{
            Arrays.fill(values,11,21,0);
            save("custom");
            render();
            list.findViewWithTag("bands").requestFocus();
        });
        button(labels[23],()->{
            EditText input=new EditText(context);
            input.setSingleLine();
            new AlertDialog.Builder(context).setTitle(labels[23]).setView(input)
                .setPositiveButton(android.R.string.ok,(d,i)->{
                    String name=input.getText().toString().trim();
                    if(!name.isEmpty()) save("user:"+name);
                }).setNegativeButton(android.R.string.cancel,null).show();
        });
        button(labels[24],()->{
            List<String> users=new ArrayList<>();
            for(String key:prefs.getAll().keySet()) if(key.startsWith("user:")) users.add(title(key));
            new AlertDialog.Builder(context).setTitle(labels[24]).setItems(users.toArray(new String[0]),(d,i)->{
                String id="user:"+users.get(i);
                SharedPreferences.Editor edit=prefs.edit().remove(id);
                for(Map.Entry<String,?> entry:prefs.getAll().entrySet())
                    if(id.equals(entry.getValue())) edit.remove(entry.getKey());
                edit.apply();
                if(id.equals(selected)) save("custom");
            }).show();
        });
        for(int i=0;i<keys.length;i++){
            String key=keys[i];
            if(key==null) continue;
            button(labels[25+i]+" · "+(prefs.contains(key)?title(prefs.getString(key,"")):"—"),()->{
                String value=binding(selected,values);
                if(value.equals(prefs.getString(key,""))) prefs.edit().remove(key).apply();
                else prefs.edit().putString(key,value).apply();
                render();
            });
        }
        button(context.getString(R.string.mundi_performance_mode), this::choosePerformanceMode);
        button(labels[30],this::diagnostics);
        profile.requestFocus();
    }

    private void choosePerformanceMode() {
        new AlertDialog.Builder(context)
                .setTitle(R.string.mundi_performance_mode)
                .setSingleChoiceItems(R.array.mundi_performance_modes, TvResources.mode(context),
                        (dialog, selectedMode) -> {
                            TvResources.setMode(context, selectedMode);
                            dialog.dismiss();
                        })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void addAudioSwitch(int label, int setting) {
        CheckBox option = new CheckBox(context);
        option.setText(label);
        option.setTextColor(Color.WHITE);
        option.setChecked(values[setting] != 0);
        option.setOnCheckedChangeListener((view, checked) -> {
            values[setting] = checked ? 1 : 0;
            save("custom");
        });
        list.addView(option);
    }

    private void diagnostics() {
        android.app.ActivityManager am=(android.app.ActivityManager)
                context.getSystemService(Context.ACTIVITY_SERVICE);
        Runtime runtime=Runtime.getRuntime();
        String report="MundiTube\nAPI "+android.os.Build.VERSION.SDK_INT+
                "\nABI "+android.os.Build.SUPPORTED_ABIS[0]+
                "\nLow RAM "+am.isLowRamDevice()+"\nRAM MiB "+TvResources.memory+"\nCPU "+TvResources.cores+"\nLight "+TvResources.lite+
                "\nHeap limit MiB "+TvResources.heapLimit+"\nHeap MiB "+((runtime.totalMemory()-runtime.freeMemory())/1048576)+
                "\nDSP "+(values[0]==1)+
                "\nPCM16 "+(android.os.SystemClock.elapsedRealtime()-MundiProcessor.lastPcm<2000)+
                "\nAudio engine "+MundiProcessor.audioEngineReason+
                "\nInference µs "+MundiProcessor.inferenceUs+" / "+MundiProcessor.inferenceBudgetUs+
                "\nBuffered PCM µs "+MundiProcessor.bufferedAudioUs;
        try {
            String crash=com.liskovsoft.smartyoutubetv2.common.misc.CrashLog.readSummary(context.getCacheDir());
            if(crash!=null && !crash.isEmpty()) report+="\nLast crash\n"+crash;
        } catch (Throwable ignored) {
        }
        final String diagnosticsReport=report;
        new AlertDialog.Builder(context).setMessage(diagnosticsReport)
            .setPositiveButton(labels[30],(dialog,which)->{
                android.content.Intent send=new android.content.Intent(android.content.Intent.ACTION_SEND)
                        .setType("text/plain").putExtra(android.content.Intent.EXTRA_TEXT,diagnosticsReport);
                try {
                    context.startActivity(android.content.Intent.createChooser(send,labels[30]));
                } catch (android.content.ActivityNotFoundException ignored) {
                    Toast.makeText(context,diagnosticsReport,Toast.LENGTH_LONG).show();
                }
            }).setNegativeButton(android.R.string.cancel,null).show();
    }

    void show() {
        Dialog dialog=new Dialog(context);
        dialog.setOnDismissListener(ignored -> MundiProcessor.compareOriginal = false);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        ScrollView scroll=new ScrollView(context);
        scroll.addView(list);
        dialog.setContentView(scroll);
        Window w=dialog.getWindow();
        w.setGravity(Gravity.RIGHT);
        w.clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        render();
        dialog.show();
        w.setLayout((int)(context.getResources().getDisplayMetrics().widthPixels*.39),-1);
    }
}
