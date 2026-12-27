package cat.narezany.margyt;
import java.util.*;
public class CheckTabs {
    public static void main(String[] args) {
        Set<String> keys=new HashSet<>();
        assert WhyTabRules.labels(keys,"").isEmpty();
        for(String[] r:WhyTabRules.rows) {
            assert keys.add(r[0]);
            Set<String> one=WhyTabRules.labels(Collections.singleton(r[0]),"");
            for(int i=1;i<r.length;i++) {
                String s=WhyTabRules.norm(r[i]);
                assert one.contains(s) && WhyTabRules.anchor(s)==0;
            }
        }
        Set<String> all=WhyTabRules.labels(keys,"  КаЗань , Главная; PROFILE, Рекомендации, +, 15, For You, ,Профіль");
        for(String s:new String[]{"shop","магазин","stem","сообщество","riverside","казань","входящие"}) assert all.contains(s);
        for(String s:new String[]{"главная","profile","рекомендации","+","15","for you","","профіль","мой магазин"}) assert !all.contains(s);
        assert WhyTabRules.anchor("рекомендации")==1;
        assert (WhyTabRules.anchor("главная")|WhyTabRules.anchor("профиль"))==6;
        System.out.println("OK — tab switches, custom labels and protected navigation");
    }
}
