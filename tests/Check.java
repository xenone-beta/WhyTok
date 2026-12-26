import cat.narezany.margyt.Community;
import static cat.narezany.margyt.Community.Channel.*;
import static cat.narezany.margyt.Community.newer;
import java.util.*;
class Check {
    public static void main(String[] args) {
        assert Community.bundled().lookup("7660009298303566862")==Community.Role.DEVELOPER;
        assert Community.bundled().lookup("7660009298303566863")==null;
        Community c=new Community(Arrays.asList("9007199254740993"),Arrays.asList("42"));
        assert c.lookup("9007199254740993")==Community.Role.DEVELOPER;
        assert c.lookup("42")==Community.Role.SUPPORTER;
        assert c.lookup("@42")==null && c.lookup("9007199254740992")==null;
        for (String invalid : new String[]{"42","0","@name","01"}) {
            try { new Community(Arrays.asList("42"), Arrays.asList(invalid)); throw new AssertionError(); }
            catch (IllegalArgumentException expected) {}
        }
        assert newer("0.1.0-alpha.1","v0.1.0-beta.1",BETA,false,true);
        assert newer("0.1.0-beta.2","v0.1.0",STABLE,false,false);
        assert newer("0.9.9","v0.10.0",STABLE,false,false);
        assert !newer("0.9.9","v0.10.0",STABLE,true,false);
        assert !newer("0.9.9","v0.10.0-beta.1",STABLE,false,true);
        assert !newer("0.9.9","v0.10.0-alpha.1",BETA,false,true);
        assert !newer("0.9.9","v0.10.0",ALPHA,false,true);
        assert !newer("0.9.9","v0.9.9",ALPHA,false,false);
        assert !newer("0.9.9","latest",ALPHA,false,false);
        System.out.println("OK");
    }
}
