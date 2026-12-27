package cat.narezany.margyt;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import java.util.*;


final class WhyPeople {
    private static final int CARD=0x7e0c0575;
    private static final LinkedHashMap<String,StyleCode> seen=new LinkedHashMap<String,StyleCode>(64,.75f,true);
    private static final HashMap<String,String> last=new HashMap<>();
    static synchronized void trim(){seen.clear();last.clear();}
    static boolean shared(){return WhyEco.profiles();}
    static synchronized StyleCode other(String uid){
        return uid==null||!shared()?null:seen.get(uid);
    }
    static void observe(Object user,String uid,boolean header){
        if(user==null||!Account.numeric(uid)||!shared())return;
        try{
            Object field=NativeRead.get(user,"getSignature");
            if(!(field instanceof String))return;
            String bio=(String)field;
            if(bio.length()>2048)return;
            synchronized(WhyPeople.class){
                if(bio.indexOf(StyleCode.PREFIX)<0){if(header){seen.remove(uid);last.remove(uid);}return;}
                String cached=last.get(uid);
                if(cached!=null&&cached.equals(bio)&&seen.containsKey(uid))return;
                StyleCode parsed=StyleCode.read(bio);
                if(parsed==null){if(header){seen.remove(uid);last.remove(uid);}return;}
                if(last.size()>=(WhyEco.ram()?24:96))last.clear();
                last.put(uid,bio);seen.put(uid,parsed);
                int max=WhyEco.ram()?24:128;
                while(seen.size()>max)seen.remove(seen.keySet().iterator().next());
            }
        }catch(RuntimeException ignored){}
    }
    private static int idx(String[] values,String value){return Arrays.asList(values).indexOf(value)+1;}
    static StyleCode own(Context c,String uid){
        SharedPreferences p=WhyProfile.prefs(c);
        return new StyleCode(idx(WhyStyle.FAMILIES,WhyStyle.font(uid)),idx(WhyStyle.RINGS,WhyStyle.frame(uid)),
             Math.max(0,Math.min(5,p.getInt("why_palette_"+uid,0))),WhyStyle.gradient(uid),p.getString("why_status_"+uid,""));
    }
    private static int dp(Context c,int v){return Updater.dp(c,v);}
    static void render(LinearLayout block,String uid){
        View old=null;
        for(int i=0;i<block.getChildCount();i++){View v=block.getChildAt(i);if(v.getTag(CARD)!=null){old=v;break;}}
        boolean me=uid!=null&&uid.equals(Account.liveId());
        StyleCode profile=me?own(block.getContext(),uid):other(uid);
        if(me&&!WhyProfile.prefs(block.getContext()).contains("why_status_"+uid))profile=null;
        if(old!=null){
            if(profile!=null && profile.equals(old.getTag(CARD)) && uid.equals(old.getTag()))return;
            block.removeView(old);
        }
        if(profile==null)return;
        Context c=block.getContext();final StyleCode selected=profile;
        TextView card=new TextView(c);card.setTag(CARD,profile);card.setTag(uid);
        card.setText(profile.status.isEmpty()?"WhyTok":"WhyTok  ·  "+profile.status);
        card.setTextSize(13);card.setTextColor(Color.WHITE);
        card.setGravity(Gravity.CENTER_VERTICAL);card.setMaxLines(2);
        card.setPadding(dp(c,13),dp(c,8),dp(c,13),dp(c,8));
        card.setBackground(cover(c,profile.accent,11));card.setOnClickListener(v->{
            Activity a=Watch.here();if(!Updater.alive(a))return;
            if(me&&uid.equals(Account.liveId()))editor(a);
            else details(a,uid,selected);
        });
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);
        lp.setMargins(dp(c,14),dp(c,5),dp(c,14),dp(c,6));block.addView(card,lp);
    }
    private static GradientDrawable cover(Context c,int index,int radius){
        int[] pal=WhyStyle.PALETTES[index].clone();
        for(int i=0;i<pal.length;i++){
            int x=pal[i];pal[i]=Color.rgb(Color.red(x)*43/100,Color.green(x)*43/100,Color.blue(x)*43/100);
        }
        GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,pal);
        g.setCornerRadius(dp(c,radius));return g;
    }
    private static void details(Activity a,String uid,StyleCode p){
        String style=(p.font==0?"Стандартный шрифт":WhyStyle.TITLES[p.font-1])+" · "+(p.ring==0?"Без рамки":WhyStyle.NAMES[p.ring-1]);
        new AlertDialog.Builder(a).setTitle("Профиль WhyTok").setMessage((p.status.isEmpty()?"":p.status+"\n\n")+"TikTok ID  "+uid+"\n"+style+"\nОбложка «"+WhyStyle.NAMES[p.accent]+"»")
            .setPositiveButton("Закрыть",null).show();
    }
    static void restoreStyle(Activity a,String uid,StyleCode p){
        if(!uid.equals(Account.liveId()))return;
        StringBuilder colors=new StringBuilder();
        if(p.colors!=null)for(int rgb:p.colors){if(colors.length()!=0)colors.append(',');colors.append(rgb);}
        WhyProfile.prefs(a).edit().putString("why_font_"+uid,p.font==0?"":WhyStyle.FAMILIES[p.font-1])
            .putString("why_ring_"+uid,p.ring==0?"":WhyStyle.RINGS[p.ring-1])
            .putString("why_gradient_"+uid,colors.toString())
            .putInt("why_palette_"+uid,p.accent).putString("why_status_"+uid,p.status).apply();
        WhyStyle.reloadLocal();if(a instanceof SettingsActivity)((SettingsActivity)a).whyRefresh();
    }
    static void editor(Activity a){
        final String id=Account.liveId();
        if(!Account.numeric(id)){Screen.say("Открой свой профиль TikTok и повтори");return;}
        StyleCode current=own(a,id);
        int pad=dp(a,18);
        LinearLayout form=new LinearLayout(a);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(pad,pad,pad,pad);
        String title=Account.profileName();if(title==null||title.isEmpty())title="WhyTok";
        TextView preview=Updater.label(a,title,23,Color.WHITE,true);
        preview.setPadding(pad,pad,pad,dp(a,7));preview.setMaxLines(2);
        if(current.font!=0)preview.setTypeface(NickFonts.typeface(WhyStyle.FAMILIES[current.font-1]));
        TextView subtitle=Updater.label(a,"",13,Color.WHITE,false);
        subtitle.setPadding(dp(a,10),0,dp(a,10),pad);
        LinearLayout banner=new LinearLayout(a);banner.setOrientation(LinearLayout.VERTICAL);
        banner.addView(preview,-1,-2);banner.addView(subtitle,-1,-2);form.addView(banner,-1,-2);
        TextView spec=new TextView(a);spec.setTextSize(13);spec.setPadding(0,pad,0,dp(a,6));spec.setText("TikTok ID  "+id+"\nШрифт, рамка и градиент берутся из раздела «Профиль».");
        form.addView(spec);
        EditText status=new EditText(a);status.setSingleLine(true);status.setHint("Короткий статус");status.setTextSize(16);status.setText(current.status);
        form.addView(status,-1,-2);
        TextView counter=new TextView(a);counter.setTextSize(12);form.addView(counter);
        LinearLayout colors=new LinearLayout(a);colors.setGravity(Gravity.CENTER);form.addView(colors,-1,dp(a,56));
        final int[] accent={current.accent};
        final Runnable refresh=()->{
            String msg=status.getText().toString().trim();
            counter.setText("Статус  "+msg.getBytes(java.nio.charset.StandardCharsets.UTF_8).length+" / 38 байт  ·  "+WhyStyle.NAMES[accent[0]]);
            subtitle.setText(msg.isEmpty()?"WhyTok":msg);
            banner.setBackground(cover(a,accent[0],14));
            for(int i=0;i<colors.getChildCount();i++)((TextView)colors.getChildAt(i)).setText(i==accent[0]?"✓":"");
        };
        for(int i=0;i<6;i++){
            final int n=i;TextView v=Updater.label(a,"",17,Color.WHITE,true);v.setContentDescription(WhyStyle.NAMES[i]);
            v.setBackground(cover(a,i,10));v.setOnClickListener(x->{accent[0]=n;refresh.run();});
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(a,36),1);lp.setMargins(dp(a,3),0,dp(a,3),0);colors.addView(v,lp);
        }
        refresh.run();status.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence t,int a,int b,int c){}
            public void onTextChanged(CharSequence t,int a,int b,int c){refresh.run();}
            public void afterTextChanged(android.text.Editable text){}
        });
        TextView info=new TextView(a);info.setTextSize(14);
        info.setText("«Сохранить» меняет профиль только на этом устройстве. Чтобы поделиться, скопируй код и вставь его отдельной строкой в описание TikTok. Код и статус публичны. Для обновления замени код, для отключения удали его.");
        form.addView(info);
        final StyleCode published=other(id);
        Button restore=new Button(a);restore.setText("Восстановить из описания TikTok");restore.setAllCaps(false);
        if(published!=null&&!current.equals(published))form.addView(restore,-1,-2);
        Button remove=new Button(a);remove.setText("Убрать карточку с устройства");remove.setAllCaps(false);
        if(WhyProfile.prefs(a).contains("why_status_"+id))form.addView(remove,-1,-2);
        ScrollView scroll=new ScrollView(a);scroll.addView(form);
        AlertDialog d=new AlertDialog.Builder(a).setTitle("Мой WhyTok").setView(scroll).setPositiveButton("Сохранить",null)
            .setNeutralButton("Код профиля",null).setNegativeButton("Отмена",null).create();d.show();
        restore.setOnClickListener(v->new AlertDialog.Builder(a).setTitle("Восстановить профиль?")
            .setMessage("Текущие статус, обложка, шрифт, градиент и рамка будут заменены настройками из описания.")
            .setNegativeButton("Отмена",null).setPositiveButton("Восстановить",(dialog,i)->{
                if(published==null||!id.equals(Account.liveId()))return;
                restoreStyle(a,id,published);d.dismiss();editor(a);
            }).show());
        remove.setOnClickListener(v->new AlertDialog.Builder(a).setTitle("Убрать локальную карточку?")
            .setMessage("Статус и обложка удалятся с устройства. Чтобы снять публикацию, удали код из описания TikTok.")
            .setNegativeButton("Отмена",null).setPositiveButton("Убрать",(dialog,i)->{
                if(!id.equals(Account.liveId()))return;
                WhyProfile.prefs(a).edit().remove("why_status_"+id).remove("why_palette_"+id).apply();
                d.dismiss();Screen.say("Карточка убрана");
            }).show());
        View.OnClickListener save=v->{
            if(!id.equals(Account.liveId())){d.dismiss();return;}
            StyleCode changed;
            try{changed=new StyleCode(current.font,current.ring,accent[0],current.colors,status.getText().toString());}
            catch(IllegalArgumentException ex){status.setError("До 38 байт, без управляющих символов");return;}
            WhyProfile.prefs(a).edit().putString("why_status_"+id,changed.status).putInt("why_palette_"+id,changed.accent).apply();
            d.dismiss();
            if(v==d.getButton(-3)){
                String token=changed.encode();
                new AlertDialog.Builder(a).setTitle("Код профиля").setMessage(token+"\n\n"+token.length()+" символов. Скопируй код в описание своего профиля TikTok. В нём есть оформление и статус.")
                .setPositiveButton("Скопировать",(di,i)->{
                    ClipboardManager cm=(ClipboardManager)a.getSystemService(Context.CLIPBOARD_SERVICE);
                    if(cm!=null){cm.setPrimaryClip(ClipData.newPlainText("WhyTok",token));Screen.say("Код скопирован");}
                }).setNegativeButton("Закрыть",null).show();
            }else Screen.say("Профиль сохранён");
        };
        d.getButton(-1).setOnClickListener(save);d.getButton(-3).setOnClickListener(save);
    }
}
