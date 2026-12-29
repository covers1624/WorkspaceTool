package net.covers1624.wstool.api;

import java.util.Map;

/**
 * Created by covers1624 on 12/29/26.
 */
public class TestToggles {

    public static final String FORCE_DEP_SYMLINKS = "force-dep-symlinks";
    public static final String DISABLE_ASSETS = "disable-assets";

    private final Map<String, Boolean> flags;

    public TestToggles(Map<String, Boolean> flags) {
        this.flags = flags;
    }

    public static boolean getFlag(Environment env, String flag) {
        var service = env.findService(TestToggles.class);
        if (service == null) return false;

        return service.flags.get(flag);
    }
}
