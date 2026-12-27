package cat.narezany.margyt;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.regex.*;

/** The carrier has no UID, permissions, links, or executable content. Identity always comes from the TikTok model. */
final class StyleCode {
    static final String PREFIX="WT1_";
    private static final String DIGITS="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_";
    private static final Pattern CODE=Pattern.compile("(?<!\\S)WT1_([A-Za-z0-9_-]{4,76})(?!\\S)");
    final int font,ring,accent;
    final int[] colors;
    final String status;
    StyleCode(int f,int r,int a,int[] c,String status){
        if(f<0||f>6||r<0||r>6||a<0||a>5||c!=null&&(c.length<2||c.length>5))throw new IllegalArgumentException();
        this.font=f;this.ring=r;this.accent=a;this.colors=c==null?null:c.clone();
        this.status=status.trim();
        if(this.status.getBytes(StandardCharsets.UTF_8).length>38)throw new IllegalArgumentException();
        for(int i=0;i<this.status.length();){
            int cp=this.status.codePointAt(i);i+=Character.charCount(cp);
            if(Character.isISOControl(cp)||Character.getType(cp)==Character.FORMAT||Character.getType(cp)==Character.SURROGATE
                ||Character.getType(cp)==Character.PRIVATE_USE||cp==0x2028||cp==0x2029)throw new IllegalArgumentException();
        }
    }
    String encode(){
        byte[] text=status.getBytes(StandardCharsets.UTF_8);
        int n=colors==null?0:colors.length;
        byte[] data=new byte[3+3*n+text.length];
        data[0]=(byte)(font*16+ring);data[1]=(byte)(accent*16+n);
        int at=2;
        if(colors!=null)for(int rgb:colors)for(int shift=16;shift>=0;shift-=8)data[at++]=(byte)(rgb>>>shift);
        System.arraycopy(text,0,data,at,text.length);
        data[data.length-1]=check(data);
        StringBuilder out=new StringBuilder(PREFIX);int bits=0,buf=0;
        for(byte b:data){
            buf=(buf<<8)|(b&255);bits+=8;
            while(bits>=6){bits-=6;out.append(DIGITS.charAt((buf>>>bits)&63));}
        }
        if(bits>0)out.append(DIGITS.charAt((buf<<(6-bits))&63));
        return out.toString();
    }
    // A check byte catches truncated copies. It makes no claim about identity.
    private static byte check(byte[] data){
        int sum=31;for(int i=0;i<data.length-1;i++)sum=(sum*33+(data[i]&255))&255;return (byte)sum;
    }
    static StyleCode read(String bio){
        if(bio==null||bio.length()>2048||!bio.contains(PREFIX))return null;
        Matcher m=CODE.matcher(bio);if(!m.find())return null;
        String token=m.group(1);if(m.find())return null;
        byte[] data=new byte[token.length()*6/8];
        int bits=0,buf=0,at=0;
        for(int i=0;i<token.length();i++){
            buf=(buf<<6)|DIGITS.indexOf(token.charAt(i));bits+=6;
            if(bits>=8){bits-=8;data[at++]=(byte)(buf>>>bits);}
        }
        if(data.length<3||data[data.length-1]!=check(data))return null;
        int n=data[1]&15;if(n==1||n>5||data.length<3+n*3)return null;
        at=2;int[] colors=n==0?null:new int[n];
        for(int i=0;i<n;i++)colors[i]=0xff000000|((data[at++]&255)<<16)|((data[at++]&255)<<8)|(data[at++]&255);
        try{
            StyleCode p=new StyleCode((data[0]&255)>>4,data[0]&15,(data[1]&255)>>4,colors,
                new String(data,at,data.length-1-at,StandardCharsets.UTF_8));
            return p.encode().equals(PREFIX+token)?p:null;
        }catch(IllegalArgumentException ex){return null;}
    }
    @Override public boolean equals(Object other){
        if(!(other instanceof StyleCode))return false;
        StyleCode b=(StyleCode)other;
        return font==b.font&&ring==b.ring&&accent==b.accent&&status.equals(b.status)&&Arrays.equals(colors,b.colors);
    }
    @Override public int hashCode(){return Arrays.hashCode(colors)+status.hashCode()+font*100+ring*10+accent;}
}
