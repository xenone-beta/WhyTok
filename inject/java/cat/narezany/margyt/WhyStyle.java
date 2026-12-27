package cat.narezany.margyt;

import android.content.*;
import android.graphics.*;
import java.util.*;

final class WhyStyle {
    static final String[] RINGS={"aurora","sunset","mint","gold","ice","mono"};
    static final String[] NAMES={"WhyTok","Закат","Мята","Золото","Лёд","Графит"};
    static final int[][] PALETTES={{0xff02f1ef,0xff875fff,0xffff3798},{0xffffa657,0xffff3154,0xff9b37ff},
        {0xff04c7ae,0xffabffcb,0xff20dfeb},{0xffba7421,0xffffe398,0xffd88a24},
        {0xff648eff,0xffb3faff,0xff7689ff},{0xff34383e,0xffd0d5df,0xff555563}};
    static final String[] FAMILIES={"sans-serif-medium","serif","monospace","sans-serif-condensed","sans-serif-black","sans-serif-light"};
    static final String[] TITLES={"Средний","С засечками","Моноширинный","Узкий","Жирный","Лёгкий"};
    static final List<NickFonts.Font> fonts=new ArrayList<>();
    static final Map<String,Frames.Frame> frames=new LinkedHashMap<>();
    static {
        for(int i=0;i<FAMILIES.length;i++)fonts.add(new NickFonts.Font(FAMILIES[i],TITLES[i],"",1f));
        for(int i=0;i<RINGS.length;i++)frames.put(RINGS[i],new Frames.Frame(RINGS[i],"why/"+i,1.08f,0,NAMES[i],"Локальная рамка",Collections.<String,String>emptyMap()));
    }
    private static volatile String user,font="",frame="";
    private static volatile int[] gradient;
    static String uid(){return Account.liveId()!=null?Account.liveId():Account.id();}
    static synchronized void reloadLocal(){user=null;load();}
    static synchronized void load(){
        String id=uid();if(id==null||id.equals(user)||Margy.context()==null)return;
        SharedPreferences p=WhyProfile.prefs(Margy.context());
        font=p.getString("why_font_"+id,"");frame=p.getString("why_ring_"+id,"");
        gradient=null;
        String packed=p.getString("why_gradient_"+id,"");
        if(!packed.isEmpty())try{
            String[] parts=packed.split(",");int[] colors=new int[parts.length];
            for(int i=0;i<parts.length;i++)colors[i]=Integer.parseInt(parts[i]);
            if(colors.length>=2&&colors.length<=Gradient.MOST)gradient=colors;
        }catch(NumberFormatException ignored){}
        user=id;
    }
    private static boolean own(String id){
        if(id==null||id.isEmpty())return false;
        String current=Account.liveId();if(current!=null&&!current.equals(id))return false;
        if(!id.equals(user)||current==null)load();
        return id.equals(user)&&(current!=null||id.equals(Account.id()));
    }
    static String font(String id){
        if(own(id))return font;
        StyleCode p=WhyPeople.other(id);return p==null||p.font==0?"":FAMILIES[p.font-1];
    }
    static String frame(String id){
        if(own(id))return frame;
        StyleCode p=WhyPeople.other(id);return p==null||p.ring==0?"":RINGS[p.ring-1];
    }
    static int[] gradient(String id){
        if(WhyIdentity.developer(id))return PALETTES[0];
        if(own(id))return gradient;
        StyleCode p=WhyPeople.other(id);return p==null?null:p.colors;
    }
    static synchronized boolean set(String key,String value){
        String id=uid();if(!Account.numeric(id)||Margy.context()==null)return false;
        WhyProfile.prefs(Margy.context()).edit().putString("why_"+key+"_"+id,value==null?"":value).apply();
        user=null;load();return true;
    }
    static void change(String key,String value,Mine.Said then){
        boolean ok=set(key,value);
        if(then!=null)then.said(ok,ok?"":"Войди в TikTok");
    }
    static Bitmap ring(int index){
        int size=WhyEco.ram()?128:256;Bitmap b=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(b);c.scale(size/256f,size/256f);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(9);
        int[] cols=PALETTES[index];
        p.setShader(new SweepGradient(128,128,new int[]{cols[0],cols[1],cols[2],cols[0]},null));
        c.drawCircle(128,128,122,p);return b;
    }
}
