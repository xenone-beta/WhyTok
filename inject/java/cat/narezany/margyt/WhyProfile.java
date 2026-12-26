package cat.narezany.margyt;

import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;
import java.io.File;
import org.json.*;

final class WhyProfile {
    private static volatile Community registry=Community.bundled();
    private static final int ROW=0x7e0c0571;
    private static final java.util.WeakHashMap<LinearLayout,Boolean> visible=new java.util.WeakHashMap<>();
    static SharedPreferences prefs(Context c){ return c.getSharedPreferences(Margy.PREFS,0); }
    private static ArrayList<String> ids(JSONArray a) throws JSONException {
        ArrayList<String> list=new ArrayList<>();
        for(int i=0;i<a.length();i++){
            Object id=a.get(i);
            if(!(id instanceof String))throw new JSONException("UID must be a string");
            list.add((String)id);
        }
        return list;
    }
    private static boolean apply(byte[] data){
        if(data==null)return false;
        try{
            JSONObject o=new JSONObject(new String(data,"UTF-8"));
            if(o.getInt("schema")!=1)return false;
            registry=new Community(ids(o.getJSONArray("developers")),ids(o.getJSONArray("supporters")));
            new Handler(Looper.getMainLooper()).post(()->{
                for(LinearLayout b:new ArrayList<>(visible.keySet()))
                    if(b!=null && b.isAttachedToWindow())ProfileVerdict.apply(b);
            });
            return true;
        }catch(Exception e){return false;}
    }
    static void start(Context c){
        Context app=c.getApplicationContext();
        File file=new File(app.getFilesDir(),"why-roles-v2.json");
        Handler h=new Handler(Looper.getMainLooper());
        h.post(new Runnable(){
            boolean first=true;
            public void run(){
                boolean initial=first;
                first=false;
                if(initial || Watch.here()!=null)Net.away("WhyTok roles",()->{
                    if(!prefs(app).getBoolean("why_roles",true))return;
                    if(initial && System.currentTimeMillis()-file.lastModified()<86400000L)apply(Net.read(file));
                    byte[] data=Net.bytes(Community.BADGES);
                    if(apply(data))Net.save(file,data);
                });
                h.postDelayed(this,1800000L);
            }
        });
    }
    static Community.Role role(String uid){
        Community r=registry;
        return r==null?null:r.lookup(uid);
    }
    static void show(LinearLayout block,String uid,int ink){
        visible.put(block,true);
        Context c=block.getContext();
        SharedPreferences p=prefs(c);
        boolean valid=uid!=null && uid.matches("[1-9][0-9]{0,19}");
        boolean id=valid && p.getBoolean("why_uid",true);
        Community.Role role=valid && p.getBoolean("why_roles",true)?role(uid):null;
        View old=null;
        for(int i=0;i<block.getChildCount();i++){
            View v=block.getChildAt(i);
            if(v.getTag(ROW)!=null){old=v;break;}
        }
        String key=uid+"/"+id+"/"+role+"/"+ink;
        if(old!=null){
            if(key.equals(old.getTag(ROW)))return;
            block.removeView(old);
        }
        if(!id && role==null)return;
        int d=Math.max(1,Math.round(c.getResources().getDisplayMetrics().density));
        LinearLayout row=new LinearLayout(c);
        row.setTag(ROW,key);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(16*d,0,16*d,0);
        if(id){
            TextView t=new TextView(c);
            t.setText("TikTok ID  "+uid);
            t.setTextSize(13);t.setTextColor(ink);t.setMinHeight(42*d);
            t.setGravity(Gravity.CENTER_VERTICAL);
            t.setContentDescription("Скопировать TikTok ID "+uid);
            t.setOnClickListener(v->{
                ClipboardManager cm=(ClipboardManager)c.getSystemService(Context.CLIPBOARD_SERVICE);
                if(cm!=null){cm.setPrimaryClip(ClipData.newPlainText("TikTok ID",uid));
                    if(Build.VERSION.SDK_INT<33)Screen.say("ID скопирован");}
            });
            row.addView(t,new LinearLayout.LayoutParams(0,-2,1));
        }
        if(role!=null){
            boolean dev=role==Community.Role.DEVELOPER;
            TextView badge=new TextView(c);
            badge.setText(dev?"Developer":"Supporter");
            badge.setTextSize(12);badge.setTextColor(0xffffffff);
            badge.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            badge.setPadding(10*d,5*d,10*d,5*d);
            android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();
            bg.setCornerRadius(16*d);bg.setColor(dev?0xffb52e10:0xff6242bd);
            badge.setBackground(bg);
            badge.setOnClickListener(v->Screen.say(dev?"Разработчик WhyTok":"Поддерживает WhyTok"));
            row.addView(badge);
        }
        block.addView(row,new LinearLayout.LayoutParams(-1,-2));
    }
}
