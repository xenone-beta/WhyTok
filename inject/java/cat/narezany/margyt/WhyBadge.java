package cat.narezany.margyt;

import android.app.*;
import android.graphics.drawable.ColorDrawable;
import android.view.*;
import android.widget.*;
import android.content.*;

final class WhyBadge {
    static void show(Context c){
        Activity a=Watch.here();if(!Updater.alive(a))return;
        Skin s=Skin.forSettings(a);
        Dialog dialog=new Dialog(a);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box=new LinearLayout(a);box.setOrientation(LinearLayout.VERTICAL);box.setGravity(Gravity.CENTER_HORIZONTAL);
        int p=Updater.dp(a,20);box.setPadding(p,p,p,0);box.setBackground(Updater.bg(s.card,Updater.dp(a,16)));
        ImageView logo=new ImageView(a);logo.setImageBitmap(Badges.art(true));
        box.addView(logo,Updater.dp(a,60),Updater.dp(a,60));
        TextView title=Updater.label(a,"Разработчиком WhyTok",18,s.text,true);
        title.setPadding(0,p/2,0,p/3);box.addView(title);
        TextView text=Updater.label(a,WhyIdentity.description(WhyMember.handle(c)),14,s.muted(),false);
        text.setGravity(Gravity.CENTER);text.setPadding(0,0,0,p);box.addView(text);
        View line=new View(a);line.setBackgroundColor(0x20888888);box.addView(line,-1,1);
        TextView close=Updater.label(a,"Закрыть",16,s.text,true);close.setOnClickListener(v->dialog.dismiss());
        box.addView(close,-1,Updater.dp(a,50));dialog.setContentView(box);
        Window w=dialog.getWindow();if(w==null)return;
        w.setBackgroundDrawable(new ColorDrawable(0));dialog.show();
        w.setLayout(Math.min(Updater.dp(a,320),a.getResources().getDisplayMetrics().widthPixels-2*p),-2);
    }
}
