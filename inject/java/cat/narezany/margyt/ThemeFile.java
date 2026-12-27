package cat.narezany.margyt;

import java.io.*;
import java.util.*;
import java.nio.charset.StandardCharsets;

/** Restricted theme format. Only visual keys can cross the device boundary. */
final class ThemeFile {
    static final int LIMIT=16384;
    static final String MAGIC="WhyTok.Theme/1";
    static final Set<String> FLAGS=new LinkedHashSet<>(Arrays.asList(
        "theme_on","theme_material","theme_amoled","theme_gradient","accent_material"));
    static final Set<String> GLOBAL=new HashSet<>(Arrays.asList("md3_seed","ui_design"));
    static final Set<String> COLORS=new LinkedHashSet<>(Arrays.asList(
        "md3_seed","accent","accent_custom","like_color","comment_like_color","theme_text","theme_background"));
    static final Set<String> KEYS=new LinkedHashSet<>();
    static {
        for(String suffix:new String[]{"_light","_dark"}){
            COLORS.add("theme_background"+suffix);COLORS.add("theme_text"+suffix);
            for(String role:"accent background secondary_background surface text secondary_text divider selected_tab nav_icon control switch progress profile nickname".split(" "))
                COLORS.add("appearance_color_"+role+suffix);
        }
        KEYS.addAll(FLAGS);KEYS.addAll(COLORS);KEYS.add("theme_strength");KEYS.add("theme_preset");KEYS.add("ui_design");
    }
    static String encode(Map<String,?> input){
        StringBuilder text=new StringBuilder(MAGIC+"\n");
        for(String key:KEYS){
            Object v=input.get(key);if(v==null)continue;
            text.append(key).append('=');
            if(COLORS.contains(key))text.append(String.format(Locale.ROOT,"#%08X",(Integer)v));
            else text.append(v);
            text.append('\n');
        }
        return text.append("END\n").toString();
    }
    static Map<String,Object> decode(String file){
        if(file==null||file.length()>LIMIT)throw new IllegalArgumentException();
        String[] lines=file.replace("\r\n","\n").split("\n");
        if(lines.length<3||!MAGIC.equals(lines[0])||!"END".equals(lines[lines.length-1]))throw new IllegalArgumentException();
        Map<String,Object> values=new LinkedHashMap<>();
        for(int i=1;i<lines.length-1;i++){
            int sep=lines[i].indexOf('=');
            if(sep<1||lines[i].length()>90)throw new IllegalArgumentException();
            String key=lines[i].substring(0,sep),val=lines[i].substring(sep+1);
            if(!KEYS.contains(key)||values.containsKey(key))throw new IllegalArgumentException();
            Object value;
            if(FLAGS.contains(key)){
                if(!val.equals("true")&&!val.equals("false"))throw new IllegalArgumentException();
                value=Boolean.valueOf(val);
            }else if(COLORS.contains(key)){
                if(!val.matches("#[0-9A-Fa-f]{8}"))throw new IllegalArgumentException();
                int c=(int)Long.parseLong(val.substring(1),16);
                if(c!=0&&(c>>>24)!=255)throw new IllegalArgumentException();
                value=c;
            }else if("ui_design".equals(key)){
                if(!val.equals("native")&&!val.equals("glass")&&!val.equals("fluent"))throw new IllegalArgumentException();
                value=val;
            }else{
                int n=Integer.parseInt(val);
                if("theme_strength".equals(key)?n<0||n>100:n< -1||n>2)throw new IllegalArgumentException();
                value=n;
            }
            values.put(key,value);
        }
        if(!values.containsKey("ui_design"))throw new IllegalArgumentException();
        return values;
    }
    static Map<String,Object> read(InputStream in)throws IOException{
        ByteArrayOutputStream data=new ByteArrayOutputStream();
        byte[] chunk=new byte[2048];
        for(int n;(n=in.read(chunk))!=-1;){
            if(n<=0||data.size()+n>LIMIT)throw new IOException();
            data.write(chunk,0,n);
        }
        return decode(new String(data.toByteArray(),StandardCharsets.UTF_8));
    }
}
