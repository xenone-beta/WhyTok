package cat.narezany.margyt;

import java.util.*;
import java.util.regex.*;

public final class Community {
    public static final String VERSION = "0.1.0-alpha.3";
    public static final String REPO = "xenone-beta/WhyTok";
    public static final String RELEASES = "https://api.github.com/repos/"+REPO+"/releases?per_page=100";
    public static final String BADGES = "https://raw.githubusercontent.com/"+REPO+"/main/whytok-badges.json";
    public enum Role { DEVELOPER, SUPPORTER }
    public enum Channel { STABLE, BETA, ALPHA }
    private final Map<String,Role> roles = new HashMap<>();

    public static Community bundled() {
        return new Community(Collections.singletonList("7660009298303566862"), Collections.<String>emptyList());
    }

    public Community(Collection<String> developers, Collection<String> supporters) {
        add(developers, Role.DEVELOPER);
        add(supporters, Role.SUPPORTER);
    }
    private void add(Collection<String> ids, Role role) {
        for (String id : ids) {
            if (id == null || !id.matches("[1-9][0-9]{0,19}") || roles.put(id,role)!=null)
                throw new IllegalArgumentException("Invalid or duplicate UID");
        }
    }
    public Role lookup(String uid) { return roles.get(uid); }

    private static final Pattern TAG = Pattern.compile(
        "^v?([0-9]{1,8})[.]([0-9]{1,8})[.]([0-9]{1,8})(?:-(alpha|beta)[.]([0-9]{1,8}))?$");
    private static int[] parse(String tag) {
        Matcher m = TAG.matcher(tag);
        if (!m.matches()) return null;
        return new int[]{Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)),
            Integer.parseInt(m.group(3)), "alpha".equals(m.group(4)) ? 2 :
            "beta".equals(m.group(4)) ? 1 : 0, m.group(5)==null ? 0 : Integer.parseInt(m.group(5))};
    }
    public static boolean newer(String current, String candidate, Channel channel,
                                boolean draft, boolean prerelease) {
        if (draft || candidate==null || current==null) return false;
        int[] a=parse(current), b=parse(candidate);
        if (a==null || b==null || b[3]>channel.ordinal() || prerelease!=(b[3]!=0)) return false;
        for (int i=0;i<5;i++) {
            if (a[i]!=b[i]) return i==3 ? b[i]<a[i] : b[i]>a[i];
        }
        return false;
    }
}
