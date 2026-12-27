package cat.narezany.margyt;

import android.app.Activity;
import android.content.*;
import android.view.*;
import android.widget.TextView;
import java.util.*;
import java.lang.ref.WeakReference;

final class WhyTabs implements ViewTreeObserver.OnGlobalLayoutListener, Runnable {
    static final String EXTRA="why_hidden_titles", PREFIX="why_hide_tab_";
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences(Margy.PREFS,0); }
    private static WeakReference<WhyTabs> current=new WeakReference<>(null);
    private final View root;
    private final Set<String> labels;
    private final Map<View,String> hidden=new WeakHashMap<>();
    private boolean pending;
    private int budget;
    private final int[] loc=new int[2];
    private int origin;
    private WhyTabs(View root,Set<String> labels){this.root=root;this.labels=labels;}

    static void attach(Activity a) {
        SharedPreferences p=prefs(a);
        Set<String> keys=new HashSet<>();
        for(String[] row:WhyTabRules.rows) if(p.getBoolean(PREFIX+row[0],false)) keys.add(row[0]);
        Set<String> labels=WhyTabRules.labels(keys,p.getString(EXTRA,""));
        View root=a.getWindow().getDecorView();
        WhyTabs old=current.get();
        if(old!=null) {
            if(old.root==root && old.labels.equals(labels)){old.onGlobalLayout();return;}
            old.root.removeCallbacks(old);
            ViewTreeObserver observer=old.root.getViewTreeObserver();
            if(observer.isAlive())observer.removeOnGlobalLayoutListener(old);
            for(View v:old.hidden.keySet())restore(v);
            current.clear();
        }
        if(labels.isEmpty())return;
        WhyTabs tabs=new WhyTabs(root,labels);
        current=new WeakReference<>(tabs);
        root.getViewTreeObserver().addOnGlobalLayoutListener(tabs);
        tabs.onGlobalLayout();
    }
    private static void restore(View v){
        if(v!=null && v.getVisibility()==View.GONE)v.setVisibility(View.VISIBLE);
    }
    public void onGlobalLayout(){
        if(!pending && root.getWindowVisibility()==View.VISIBLE)pending=root.postDelayed(this,220);
    }
    public void run(){
        pending=false;
        if(!root.isShown() || current.get()!=this)return;
        budget=850;
        root.getLocationOnScreen(loc);
        origin=loc[1];
        Iterator<Map.Entry<View,String>> it=hidden.entrySet().iterator();
        while(it.hasNext()){
            Map.Entry<View,String> e=it.next();
            View v=e.getKey();
            if(v==null || !v.isAttachedToWindow() || !e.getValue().equals(label(v,0))){
                restore(v);it.remove();
            }
        }
        visit(root,0);
    }
    private void visit(View v,int depth) {
        if(!(v instanceof ViewGroup)||depth>42 || --budget<0 || v.getVisibility()!=View.VISIBLE)return;
        ViewGroup g=(ViewGroup)v;
        int h=root.getHeight();
        g.getLocationOnScreen(loc);
        int y=loc[1]-origin, end=y+g.getHeight();
        if(end<=0 || y>=h || (y>h*.21f && end<h*.79f))return;
        boolean top=y>=-h*.03f && end<=h*.22f;
        boolean bottom=y>=h*.78f && end<=h*1.04f;
        int n=g.getChildCount();
        if((top||bottom) && n>=2 && n<=24 && g.getWidth()>=root.getWidth()*.30f && g.getHeight()<=h*.16f){
            int mask=0;
            String[] words=new String[n];
            for(int i=0;i<n;i++){
                View child=g.getChildAt(i);
                words[i]=label(child,0);
                if(child.getVisibility()==View.VISIBLE)mask|=WhyTabRules.anchor(words[i]);
            }
            if(top ? (mask&1)!=0 : (mask&6)==6) {
                for(int i=0;i<n;i++){
                    View child=g.getChildAt(i);
                    if(child.getVisibility()==View.VISIBLE && labels.contains(words[i])){
                        hidden.put(child,words[i]);
                        child.setVisibility(View.GONE);
                    }
                }
            }
        }
        for(int i=0;i<n && budget>0;i++)visit(g.getChildAt(i),depth+1);
    }
    private String label(View v,int depth){
        String s=WhyTabRules.norm(v instanceof TextView ? ((TextView)v).getText():v.getContentDescription());
        if(WhyTabRules.anchor(s)!=0 || labels.contains(s))return s;
        if(depth<3 && v instanceof ViewGroup){
            ViewGroup group=(ViewGroup)v;
            for(int i=0;i<Math.min(8,group.getChildCount());i++){
                String nested=label(group.getChildAt(i),depth+1);
                if(!nested.isEmpty())return nested;
            }
        }
        return "";
    }
}
