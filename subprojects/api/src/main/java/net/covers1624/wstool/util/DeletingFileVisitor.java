package net.covers1624.wstool.util;

import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.DosFileAttributeView;

/**
 * A {@link FileVisitor} implementation that deletes all files inside a directory tree.
 * <p>
 * Created by covers1624 on 5/21/25.
 */
// TODO move to Quack.
public class DeletingFileVisitor extends SimpleFileVisitor<Path> {

    private final @Nullable Path startingDir;

    /**
     * Whn constructed via this constructor, deletes all folders, including
     * the starting folder.
     */
    public DeletingFileVisitor() {
        this(null);
    }

    /**
     * When constructed via this constructor, does not delete the folder specified,
     * usually your starting folder.
     */
    public DeletingFileVisitor(@Nullable Path startingDir) {
        this.startingDir = startingDir;
    }

    @Override
    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
        try {
            Files.deleteIfExists(file);
        } catch (AccessDeniedException ex) {
            // Attempt to clear read-only status
            // Git repositories on Windows have files marked as read-only, which, Windows disallows deletion of.
            var view = Files.getFileAttributeView(file, DosFileAttributeView.class, LinkOption.NOFOLLOW_LINKS);
            if (view == null) throw ex;

            try {
                view.setReadOnly(false);
                Files.deleteIfExists(file);
            } catch (IOException ex2) {
                ex.addSuppressed(ex2);
                throw ex;
            }
        }
        return FileVisitResult.CONTINUE;
    }

    @Override
    public FileVisitResult postVisitDirectory(Path dir, @Nullable IOException exc) throws IOException {
        if (startingDir == null || !startingDir.equals(dir)) {
            Files.deleteIfExists(dir);
        }
        return FileVisitResult.CONTINUE;
    }
}
