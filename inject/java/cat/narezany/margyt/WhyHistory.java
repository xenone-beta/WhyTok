package cat.narezany.margyt;

import android.content.*;
import java.util.*;

final class WhyHistory {
    private static SharedPreferences local(Context c){
        return c.getSharedPreferences("why_history_"+Account.id(),0);
    }
    static synchronized void record(Object post){
        Context c=Margy.context();
        if(c==null || Account.id()==null || !WhyProfile.prefs(c).getBoolean("why_history",false))return;
        String id=NativeRead.aid(post);
        if(id==null || !id.matches("[1-9][0-9]{0,19}"))return;
        SharedPreferences p=local(c);
        String old=p.getString("ids","");
        if(old.startsWith(id+","))return;
        StringBuilder next=new StringBuilder(id+",");
        int count=1;
        for(String s:old.split(",")){
            if(!s.isEmpty()&&!id.equals(s)){next.append(s).append(',');if(++count>=100)break;}
        }
        p.edit().putString("ids",next.toString()).putLong("total",p.getLong("total",0)+1).apply();
    }
    static void open(Context c){
        SharedPreferences p=local(c);
        String raw=p.getString("ids","");
        String[] ids=raw.isEmpty()?new String[0]:raw.split(",");
        String[] labels=new String[ids.length+1];
        labels[0]="Очистить историю и счётчик";
        for(int i=0;i<ids.length;i++)labels[i+1]="Видео  "+ids[i];
        new ModDialog.Builder(c).setTitle("Открытий видео · "+p.getLong("total",0))
            .setItems(labels,(d,i)->{
                if(i==0){new ModDialog.Builder(c).setTitle("Очистить историю?")
                    .setPositiveButton("Очистить",(a,b)->p.edit().clear().apply())
                    .setNegativeButton("Отмена",null).show();return;}
                try{c.startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://www.tiktok.com/video/"+ids[i-1])));}
                catch(Exception e){Screen.say("Не удалось открыть видео");}
            }).show();
    }
}
