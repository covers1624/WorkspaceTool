package net.covers1624.wstool.minecraft;

import net.covers1624.quack.io.IOUtils;
import net.covers1624.quack.net.httpapi.HttpEngine;
import net.covers1624.quack.net.httpapi.okhttp.OkHttpEngine;
import net.covers1624.wstool.api.Environment;
import net.covers1624.wstool.api.JdkProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Created by covers1624 on 12/27/26.
 */
public class JSTExecutorTests {

    // TODO all of this goes into some base util?
    private static final HttpEngine HTTP_ENGINE = OkHttpEngine.create();
    private static final Environment ENV = Environment.of();

    static {
        ENV.putService(HttpEngine.class, HTTP_ENGINE);
    }

    private static final JdkProvider JDK_PROVIDER = new JdkProvider(ENV);

    static {
        ENV.putService(JdkProvider.class, JDK_PROVIDER);
    }

    private static final String EXAMPLE_PRIVATE = """
            package com.example;
            
            public class Example {
                private String myField;
                private void myMethod();
            }
            """;

    private static final String EXAMPLE_PUBLIC = """
            package com.example;
            
            public class Example {
                public String myField;
                public void myMethod();
            }
            """;

    private static final String EXAMPLE2_PUBLIC = """
            package net.example;
            
            public class Example2 {
                public String myField;
                public void myMethod();
            }
            """;

    @ValueSource (booleans = { false, true })
    @ParameterizedTest
    public void testAccessTransform(boolean multipleSrcDirs, @TempDir Path tempDir) throws IOException {
        var jst = new JSTExecutor(ENV);
        List<Path> srcDirs = new ArrayList<>();

        var srcDir = tempDir.resolve("src");
        var exampleJava = srcDir.resolve("com/example/Example.java");
        Files.writeString(IOUtils.makeParents(exampleJava), EXAMPLE_PRIVATE);

        srcDirs.add(srcDir);

        if (multipleSrcDirs) {
            var src2Dir = tempDir.resolve("src2");
            var example2 = src2Dir.resolve("net/example/Example2.java");
            Files.writeString(IOUtils.makeParents(example2), EXAMPLE2_PUBLIC);
            srcDirs.add(example2);
        }

        var at = Files.writeString(tempDir.resolve("at.cfg"), """
                public com.example.Example myField
                public com.example.Example myMethod()V
                """);

        jst.applyJST(
                Set.of(),
                srcDirs,
                List.of(),
                List.of(at),
                null,
                null
        );

        Assertions.assertEquals(EXAMPLE_PUBLIC, Files.readString(exampleJava));
    }

    @ValueSource (booleans = { false, true })
    @ParameterizedTest
    public void testRemappedAccessTransformer(boolean multipleSrcDirs, @TempDir Path tempDir) throws IOException {
        var jst = new JSTExecutor(ENV);

        List<Path> srcDirs = new ArrayList<>();

        var srcDir = tempDir.resolve("src");
        var exampleJava = srcDir.resolve("com/example/Example.java");
        Files.writeString(IOUtils.makeParents(exampleJava), EXAMPLE_PRIVATE);

        srcDirs.add(srcDir);

        if (multipleSrcDirs) {
            var src2Dir = tempDir.resolve("src2");
            var example2 = src2Dir.resolve("net/example/Example2.java");
            Files.writeString(IOUtils.makeParents(example2), EXAMPLE2_PUBLIC);
            srcDirs.add(example2);
        }

        var remapper = new SRGRemapper(
                Map.of("m_12345_", "myMethod"),
                Map.of("f_12345_", "myField")
        );
        var at = Files.writeString(tempDir.resolve("at.cfg"), """
                public com.example.Example f_12345_
                public com.example.Example m_12345_()V
                """);

        jst.applyJST(
                Set.of(),
                srcDirs,
                List.of(),
                List.of(at),
                null,
                remapper
        );

        Assertions.assertEquals(EXAMPLE_PUBLIC, Files.readString(exampleJava));
    }

}
