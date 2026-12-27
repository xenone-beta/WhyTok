package cat.narezany.margyt;
import java.util.TimeZone;
public class CheckWhy {
    static void expect(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        long now=java.time.Instant.parse("2026-12-27T00:00:00Z").getEpochSecond();
        long[] times={0,1,2,11,21,59,60,120,3600,10800,86400,259200,604800,604801,365*86400};
        String[] want={"0 секунд назад","1 секунду назад","2 секунды назад","11 секунд назад","21 секунду назад","59 секунд назад","1 минуту назад","2 минуты назад","1 час назад","3 часа назад","1 день назад","3 дня назад","7 дней назад","19-12","27-12-2025"};
        for(int i=0;i<times.length;i++){
            long stamp=now-times[i];
            expect(want[i].equals(WhyRelease.age(stamp,now)));
            expect(want[i].equals(WhyRelease.age(stamp*1000L,now)));
        }
        expect(WhyRelease.age(0,now)==null&&WhyRelease.age(now+900,now)==null);
        for(String post:new String[]{"42","/42","https://t.me/WhyTokMod/42"}){
            WhyRelease r=new WhyRelease("v0.1.0-alpha.6","Интерфейс\nИсправления",post);
            expect(r.after(Community.VERSION)&&!r.after("0.1.0"));
            expect(r.link().equals("https://t.me/WhyTokMod/42"));
            WhyRelease copy=WhyRelease.parse(r.version,r.body().replace("\n","\r\n"));
            expect(copy!=null&&copy.post.equals("42")&&copy.version.equals(r.version));
        }
        for(String bad:new String[]{"","0","042","../abc","12?to=a","1/2","https://t.me/Other/12","https://t.me/WhyTokMod/2#x","12345678910"}){
            try{new WhyRelease("0.2.0","text",bad);throw new AssertionError();}catch(IllegalArgumentException ok){}
        }
        expect(WhyRelease.parse("1.0.0","notes\nhttps://fake.t.me/WhyTokMod/1")==null);
        expect(WhyRelease.parse("1.0.0","notes\nhttps://t.me/WhyTokMod/1\nextra")==null);
        expect(Community.bundled().lookup(WhyRelease.DEVELOPER)==Community.Role.DEVELOPER);
        System.out.println("OK — dates, developer, versions, Telegram destinations, release round-trip");
    }
}
