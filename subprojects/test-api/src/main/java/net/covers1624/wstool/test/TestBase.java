package net.covers1624.wstool.test;

import net.covers1624.wstool.api.Environment;
import net.covers1624.wstool.api.GitCommands;
import net.covers1624.wstool.api.TestToggles;

import java.nio.file.Path;
import java.util.Map;

/**
 * Created by covers1624 on 12/29/26.
 */
public class TestBase {

    protected static Environment testEnvironment(Path sysFolder, Path projectRoot) {
        var env = Environment.of(sysFolder, projectRoot);
        env.putService(TestToggles.class, new TestToggles(Map.of(
                TestToggles.FORCE_DEP_SYMLINKS, true,
                TestToggles.DISABLE_ASSETS, true
        )));
        env.putService(GitCommands.class, new GitCommands());
        return env;
    }
}
