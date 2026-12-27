package cat.narezany.margyt;

import android.content.*;
import android.graphics.Color;
import android.os.*;
import android.text.*;
import android.text.style.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.lang.ref.WeakReference;

final class WhyProfile {
    private static final int WATCH=0x7e0c0572,ROW=0x7e0c0571;
    private static final LinkedHashMap<String,String> ids=new LinkedHashMap<String,String>(64,.75f,true){
        protected boolean removeEldestEntry(Map.Entry<String,String> e){return size()>(WhyEco.ram()?32:128);}
    };
    static SharedPreferences prefs(Context c){return c.getSharedPreferences(Margy.PREFS,0);}
    static Community.Role role(String uid){return WhyRelease.DEVELOPER.equals(uid)?Community.Role.DEVELOPER:null;}
    static void remember(String handle,String uid){
        if(handle==null||handle.length()<1||handle.length()>48||!Account.numeric(uid))return;
        if(handle.startsWith("@"))handle=handle.substring(1);
        if(WhyIdentity.developer(uid))WhyMember.remember(uid,handle,null);
        synchronized(ids){ids.put(handle.toLowerCase(Locale.ROOT),uid);}
    }
    static void attach(Object component,View root){
        if(root.getTag(WATCH) instanceof Watcher){
            Watcher existing=(Watcher)root.getTag(WATCH);
            existing.owner=new WeakReference<>(component);existing.schedule();return;
        }
        Watcher w=new Watcher(root,component);root.setTag(WATCH,w);
        root.addOnLayoutChangeListener(w);root.addOnAttachStateChangeListener(w);if(root.isAttachedToWindow())w.listen();w.schedule();
    }
    // Only the username belonging to this header can resolve an ID. A nickname alone isn't unique.
    private static final class Watcher implements Runnable,View.OnLayoutChangeListener,View.OnAttachStateChangeListener {
        final View root;
        WeakReference<Object> owner;
        int left,tries;
        long last;boolean pending;
        private final ViewTreeObserver.OnGlobalLayoutListener changes=()->{
            if(!rootVisible())return;
            long delay=last+220-android.os.SystemClock.uptimeMillis();
            if(delay<=0)schedule();
            else if(!pending)defer(delay);
        };
        void defer(long delay){pending=true;root.postDelayed(this,delay);}
        boolean rootVisible(){return root.isShown();}
        void listen(){
            ViewTreeObserver observer=root.getViewTreeObserver();
            if(observer.isAlive()){observer.removeOnGlobalLayoutListener(changes);observer.addOnGlobalLayoutListener(changes);}
        }
        Watcher(View v,Object o){root=v;owner=new WeakReference<>(o);}
        void schedule(){root.removeCallbacks(this);tries=0;pending=true;root.post(this);}
        public void onViewAttachedToWindow(View v){listen();schedule();}
        public void onViewDetachedFromWindow(View v){root.removeCallbacks(this);if(v.getViewTreeObserver().isAlive())v.getViewTreeObserver().removeOnGlobalLayoutListener(changes);}
        public void onLayoutChange(View v,int l,int t,int r,int b,int x,int y,int z,int h){schedule();}
        private TextView find(View v,int depth){
            if(depth>13||--left<0||v.getVisibility()!=View.VISIBLE)return null;
            if(v instanceof TextView && !(v instanceof EditText)){
                String s=plain((TextView)v);
                if(s.startsWith("@") && s.length()>1 && s.length()<=49 && s.indexOf(' ')<0)return (TextView)v;
            }
            if(v instanceof ViewGroup){
                ViewGroup g=(ViewGroup)v;
                for(int i=0;i<g.getChildCount() && left>0;i++){TextView t=find(g.getChildAt(i),depth+1);if(t!=null)return t;}
            }
            return null;
        }
        public void run(){
            pending=false;
            if(!root.isAttachedToWindow())return;
            try{
                last=android.os.SystemClock.uptimeMillis();left=130;TextView handle=find(root,0);
                if(handle!=null){
                    String key=plain(handle).substring(1).toLowerCase(Locale.ROOT);
                    String uid; synchronized(ids){uid=ids.get(key);}
                    Object model=ProfileVerdict.profileUser(owner.get());
                    WhyPeople.observe(model,NativeRead.uid(model),true);
                    String own=NativeRead.string(NativeRead.get(model,"getUniqueId"));
                    if(!own.isEmpty()&&!key.equalsIgnoreCase(own))uid=null;
                    if(key.equalsIgnoreCase(own)&&Account.numeric(NativeRead.uid(model)))uid=NativeRead.uid(model);
                    if(uid==null&&key.equalsIgnoreCase(Account.profileHandle())&&Account.liveId()!=null
                        &&Account.liveId().equals(Account.id()))uid=Account.liveId();
                    if(Account.numeric(uid)){
                        WhyMember.profile(root,model,uid,key);
                        String date=WhyMember.date(model,uid);
                        if(handle.getParent() instanceof LinearLayout &&
                            ((LinearLayout)handle.getParent()).getOrientation()==LinearLayout.VERTICAL){
                            LinearLayout container=(LinearLayout)handle.getParent();
                            ProfileVerdict.fallbackCard(container,uid);
                        }
                        display(handle,prefs(root.getContext()).getBoolean("why_uid",true)?uid:null,date);
                        return;
                    }
                    if(handle.getParent() instanceof LinearLayout)ProfileVerdict.fallbackCard((LinearLayout)handle.getParent(),null);
                    display(handle,null,"");
                }
            }catch(Throwable ignored){}
            if(++tries<5){pending=true;root.postDelayed(this,tries*140L);}
        }
    }
    private static final class Tail extends RelativeSizeSpan { Tail(){super(.87f);} }
    private static String plain(TextView v){
        CharSequence t=v.getText();if(t==null)return "";
        if(t instanceof Spanned){
            Spanned s=(Spanned)t;Tail[] a=s.getSpans(0,s.length(),Tail.class);
            if(a.length>0)return s.subSequence(0,s.getSpanStart(a[0])).toString().trim();
        }
        return t.toString().trim();
    }
    static void copy(Context c,String uid){
        android.content.ClipboardManager m=(android.content.ClipboardManager)c.getSystemService(Context.CLIPBOARD_SERVICE);
        if(m!=null){m.setPrimaryClip(ClipData.newPlainText("TikTok ID",uid));if(Build.VERSION.SDK_INT<33)Screen.say("ID скопирован");}
    }
    private static void display(TextView h,String uid,String date){
        if(!(h.getParent() instanceof ViewGroup))return;
        ViewGroup parent=(ViewGroup)h.getParent();
        TextView row=null;
        for(int i=0;i<parent.getChildCount();i++){
            View child=parent.getChildAt(i);
            if(child instanceof TextView&&child.getTag(ROW)==h)row=(TextView)child;
        }
        String id=uid==null?"":"TikTok ID  "+uid;
        if(!date.isEmpty())id+=(id.isEmpty()?"":"\n")+date;
        boolean vertical=parent instanceof LinearLayout&&((LinearLayout)parent).getOrientation()==LinearLayout.VERTICAL;
        if(row!=null && (id.isEmpty()||!vertical)){parent.removeView(row);row=null;}
        if(vertical&&!id.isEmpty()){
            if(row==null){
                row=new TextView(h.getContext());row.setTag(ROW,h);row.setTextSize(12);
                row.setGravity(h.getGravity());int pad=Updater.dp(h.getContext(),4);
                row.setPadding(h.getPaddingLeft(),pad,0,pad);
                parent.addView(row,parent.indexOfChild(h)+1,new LinearLayout.LayoutParams(-1,-2));
            }
            if(!id.contentEquals(row.getText())){
                row.setText(id);row.setTextColor(h.getCurrentTextColor());
                row.setContentDescription(uid==null?id:"Скопировать "+id);
                row.setOnClickListener(uid==null?null:v->copy(v.getContext(),uid));row.setClickable(uid!=null);
            }
            return;
        }
        String head=plain(h),suffix=id.isEmpty()?"":"\n"+id;
        if((head+suffix).contentEquals(h.getText()))return;
        CharSequence old=h.getText();
        SpannableStringBuilder out=new SpannableStringBuilder(old,0,Math.min(head.length(),old.length()));
        if(!suffix.isEmpty()){
            int start=out.length();out.append(suffix);
            out.setSpan(new Tail(),start,out.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if(uid!=null){
                out.setSpan(new ClickableSpan(){
                    public void onClick(View v){copy(v.getContext(),uid);}
                    public void updateDrawState(TextPaint paint){paint.setUnderlineText(false);}
                },start+1,start+1+"TikTok ID  ".length()+uid.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                Badge.listen(h);
            }
            h.setSingleLine(false);h.setMaxLines(3);h.setHorizontallyScrolling(false);
            if(uid!=null)h.setOnLongClickListener(v->{
                TextView t=(TextView)v;CharSequence displayed=t.getText();
                if(displayed instanceof Spanned&&((Spanned)displayed).getSpans(0,displayed.length(),Tail.class).length>0
                    &&(displayed.toString().contains("TikTok ID  "+uid+"\n")||displayed.toString().endsWith("TikTok ID  "+uid))){copy(v.getContext(),uid);return true;}
                return false;
            });
        }
        h.setText(out,TextView.BufferType.SPANNABLE);
    }
}
