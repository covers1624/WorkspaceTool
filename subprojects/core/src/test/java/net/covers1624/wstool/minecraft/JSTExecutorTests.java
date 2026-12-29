package net.covers1624.wstool.minecraft;

import net.covers1624.quack.io.IOUtils;
import net.covers1624.quack.net.httpapi.HttpEngine;
import net.covers1624.quack.net.httpapi.okhttp.OkHttpEngine;
import net.covers1624.wstool.api.Environment;
import net.covers1624.wstool.api.JdkProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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

    @Test
    public void testAccessTransform(@TempDir Path tempDir) throws IOException {
        var jst = new JSTExecutor(ENV);
        var srcDir = tempDir.resolve("src");

        var exampleJava = srcDir.resolve("com/example/Example.java");
        Files.writeString(IOUtils.makeParents(exampleJava), EXAMPLE_PRIVATE);
        var at = Files.writeString(tempDir.resolve("at.cfg"), """
                public com.example.Example myField
                public com.example.Example myMethod()V
                """);

        jst.applyJST(
                Set.of(),
                List.of(srcDir),
                List.of(),
                List.of(at),
                null,
                null
        );

        Assertions.assertEquals(EXAMPLE_PUBLIC, Files.readString(exampleJava));
    }

    @Test
    public void testRemappedAccessTransformer(@TempDir Path tempDir) throws IOException {
        var jst = new JSTExecutor(ENV);
        var srcDir = tempDir.resolve("src");

        var exampleJava = srcDir.resolve("com/example/Example.java");
        Files.writeString(IOUtils.makeParents(exampleJava), EXAMPLE_PRIVATE);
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
                List.of(srcDir),
                List.of(),
                List.of(at),
                null,
                remapper
        );

        Assertions.assertEquals(EXAMPLE_PUBLIC, Files.readString(exampleJava));
    }

}
