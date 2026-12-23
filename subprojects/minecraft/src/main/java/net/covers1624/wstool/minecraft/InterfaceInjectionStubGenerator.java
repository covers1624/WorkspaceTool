package net.covers1624.wstool.minecraft;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import net.covers1624.quack.collection.FastStream;
import net.covers1624.quack.gson.JsonUtils;
import net.covers1624.quack.io.IOUtils;
import org.objectweb.asm.ClassWriter;

import java.io.Closeable;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.objectweb.asm.Opcodes.*;

/**
 * Created by covers1624 on 10/25/26.
 */
public class InterfaceInjectionStubGenerator implements Closeable {

    private static final Type MAP_LIST_TYPE = new TypeToken<Map<String, List<String>>>() { }.getType();
    private static final Gson GSON = new Gson();

    private final ZipOutputStream jarOut;
    private final ZipOutputStream srcJarOut;

    public InterfaceInjectionStubGenerator(Path jar, Path srcJar) throws IOException {
        jarOut = new ZipOutputStream(Files.newOutputStream(IOUtils.makeParents(jar)));
        srcJarOut = new ZipOutputStream(Files.newOutputStream(IOUtils.makeParents(srcJar)));
    }

    public void generate(List<Path> injectionDefs) throws IOException {
        for (var injectionDef : injectionDefs) {
            generate(injectionDef);
        }
    }

    public void generate(Path injectionDef) throws IOException {
        Map<String, List<String>> def = JsonUtils.parse(GSON, injectionDef, MAP_LIST_TYPE, StandardCharsets.UTF_8);
        var classes = FastStream.of(def.values())
                .flatMap(e -> e)
                .toList();
        for (var name : classes) {
            generate(name);
        }
    }

    public void generate(String iFaceName) throws IOException {
        iFaceName = iFaceName.replace('.', '/');
        jarOut.putNextEntry(new ZipEntry(iFaceName + ".class"));
        jarOut.write(genInterfaceClass(iFaceName));
        jarOut.closeEntry();

        srcJarOut.putNextEntry(new ZipEntry(iFaceName + ".java"));
        srcJarOut.write(genInterfaceSource(iFaceName).getBytes(StandardCharsets.UTF_8));
        srcJarOut.closeEntry();
    }

    private static byte[] genInterfaceClass(String name) {
        var cw = new ClassWriter(0);
        // TODO we don't currently declare any generic signature. We would likely need to extend
        //      the json format, or do some annoying regex to grab them from sources. We could probably
        //      count the commas in the generic declaration and just emit `<A, B, C>`, however, Intellij
        //      may complain at that..
        cw.visit(V1_8, ACC_PUBLIC | ACC_INTERFACE | ACC_ABSTRACT, name, null, "java/lang/Object", null);
        cw.visitSource(name.substring(name.lastIndexOf('/') + 1) + ".java", null);
        cw.visitEnd();
        return cw.toByteArray();
    }

    private static String genInterfaceSource(String name) {
        name = name.replace('/', '.');
        int lastSlash = name.lastIndexOf('.');
        var pkg = lastSlash != -1 ? name.substring(0, lastSlash) : "";
        var simpleName = name.substring(lastSlash + 1);

        var sb = new StringBuilder();
        if (!pkg.isEmpty()) {
            sb.append("package ").append(pkg).append(";").append("\n");
        }
        sb.append("public interface ").append(simpleName).append(" {").append("\n");
        sb.append("}").append("\n");
        return sb.toString();
    }

    @Override
    public void close() throws IOException {
        try {
            jarOut.close();
        } finally {
            srcJarOut.close();
        }
    }
}
