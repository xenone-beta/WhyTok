package cat.narezany.margyt;

import android.app.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

final class WhySheet {
    final Activity a;
    final Dialog dialog;
    final LinearLayout body;
    final Skin skin;
    int dp(int n){return Updater.dp(a,n);}
    WhySheet(Activity activity,String title){
        a=activity;
        skin=Skin.forSettings(a);
        dialog=new Dialog(a);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        body=new LinearLayout(a);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding(0,dp(9),0,dp(10));
        GradientDrawable bg=Updater.bg(skin.card,0);
        float r=dp(17);
        bg.setCornerRadii(new float[]{r,r,r,r,0,0,0,0});
        body.setBackground(bg);
        View grip=new View(a);grip.setBackground(Updater.bg(0x50888888,dp(2)));
        body.addView(grip,dp(36),dp(4));
        text(title,16,true);
        ScrollView scroll=new ScrollView(a);scroll.addView(body);
        dialog.setContentView(scroll);
    }
    TextView text(String value,int size,boolean strong){
        TextView v=Updater.label(a,value,size,strong?skin.text:skin.muted(),strong);
        v.setGravity(Gravity.CENTER);v.setPadding(dp(18),dp(strong?14:4),dp(18),dp(strong?12:5));
        body.addView(v,-1,-2);return v;
    }
    void action(String value,Runnable run){
        View line=new View(a);line.setBackgroundColor(0x20888888);body.addView(line,-1,1);
        TextView v=Updater.label(a,value,16,skin.text,false);
        v.setGravity(Gravity.CENTER_VERTICAL);v.setMinHeight(dp(51));v.setPadding(dp(22),dp(8),dp(22),dp(8));
        android.util.TypedValue bg=new android.util.TypedValue();
        if(a.getTheme().resolveAttribute(android.R.attr.selectableItemBackground,bg,true)&&bg.resourceId!=0)v.setBackgroundResource(bg.resourceId);
        v.setOnClickListener(x->{dialog.dismiss();run.run();});body.addView(v,-1,-2);
    }
    void show(){
        if(!Updater.alive(a))return;
        action("Закрыть",()->{});
        Window w=dialog.getWindow();if(w==null)return;
        w.setBackgroundDrawable(new ColorDrawable(0));w.setGravity(Gravity.BOTTOM);
        dialog.setCanceledOnTouchOutside(true);dialog.show();w.setLayout(-1,-2);
    }
}
