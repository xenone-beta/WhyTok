package cat.narezany.margyt;

import java.util.*;

final class WhyTabRules {
    static final String[][] rows = {
        {"shop","Магазин","shop","tiktok shop","магазин tiktok","крамниця"},
        {"stem","STEM","стем"},
        {"community","Сообщество","community","спільнота","сообщества"},
        {"riverside","Риверсайд","riverside","риверсайд"},
        {"near","Рядом","nearby","поблизости","поруч","local","местное"},
        {"explore","Обзор","explore","discover","интересное","обнаружить"},
        {"live","LIVE","эфиры","прямой эфир","прямые эфиры"},
        {"friends","Друзья","friends","друзі"},
        {"following","Подписки","following","підписки"},
        {"inbox","Входящие","чаты","inbox","messages","вхідні"}
    };
    static String norm(CharSequence label) {
        return label==null || label.length()>64 ? "" : label.toString().replace('\u00a0',' ').trim().toLowerCase(Locale.ROOT);
    }
    static int anchor(String s) {
        switch(s) {
            case "for you": case "рекомендации": case "для тебя": case "для вас": case "рекомендації": return 1;
            case "home": case "главная": case "головна": return 2;
            case "profile": case "профиль": case "профіль": return 4;
            default: return 0;
        }
    }
    static Set<String> labels(Set<String> keys,String extra) {
        Set<String> out=new HashSet<>();
        for(String[] row:rows) if(keys.contains(row[0]))
            for(int i=1;i<row.length;i++) out.add(norm(row[i]));
        for(String word:extra.split("[,;\n]")) {
            String s=norm(word);
            if(!s.isEmpty() && anchor(s)==0 && !s.equals("+") && !s.matches("[0-9]+")) out.add(s);
        }
        return out;
    }
}
