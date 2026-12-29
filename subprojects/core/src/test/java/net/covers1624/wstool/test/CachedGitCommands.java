package net.covers1624.wstool.test;

import net.covers1624.wstool.api.GitCommands;
import net.covers1624.wstool.util.DeletingFileVisitor;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.ProgressMonitor;
import org.eclipse.jgit.lib.TextProgressMonitor;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.Extension;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Closeable;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.UUID;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.WRITE;

/**
 * Created by covers1624 on 12/29/26.
 */
public class CachedGitCommands extends GitCommands implements Extension, BeforeAllCallback, Closeable {

    private static final Logger LOGGER = LoggerFactory.getLogger(CachedGitCommands.class);

    private @Nullable Path tempDir;

    @Override
    public void beforeAll(ExtensionContext context) throws Exception {
        if (tempDir != null) return;

        tempDir = Files.createTempDirectory("junit-wstool-git-");

        context.getRoot()
                .getStore(ExtensionContext.Namespace.GLOBAL)
                .put(this, this);
    }

    private Path tempDir() {
        if (tempDir == null) throw new RuntimeException("BeforeAll not executed??");
        return tempDir;
    }

    private Path cloneOrUpdateCache(String url) throws IOException {

        var id = UUID.nameUUIDFromBytes(url.getBytes(StandardCharsets.UTF_8)).toString();
        var cacheDir = tempDir().resolve(id);

        try (var ch = FileChannel.open(tempDir().resolve(id + ".lock"), CREATE, WRITE);
             var lock = ch.lock()) {
            LOGGER.info("Cloning {} into junit cache.", url);
            ProgressMonitor pm = new TextProgressMonitor(new OutputStreamWriter(System.out, UTF_8));
            if (Files.exists(cacheDir.resolve(".git/objects"))) {
                try (Git git = Git.open(cacheDir.toFile())) {
                    git.fetch()
                            .setProgressMonitor(pm)
                            .setRemoveDeletedRefs(true)
                            .call();
                }
            } else {
                Git.cloneRepository()
                        .setProgressMonitor(pm)
                        .setURI(url)
                        .setDirectory(cacheDir.toFile())
                        .call()
                        .close();
            }
            return cacheDir;
        } catch (GitAPIException ex) {
            throw new IOException("Failed to cache repo.", ex);
        }
    }

    @Override
    public boolean checkout(Path repoDir, String url, String branch, String commit) throws IOException {
        if (Files.notExists(repoDir.resolve(".git/objects"))) {
            var cacheDir = cloneOrUpdateCache(url);
            LOGGER.info("Restoring {} from junit cache into {}", url, repoDir);
            Files.walkFileTree(cacheDir, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                    Files.createDirectories(repoDir.resolve(cacheDir.relativize(dir)));
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    Files.copy(file, repoDir.resolve(cacheDir.relativize(file)), StandardCopyOption.COPY_ATTRIBUTES, LinkOption.NOFOLLOW_LINKS);
                    return FileVisitResult.CONTINUE;
                }
            });
        }

        return super.checkout(repoDir, url, branch, commit);
    }

    @Override
    public void close() throws IOException {
        if (tempDir == null) return;

        Files.walkFileTree(tempDir, new DeletingFileVisitor());
    }
}
