package cat.narezany.margyt;
import java.util.TimeZone;

public class CheckSeven {
    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        long now=java.time.Instant.parse("2026-12-27T00:00:00Z").toEpochMilli();
        long exact=java.time.Instant.parse("2020-02-29T13:15:00Z").toEpochMilli();
        String id=WhyRelease.DEVELOPER;
        assert WhyIdentity.developer("7660009298303566862");
        assert !WhyIdentity.developer("7660009298303566861");
        assert !WhyIdentity.developer(null);
        assert WhyIdentity.date(exact,id,now).equals("Регистрация · 29.02.2020");
        assert WhyIdentity.date(exact/1000,id,now).equals(WhyIdentity.date(exact,id,now));
        assert WhyIdentity.date(0,id,now).startsWith("Регистрация ≈ ");
        assert WhyIdentity.date(now+1,id,now).equals(WhyIdentity.date(0,id,now));
        assert WhyIdentity.date(0,null,now).isEmpty();
        for(String bad:new String[]{"","1","1234","-1000000000000000","20000000000000000000","invalid","18446744073709551615"})
            assert WhyIdentity.date(0,bad,now).isEmpty();
        assert WhyIdentity.description("@demo.tt").equals("@demo.tt является членом команды разработчиков WhyTok");
        assert WhyIdentity.description("demo.tt").equals(WhyIdentity.description("@demo.tt"));
        assert !WhyIdentity.description("@").contains("@");
        assert WhyIdentity.handle("name\nline").isEmpty();
        System.out.println("OK — developer UID, username, registration date, invalid and missing timestamps");
    }
}
