package cat.narezany.margyt;

import java.util.regex.*;
import java.util.*;
import java.text.SimpleDateFormat;

final class WhyRelease {
    static final String DEVELOPER="7660009298303566862";
    static final String CHANNEL="https://t.me/WhyTokMod/";
    private static final Pattern POST=Pattern.compile("[1-9][0-9]{0,9}");
    private static final Pattern V=Pattern.compile("v?[0-9]{1,8}\\.[0-9]{1,8}\\.[0-9]{1,8}(?:-(?:alpha|beta)\\.[1-9][0-9]{0,7})?");
    final String version, note, post;
    WhyRelease(String v,String text,String id){
        v=v.trim(); id=id.trim(); text=text.trim();
        if(id.startsWith(CHANNEL))id=id.substring(CHANNEL.length());
        if(id.startsWith("/"))id=id.substring(1);
        if(!V.matcher(v).matches() || !POST.matcher(id).matches() || Long.parseLong(id)>2147483647L || text.isEmpty() || text.length()>800)
            throw new IllegalArgumentException();
        version=v.startsWith("v")?v.substring(1):v;
        post=id;note=text;
    }
    boolean after(String previous){
        return Community.newer(previous,version,Community.Channel.ALPHA,false,version.contains("-"));
    }
    String link(){return CHANNEL+post;}
    String body(){return note+"\n\n"+link();}
    static WhyRelease parse(String version,String body){
        String content=body.trim();
        int at=content.lastIndexOf('\n');
        if(at<0||!content.substring(at+1).trim().startsWith(CHANNEL))return null;
        try{return new WhyRelease(version,content.substring(0,at),content.substring(at+1));}
        catch(IllegalArgumentException ex){return null;}
    }
    private static String ago(long n,String one,String few,String many){
        long x=n%100, last=n%10;
        return n+" "+(x>=11&&x<=14?many:last==1?one:last>=2&&last<=4?few:many)+" назад";
    }
    static String age(long stamp,long now){
        if(stamp>100000000000L)stamp/=1000L;
        if(stamp<1000000000L||stamp>now+300L)return null;
        long diff=Math.max(0L,now-stamp);
        if(diff<60)return ago(diff,"секунду","секунды","секунд");
        if(diff<3600)return ago(diff/60,"минуту","минуты","минут");
        if(diff<86400)return ago(diff/3600,"час","часа","часов");
        if(diff<=604800)return ago(diff/86400,"день","дня","дней");
        Calendar c=Calendar.getInstance();c.setTimeInMillis(now*1000L);int year=c.get(Calendar.YEAR);
        c.setTimeInMillis(stamp*1000L);
        return new SimpleDateFormat(year==c.get(Calendar.YEAR)?"dd-MM":"dd-MM-yyyy",Locale.ROOT).format(c.getTime());
    }
}
