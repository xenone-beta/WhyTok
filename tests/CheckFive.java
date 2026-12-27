package cat.narezany.margyt;
import java.io.*;
import java.util.*;
import java.nio.charset.StandardCharsets;

public class CheckFive {
    static void expect(boolean b){if(!b)throw new AssertionError();}
    static void invalid(String str){
        try{ThemeFile.decode(str);throw new AssertionError(str);}catch(IllegalArgumentException correct){}
    }
    public static void main(String[] args)throws Exception{
        int cases=0;
        for(int f=0;f<=6;f++)for(int r=0;r<=6;r++)for(int a=0;a<6;a++)
        for(int n:new int[]{0,2,3,4,5})for(String status:new String[]{"","В пути","текст 123","⭐","абвгдежзийклмнопрст"}){
            int[] c=n==0?null:new int[n];
            for(int i=0;i<n;i++)c[i]=0xff000000|i*0x373327;
            StyleCode p=new StyleCode(f,r,a,c,status);String encoded=p.encode();
            expect(encoded.length()<=80);
            expect(p.equals(StyleCode.read("bio\n"+encoded+"\n")));
            expect(StyleCode.read(encoded+" "+encoded)==null);
            expect(StyleCode.read("user"+encoded)==null);
            expect(StyleCode.read(encoded+"!")==null);
            cases++;
        }
        try{new StyleCode(0,0,0,null,"абвгдежзийклмнопрсту");throw new AssertionError();}catch(IllegalArgumentException ok){}
        expect(StyleCode.read(null)==null&&StyleCode.read("WT1_xxxx")==null);
        for(String bad:new String[]{"unknown=true","why_status_123=hey","account_id=777","ui_design=fluent","accent=#12","theme_preset=6","theme_strength=-1","theme_on=1","theme_on=true\ntheme_on=false","theme_strength=101","theme_text_dark=#00FF1122"}){
            invalid(ThemeFile.MAGIC+"\nui_design=native\n"+bad+"\nEND\n");
        }
        invalid("WhyTok.Theme/2\nui_design=glass\nEND");
        invalid("WhyTok.Theme/1\nui_design=glass");
        try{ThemeFile.read(new ByteArrayInputStream(new byte[ThemeFile.LIMIT+1]));throw new AssertionError();}catch(IOException ok){}
        Map<String,Object> input=new LinkedHashMap<>();
        input.put("ui_design","native");input.put("theme_strength",71);input.put("theme_preset",2);
        for(String k:ThemeFile.COLORS)input.put(k,0xfffc1234);
        for(String k:ThemeFile.FLAGS)input.put(k,true);
        Map<String,Object> settings=new HashMap<>(input);
        settings.put("account_sec_id","private");settings.put("why_history",true);settings.put("why_status_123","private");
        String raw=ThemeFile.encode(settings);
        expect(!raw.contains("private")&&!raw.contains("history"));
        expect(input.equals(ThemeFile.read(new ByteArrayInputStream(raw.replace("\n","\r\n").getBytes(StandardCharsets.UTF_8)))));
        try(InputStream sample=new FileInputStream("tests/WhyTok-Polar.wtheme")){Map<String,Object> preset=ThemeFile.read(sample);expect(preset.size()==34&&preset.equals(ThemeFile.decode(ThemeFile.encode(preset))));}
        System.out.println("OK — "+cases+" profile round trips, theme keys "+input.size()+", export privacy, invalid imports rejected");
    }
}
