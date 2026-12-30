package net.covers1624.wstool.test;

import net.covers1624.quack.net.httpapi.HttpEngine;
import net.covers1624.quack.net.httpapi.okhttp.OkHttpEngine;
import net.covers1624.wstool.api.Environment;
import net.covers1624.wstool.api.GitCommands;
import net.covers1624.wstool.api.JdkProvider;
import net.covers1624.wstool.api.TestToggles;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.nio.file.Path;
import java.util.Map;

/**
 * Created by covers1624 on 12/29/26.
 */
public class TestBase {

    @RegisterExtension
    private static final CachedGitCommands GIT = new CachedGitCommands();

    private static final Environment ROOT_ENV = Environment.of();

    static {
        ROOT_ENV.putService(HttpEngine.class, OkHttpEngine.create());
        ROOT_ENV.putService(JdkProvider.class, new JdkProvider(ROOT_ENV));
        ROOT_ENV.putService(GitCommands.class, GIT);
        ROOT_ENV.putService(TestToggles.class, new TestToggles(Map.of(
                TestToggles.FORCE_DEP_SYMLINKS, true,
                TestToggles.DISABLE_ASSETS, true
        )));
    }

    public static GitCommands git() {
        return GIT;
    }

    protected static Environment testEnvironment(Path projectRoot) {
        var env = Environment.of(ROOT_ENV.systemFolder(), projectRoot);
        env.putService(HttpEngine.class, ROOT_ENV.getService(HttpEngine.class));
        env.putService(JdkProvider.class, ROOT_ENV.getService(JdkProvider.class));
        env.putService(GitCommands.class, ROOT_ENV.getService(GitCommands.class));
        env.putService(TestToggles.class, ROOT_ENV.getService(TestToggles.class));
        return env;
    }
}
