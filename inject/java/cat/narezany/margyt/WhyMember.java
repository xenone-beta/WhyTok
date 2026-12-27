package cat.narezany.margyt;

import android.content.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;

final class WhyMember {
    private static volatile String handle="",name="";
    private static final LinkedHashMap<String,String> dates=new LinkedHashMap<String,String>(64,.75f,true){
        protected boolean removeEldestEntry(Map.Entry<String,String> e){return size()>(WhyEco.ram()?32:128);}
    };
    static void remember(String uid,String tag,String nick){
        if(!WhyIdentity.developer(uid))return;
        if(nick!=null&&!nick.isEmpty())name=nick;
        if(tag!=null&&!tag.isEmpty()&&!tag.equals(handle)){
            String clean=WhyIdentity.handle(tag);
            if(!clean.isEmpty()){
                handle=clean;
                Context c=Margy.context();
                if(c!=null)WhyProfile.prefs(c).edit().putString("why_dev_handle",clean).apply();
            }
        }
    }
    static String handle(Context c){
        if(handle.isEmpty())handle=WhyProfile.prefs(c).getString("why_dev_handle","");
        return handle;
    }
    static synchronized void registration(Object model,String uid){
        if(!Account.numeric(uid))return;
        String old=dates.get(uid);
        if(old!=null&&!old.isEmpty()&&!old.contains("≈"))return;
        long ms=NativeRead.number(NativeRead.get(model,"getRegisterTime"));
        long now=System.currentTimeMillis();
        if(WhyIdentity.valid(ms,now)>0)dates.put(uid,WhyIdentity.date(ms,uid,now));
    }
    static synchronized String date(Object model,String uid){
        if(!Account.numeric(uid))return "";
        String old=dates.get(uid);
        if(old!=null&&!old.contains("≈")&&!old.isEmpty())return old;
        long stamp=uid.equals(NativeRead.uid(model))?NativeRead.number(NativeRead.get(model,"getRegisterTime")):0;
        if(old!=null && stamp<=0)return old;
        String line=WhyIdentity.date(stamp,uid,System.currentTimeMillis());
        if(!line.isEmpty()||model!=null)dates.put(uid,line);
        return line;
    }
    static void profile(View root,Object model,String uid,String tag){
        if(!WhyIdentity.developer(uid))return;
        String nick=uid.equals(NativeRead.uid(model))?NativeRead.string(NativeRead.get(model,"getNickname")):"";
        remember(uid,tag,nick);
        String expected=nick.isEmpty()?name:nick;
        if(!expected.isEmpty())find(root,expected,0,new int[]{105});
    }
    private static boolean find(View v,String expected,int depth,int[] budget){
        if(depth>13||--budget[0]<0||v.getVisibility()!=View.VISIBLE)return false;
        if(v instanceof TextView && !(v instanceof EditText)){
            TextView t=(TextView)v;
            String value=t.getText().toString();
            if(value.equals(expected)||value.equals(expected+"\u2009"+Badges.marksFor(WhyRelease.DEVELOPER))){
                Badge.ensureDeveloper(t,true);
                return true;
            }
        }else if(v instanceof ViewGroup){
            ViewGroup group=(ViewGroup)v;
            for(int i=0;i<group.getChildCount() && budget[0]>0;i++)
                if(find(group.getChildAt(i),expected,depth+1,budget))return true;
        }
        return false;
    }
}
