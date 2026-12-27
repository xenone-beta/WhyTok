package cat.narezany.margyt;

import java.text.SimpleDateFormat;
import java.util.*;

final class WhyIdentity {
    private static final long EARLIEST=1388534400000L;
    static long valid(long value,long now){
        if(value<=0)return 0;
        long ms=value<100000000000L?value*1000:value;
        return ms>=EARLIEST && ms<=now ? ms:0;
    }
    static long estimate(String id,long now){
        if(id==null||id.length()<16||id.length()>20)return 0;
        try{
            // Shift the positive decimal ID using division, including on Android 6.
            java.math.BigInteger n=new java.math.BigInteger(id);
            if(n.signum()<=0||n.bitLength()>64)return 0;
            return valid(n.shiftRight(32).longValue(),now);
        }catch(NumberFormatException ignored){return 0;}
    }
    static String date(long exact,String id,long now){
        long ms=valid(exact,now);
        boolean guessed=ms==0;
        if(guessed)ms=estimate(id,now);
        if(ms==0)return "";
        return (guessed?"Регистрация ≈ ":"Регистрация · ")+
            new SimpleDateFormat("dd.MM.yyyy",Locale.ROOT).format(new Date(ms));
    }
    static boolean developer(String uid){return WhyRelease.DEVELOPER.equals(uid);}
    static String handle(String value){
        if(value==null)return "";
        if(value.startsWith("@"))value=value.substring(1);
        return value.matches("[a-zA-Z0-9._]{1,48}")?value:"";
    }
    static String description(String user){
        String tag=handle(user);
        return (tag.isEmpty()?"Этот пользователь":"@"+tag)+" является членом команды разработчиков WhyTok";
    }
}
