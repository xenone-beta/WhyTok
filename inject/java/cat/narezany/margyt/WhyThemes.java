package cat.narezany.margyt;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.widget.*;
import java.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

final class WhyThemes {
    static final int SAVE=0x5a31,LOAD=0x5a32;
    static final String BEFORE="why_theme_undo";
    static void choose(Activity a,boolean write){
        Intent i=new Intent(write?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType(write?"application/octet-stream":"*/*");
        if(write)i.putExtra(Intent.EXTRA_TITLE,"WhyTok-"+System.currentTimeMillis()+".wtheme");
        try{a.startActivityForResult(i,write?SAVE:LOAD);}
        catch(Exception ex){Screen.say("Нет системного приложения для выбора файлов");}
    }
    private static String snapshot(Context c){
        Map<String,Object> m=new HashMap<>();
        Map<String,?> p=AccountAppearance.prefs(c).getAll();
        for(String key:ThemeFile.KEYS)if(!ThemeFile.GLOBAL.contains(key)&&p.containsKey(key))m.put(key,p.get(key));
        m.put("ui_design",Design.key());m.put("md3_seed",MaterialSeeds.seed());
        String value=ThemeFile.encode(m);ThemeFile.decode(value);return value;
    }
    static void result(SettingsActivity a,int code,Uri uri){
        if(!"content".equals(uri.getScheme())){Screen.say("Выбери документ в системном проводнике");return;}
        Net.away("WhyTok theme",()->{
            try{
                if(code==SAVE){
                    byte[] data=snapshot(a).getBytes(StandardCharsets.UTF_8);
                    try(OutputStream out=a.getContentResolver().openOutputStream(uri,"wt")){
                        if(out==null)throw new IOException();out.write(data);out.flush();
                    }
                    a.runOnUiThread(()->Screen.say("Тема сохранена"));
                }else{
                    Map<String,Object> values;
                    try(InputStream in=a.getContentResolver().openInputStream(uri)){
                        if(in==null)throw new IOException();values=ThemeFile.read(in);
                    }
                    a.runOnUiThread(()->{if(Updater.alive(a))preview(a,values);});
                }
            }catch(Exception ex){a.runOnUiThread(()->Screen.say(code==SAVE?"Не удалось записать тему":"Не удалось прочитать тему WhyTok. Настройки не изменены"));}
        });
    }
    private static void preview(SettingsActivity a,Map<String,Object> m){
        String style=(String)m.get("ui_design");String name=style.equals("native")?"TikTok":style.equals("glass")?"Liquid Glass":"Fluent";
        int p=Updater.dp(a,20);
        LinearLayout form=new LinearLayout(a);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(p,p,p,0);
        TextView info=new TextView(a);info.setText("Стиль окон · "+name+"\nПараметров темы · "+m.size()+"\n\nТекущая тема сохранится для отмены. Профиль и история останутся без изменений.");form.addView(info);
        LinearLayout colorRow=new LinearLayout(a);form.addView(colorRow,-1,p*3);
        int n=0;
        for(String key:ThemeFile.COLORS){
            if(!m.containsKey(key)||(Integer)m.get(key)==0)continue;
            android.view.View v=new android.view.View(a);v.setBackground(Updater.bg((Integer)m.get(key),p/2));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,p*2,1);lp.setMargins(2,p/2,2,0);
            colorRow.addView(v,lp);if(++n==6)break;
        }
        if(n==0)colorRow.setVisibility(android.view.View.GONE);
        new AlertDialog.Builder(a).setTitle("Применить тему?").setView(form)
            .setNegativeButton("Отмена",null).setPositiveButton("Применить",(d,i)->apply(a,m,false)).show();
    }
    static void undo(SettingsActivity a){
        try{apply(a,ThemeFile.decode(WhyProfile.prefs(a).getString(BEFORE,"")),true);}
        catch(Exception ex){Screen.say("Нет сохранённой темы");}
    }
    private static void apply(SettingsActivity a,Map<String,Object> m,boolean undo){
        SharedPreferences.Editor app=WhyProfile.prefs(a).edit(),view=AccountAppearance.prefs(a).edit();
        if(undo)app.remove(BEFORE);else app.putString(BEFORE,snapshot(a));
        for(String key:ThemeFile.KEYS){
            SharedPreferences.Editor e=ThemeFile.GLOBAL.contains(key)?app:view;
            Object v=m.get(key);
            if(v==null)e.remove(key);
            else if(v instanceof Boolean)e.putBoolean(key,(Boolean)v);
            else if(v instanceof Integer)e.putInt(key,(Integer)v);
            else e.putString(key,(String)v);
        }
        app.apply();view.apply();
        Accent.reload();AppearanceColors.reload();Themes.forget();LikeColors.reload();Design.reload();
        Themes.repaintVisible();Accent.refreshLikeViews();a.whyRefresh();
        Screen.say(undo?"Предыдущая тема восстановлена":"Тема применена");
    }
}
