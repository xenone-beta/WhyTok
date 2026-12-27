package cat.narezany.margyt;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;

import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.concurrent.*;
import java.lang.ref.WeakReference;

final class WhyChat implements Runnable,ViewTreeObserver.OnGlobalLayoutListener {
    static final int PICK=17532;
    static final String KEY="why_chat_background";
    private static final int WATCH=0x7e0c0710, BEFORE=0x7e0c0711;
    private static final ExecutorService io=Executors.newSingleThreadExecutor();
    private static volatile WeakReference<Bitmap> cached=new WeakReference<>(null);
    private static volatile int revision;
    private static final String[] choices={"Как в TikTok","Сумерки","Лаванда","Графит","Фото из галереи"};
    private static final int[][] colors={{},{0xff061d30,0xff29334f,0xff3d2345},{0xffe6f4fa,0xffe1dbf7,0xfffae7ed},{0xff0a0a0d,0xff28282d}};
    private final Activity a;
    private final View root;
    private boolean scheduled,loading;
    private int mode;
    private boolean clear;
    private WhyChat(Activity activity,View decor){a=activity;root=decor;}
    static int choice(Context c){
        int n=WhyProfile.prefs(c).getInt(KEY,0);return n<0||n>=choices.length?0:n;
    }
    private static File file(Context c){return new File(c.getFilesDir(),"why_chat.jpg");}
    static String label(Context c){return choices[choice(c)];}
    static void choose(SettingsActivity a){
        WhySheet sheet=new WhySheet(a,"Обои чатов");
        sheet.text("На этом устройстве для всех переписок",14,false);
        for(int i=0;i<choices.length;i++){
            int n=i;
            sheet.action((choice(a)==n?"✓  ":"")+choices[n],()->{
                if(n==4){
                    try{a.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),PICK);}
                    catch(RuntimeException e){Screen.say("Не удалось открыть галерею");}
                }else{
                    revision++;cached.clear();WhyProfile.prefs(a).edit().putInt(KEY,n).apply();
                    io.execute(()->file(a).delete());a.wallChanged();
                }
            });
        }
        sheet.show();
    }
    static void picked(SettingsActivity a,Uri uri){
        if(!"content".equals(uri.getScheme())){Screen.say("Выбери изображение через галерею");return;}
        int request=++revision;
        io.execute(()->{
            File temp=new File(a.getFilesDir(),"why_chat.tmp");
            try{
                BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;
                try(InputStream in=a.getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,opts);}
                int edge=Math.max(opts.outWidth,opts.outHeight);
                if(edge<=0||edge>32000)throw new IOException();
                opts.inJustDecodeBounds=false;opts.inSampleSize=1;
                while(edge/opts.inSampleSize>1920)opts.inSampleSize*=2;
                Bitmap b;
                try(InputStream in=a.getContentResolver().openInputStream(uri)){b=BitmapFactory.decodeStream(in,null,opts);}
                if(b==null)throw new IOException();
                try(OutputStream stream=new FileOutputStream(temp)){
                    if(!b.compress(Bitmap.CompressFormat.JPEG,90,stream))throw new IOException();
                }
                if(request!=revision)return;
                if(!temp.renameTo(file(a)))throw new IOException();
                cached=new WeakReference<>(b);
                WhyProfile.prefs(a).edit().putInt(KEY,4).apply();
                a.runOnUiThread(()->{if(Updater.alive(a))a.wallChanged();});
            }catch(Exception|OutOfMemoryError ex){a.runOnUiThread(()->Screen.say("Не удалось прочитать фото"));}
            finally{temp.delete();}
        });
    }
    static void attach(Activity a){
        if(a instanceof SettingsActivity)return;
        View root=a.getWindow().getDecorView();
        WhyChat watcher=(WhyChat)root.getTag(WATCH);
        if(watcher==null){
            watcher=new WhyChat(a,root);root.setTag(WATCH,watcher);
            root.getViewTreeObserver().addOnGlobalLayoutListener(watcher);
        }
        int n=choice(a);watcher.clear=watcher.clear||(watcher.mode!=0&&n==0);watcher.mode=n;watcher.onGlobalLayout();
    }
    public void onGlobalLayout(){
        if((mode!=0||clear)&&!scheduled&&root.getWindowVisibility()==View.VISIBLE)scheduled=root.postDelayed(this,160);
    }
    private static final class Back {
        final Drawable old;
        final int revision,mode;
        final Drawable drawn;
        Back(View view,int n,Drawable d){old=view.getBackground();mode=n;revision=WhyChat.revision;drawn=d;}
    }
    private static final class Photo extends Drawable {
        final Bitmap picture;
        final Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG);
        final Rect src=new Rect();
        Photo(Bitmap pic){picture=pic;}
        protected void onBoundsChange(Rect b){
            if(b.isEmpty())return;
            int w=picture.getWidth(),h=picture.getHeight();
            float ratio=Math.min((float)w/b.width(),(float)h/b.height());
            int dx=(w-Math.round(b.width()*ratio))/2,dy=(h-Math.round(b.height()*ratio))/2;
            src.set(dx,dy,w-dx,h-dy);
        }
        public void draw(Canvas c){c.drawBitmap(picture,src,getBounds(),paint);c.drawColor(0x35000000);}
        public void setAlpha(int a){paint.setAlpha(a);}
        public void setColorFilter(ColorFilter f){paint.setColorFilter(f);}
        public int getOpacity(){return PixelFormat.OPAQUE;}
    }
    private void paint(View list){
        Back was=(Back)list.getTag(BEFORE);
        if(was!=null){
            if(was.mode==mode&&was.revision==revision&&list.getBackground()==was.drawn)return;
            if(list.getBackground()==was.drawn)list.setBackground(was.old);
            list.setTag(BEFORE,null);
        }
        if(mode==0)return;
        Drawable bg;
        if(mode==4){
            Bitmap pic=cached.get();
            if(pic==null){
                if(!loading){
                    loading=true;int stamp=revision;
                    io.execute(()->{
                        Bitmap value=null;
                        try{value=BitmapFactory.decodeFile(file(a).getPath());}catch(OutOfMemoryError ignored){}
                        Bitmap ready=value;
                        a.runOnUiThread(()->{
                            loading=false;
                            if(stamp!=revision||!Updater.alive(a)||mode!=4)return;
                            if(ready==null){mode=0;return;}
                            cached=new WeakReference<>(ready);onGlobalLayout();
                        });
                    });
                }
                return;
            }
            bg=new Photo(pic);
        }else bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,colors[mode]);
        list.setTag(BEFORE,new Back(list,mode,bg));list.setBackground(bg);
    }
    public void run(){
        scheduled=false;
        if(!root.isShown()||!Updater.alive(a))return;
        try{
            // 48.3.3 layout roots cms, cmt, cn4 and cn5. Limit changes to the conversation.
            View chat=root.findViewById(0x7f0a1557);
            if(chat==null||!chat.isShown()||chat.findViewById(0x7f0a154b)==null)return;
            View list=chat.findViewById(0x7f0a1553);
            if(list!=null){paint(list);clear=false;}
        }catch(RuntimeException ignored){}
    }
}
