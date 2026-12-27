package cat.narezany.margyt;

import android.content.*;
import android.os.*;

final class WhyEco {
    static final String POWER="why_battery",RAM="why_ram",AUTO="why_auto_battery";
    private static volatile boolean ready,energy,compact,auto,system,people=true;
    private static final Handler ui=new Handler(Looper.getMainLooper());
    private static final Runnable trim=()->{if(ram())MemoryGuard.trim("WhyTok background");};
    static boolean has(String key,boolean fallback){
        Context c=Margy.context();return c==null?fallback:WhyProfile.prefs(c).getBoolean(key,fallback);
    }
    static void refresh(Context c){
        if(c==null)return;
        SharedPreferences p=WhyProfile.prefs(c);
        energy=p.getBoolean(POWER,false);compact=p.getBoolean(RAM,false);auto=p.getBoolean(AUTO,false);
        people=p.getBoolean("why_people",true);
        PowerManager manager=(PowerManager)c.getSystemService(Context.POWER_SERVICE);
        system=manager!=null&&manager.isPowerSaveMode();
        ready=true;
    }
    static boolean saving(){return energy||(auto&&system);}
    static boolean ram(){return compact;}
    static boolean profiles(){return people;}
    static void set(Context c,String key,boolean on){
        WhyProfile.prefs(c).edit().putBoolean(key,on).apply();refresh(c);
        if("why_people".equals(key)){WhyPeople.trim();return;}
        if(RAM.equals(key)&&on)MemoryGuard.trim("WhyTok RAM");
        if(saving())Ambient.suspendForPower();
        GlassBackdrop.changed();
        Updater.reschedule();
    }
    static long interval(){return saving()?3L*60*60*1000:30L*60*1000;}
    static void foreground(Context c){
        ui.removeCallbacks(trim);
        if(!ready||auto)refresh(c);
        if(saving())Ambient.suspendForPower();
    }
    static void background(){
        ui.removeCallbacks(trim);
        if(ram())ui.postDelayed(trim,6000);
    }
}
