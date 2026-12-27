package cat.narezany.margyt;

import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.util.*;

final class WhyVideo {
    static final String AUTO="why_focus_auto";
    private static final Map<View,Float> hidden=new WeakHashMap<>();
    private static WeakReference<View> caption=new WeakReference<>(null);
    private static WeakReference<View> anchor=new WeakReference<>(null);
    private static WeakReference<Object> current=new WeakReference<>(null);
    private static boolean auto,held;
    private static Runnable hold;
    private static float x,y;
    private static final Runnable dim=()->{
        View v=anchor.get();
        if(auto&&v!=null&&v.hasWindowFocus()&&visible(v))hide(v);
    };
    private static boolean visible(View v){
        if(v==null||!v.isShown()||v.getWindowVisibility()!=0)return false;
        Rect r=new Rect();
        return v.getGlobalVisibleRect(r)&&r.height()>=v.getRootView().getHeight()*.45f
            &&r.width()>=v.getRootView().getWidth()*.6f;
    }
    // VideoDescAssem exposes the caption. Stop at this item's container, before the next page.
    private static View cell(View caption){
        View at=caption,first=null;
        int h=caption.getRootView().getHeight(),w=caption.getRootView().getWidth();
        for(int i=0;i<18 && at!=null && at!=caption.getRootView();i++){
            String type=at.getClass().getName();
            if(type.contains("ViewPager")||type.contains("RecyclerView")||type.contains("DecorView"))break;
            if(h>0&&at.getHeight()>=h*.45f&&at.getWidth()>=w*.6f){
                if(first==null)first=at;
                if(at.findViewById(0x7f0a9a19)!=null)return at;
            }
            at=at.getParent() instanceof View?(View)at.getParent():null;
        }
        return first==null?caption:first;
    }
    static void selected(View view,Object post){
        if(view==null||post==null)return;
        caption=new WeakReference<>(view);
        View v=cell(view);
        if(v==null||post==null)return;
        if(v!=anchor.get()||post!=current.get())restore();
        anchor=new WeakReference<>(v);current=new WeakReference<>(post);
        auto=WhyProfile.prefs(v.getContext()).getBoolean(AUTO,false);
        arm(v);
        view.postDelayed(()->{
            if(view!=caption.get()||post!=current.get()||!view.isShown())return;
            View resolved=cell(view);
            if(resolved!=anchor.get()){restore();anchor=new WeakReference<>(resolved);arm(resolved);}
        },300);
    }
    static void resume(Activity a){
        View v=anchor.get();
        if(v!=null&&v.getRootView()==a.getWindow().getDecorView()){
            auto=WhyProfile.prefs(a).getBoolean(AUTO,false);arm(v);
        }
    }
    static void pause(Activity a){
        View v=anchor.get();
        if(v!=null&&v.getRootView()==a.getWindow().getDecorView())restore();
    }
    private static void restore(){
        View v=anchor.get();
        if(v!=null){v.removeCallbacks(dim);if(hold!=null)v.removeCallbacks(hold);}
        hold=null;
        for(Map.Entry<View,Float> entry:hidden.entrySet()){
            View t=entry.getKey();
            if(t!=null&&t.getAlpha()==0f)t.setAlpha(entry.getValue());
        }
        hidden.clear();
    }
    private static void arm(View v){
        v.removeCallbacks(dim);
        if(auto && hidden.isEmpty())v.postDelayed(dim,3500);
    }
    private static boolean under(View child,View root){
        for(View v=child;v!=null;v=v.getParent() instanceof View?(View)v.getParent():null)
            if(v==root)return true;
        return false;
    }
    private static void fade(View t){
        if(t!=null&&t.isShown()&&t.getAlpha()>0f){hidden.put(t,t.getAlpha());t.setAlpha(0f);}
    }
    private static void group(View v,View root,boolean rail){
        if(v==null||v==root||!under(v,root)||(!rail&&v.getHeight()>root.getHeight()*.45f))return;
        View best=v;
        while(best.getParent() instanceof View && best.getParent()!=root){
            View parent=(View)best.getParent();
            if(rail?parent.getWidth()>root.getWidth()*.32f:parent.getHeight()>root.getHeight()*.42f)break;
            best=parent;
        }
        fade(best);
    }
    private static void hide(View v){
        if(!visible(v)||!hidden.isEmpty()||ProfileLayout.visible(v.getRootView()))return;
        for(View slot:FeedRail.views())group(slot,v,true);
        group(v.findViewById(0x7f0a094b),v,true);
        group(v.findViewById(0x7f0a9a19),v,true);
        group(caption.get(),v,false);
        group(DateOverlay.authorView(),v,false);
        group(v.findViewById(0x7f0a2017),v,false);
        if(hidden.isEmpty()&&!auto)Screen.say("Элементы видео не найдены");
    }
    static boolean touch(Activity a,MotionEvent e,Window.Callback base){
        int action=e.getActionMasked();
        if(action==MotionEvent.ACTION_DOWN)held=false;
        if(held)return true;
        View v=anchor.get();
        if(v==null||v.getRootView()!=a.getWindow().getDecorView())return false;
        if(action==MotionEvent.ACTION_DOWN){
            boolean wasHidden=!hidden.isEmpty();
            restore();
            if(!visible(v))return false;
            if(wasHidden){held=true;arm(v);return true;}
            x=e.getRawX();y=e.getRawY();
            if(x<v.getRootView().getWidth()*.68f||ProfileLayout.visible(v.getRootView()))return false;
            View avatar=v.findViewById(0x7f0a9a19);
            Rect r=new Rect();
            if(avatar==null||!avatar.getGlobalVisibleRect(r)||!r.contains((int)x,(int)y))return false;
            Object post=current.get();
            if(NativeRead.get(post,"getAuthor")==null)return false;
            long down=e.getDownTime();float localX=e.getX(),localY=e.getY();
            hold=()->{
                hold=null;
                if(!Updater.alive(a)||!v.hasWindowFocus()||post!=current.get()||!visible(v)||!avatar.isShown())return;
                MotionEvent cancel=MotionEvent.obtain(down,android.os.SystemClock.uptimeMillis(),MotionEvent.ACTION_CANCEL,localX,localY,0);
                try{base.dispatchTouchEvent(cancel);}finally{cancel.recycle();}
                held=true;
                avatar.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                mini(a,post,avatar);
            };
            v.postDelayed(hold,Math.max(240,ViewConfiguration.getLongPressTimeout()-85));
        }else{
            if(hold!=null && (action!=MotionEvent.ACTION_MOVE ||
                Math.hypot(e.getRawX()-x,e.getRawY()-y)>ViewConfiguration.get(a).getScaledTouchSlop())){
                v.removeCallbacks(hold);hold=null;
            }
            if(auto&&(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL))arm(v);
        }
        return false;
    }
    private static void mini(Activity a,Object post,View avatar){
        Object user=NativeRead.get(post,"getAuthor");
        String uid=NativeRead.uid(user),tag=NativeRead.string(NativeRead.get(user,"getUniqueId"));
        String name=NativeRead.string(NativeRead.get(user,"getNickname"));
        WhyMember.remember(uid,tag,name);
        WhySheet s=new WhySheet(a,"Профиль автора");
        if(avatar!=null&&avatar.getWidth()>0&&avatar.getHeight()>0){
            try{
                Bitmap picture=Bitmap.createBitmap(160,160,Bitmap.Config.ARGB_8888);
                Canvas c=new Canvas(picture);c.scale(160f/avatar.getWidth(),160f/avatar.getHeight());avatar.draw(c);
                ImageView img=new ImageView(a);img.setImageBitmap(picture);s.body.addView(img,s.dp(68),s.dp(68));
            }catch(RuntimeException ignored){}
        }
        TextView title=s.text(name.isEmpty()?"@"+tag:name,19,true);
        if(WhyIdentity.developer(uid))Badge.ensureDeveloper(title,true);
        if(!tag.isEmpty()&&!name.isEmpty())s.text("@"+tag,14,false);
        if(Account.numeric(uid)){
            s.text("TikTok ID  "+uid,13,false).setOnClickListener(t->WhyProfile.copy(a,uid));
            String date=WhyMember.date(user,uid);if(!date.isEmpty())s.text(date,13,false);
        }
        String bio=NativeRead.string(NativeRead.get(user,"getSignature"));
        if(!bio.isEmpty())s.text(bio,14,false).setMaxLines(3);
        if(Account.numeric(uid))s.action("Скопировать ID",()->WhyProfile.copy(a,uid));
        if(avatar!=null)s.action("Открыть профиль",()->{
            for(View t=avatar;t!=null&&t!=anchor.get();t=t.getParent() instanceof View?(View)t.getParent():null)
                if(t.isClickable()&&t.performClick())return;
            Screen.say("Открой профиль нажатием на аватарку");
        });
        s.show();
    }
    static boolean menu(Activity a,Object post){
        View v=anchor.get();
        if(!visible(v)||v.getRootView()!=a.getWindow().getDecorView()||ProfileLayout.visible(v.getRootView())||post==null||
            !NativeRead.aid(post).equals(NativeRead.aid(current.get())))return false;
        v.removeCallbacks(dim);
        WhySheet s=new WhySheet(a,"Быстрые действия");
        s.action("Скрыть интерфейс до касания",()->hide(v));
        if(NativeRead.get(post,"getAuthor")!=null)s.action("Профиль автора",()->mini(a,post,v.findViewById(0x7f0a9a19)));
        s.action("Сохранить видео или фото",()->VideoActions.chooseDownload(a,post));
        s.action("Сохранить кадр",()->FrameCapture.capture(v,NativeRead.aid(post)));
        s.action("Скорость и перемотка",()->VideoActions.playback(a));
        s.action("О публикации",()->VideoStats.open(a,post));
        s.action("Другие действия",()->VideoActions.more(v,post));
        s.dialog.setOnDismissListener(d->{if(v==anchor.get())arm(v);});s.show();return true;
    }
    static boolean home(Activity a){return menu(a,current.get());}
}
