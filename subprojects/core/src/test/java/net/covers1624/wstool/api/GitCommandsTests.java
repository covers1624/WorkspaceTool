package net.covers1624.wstool.api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Created by covers1624 on 1/14/25.
 */
public class GitCommandsTests {

    private static final GitCommands GIT = new GitCommands();

    @Test
    public void testCheckout(@TempDir Path tempDir) throws IOException {
        var repo = tempDir.resolve("repo");

        assertTrue(GIT.checkout(
                repo,
                "https://github.com/TheCBProject/CodeChickenLib.git",
                "1.20.1",
                "10905a968d82598ce4ac5abead1a91c238b4e112"
        ));
        assertTrue(Files.exists(repo.resolve("build.gradle")));
        assertFalse(GIT.checkout(
                repo,
                "https://github.com/TheCBProject/CodeChickenLib.git",
                "1.20.1",
                "10905a968d82598ce4ac5abead1a91c238b4e112"
        ));
    }

    @Test
    public void testCheckoutSwitchCommit(@TempDir Path tempDir) throws IOException {
        var repo = tempDir.resolve("repo");

        assertTrue(GIT.checkout(
                repo,
                "https://github.com/TheCBProject/CodeChickenLib.git",
                "1.20.1",
                "10905a968d82598ce4ac5abead1a91c238b4e112"
        ));
        assertTrue(Files.exists(repo.resolve("build.gradle")));
        assertTrue(GIT.checkout(
                repo,
                "https://github.com/TheCBProject/CodeChickenLib.git",
                "1.20.1",
                "83b1a01c96f781eca59ca900caf660e1b83ba29e"
        ));
        assertTrue(Files.exists(repo.resolve("build.gradle")));
        assertFalse(GIT.checkout(
                repo,
                "https://github.com/TheCBProject/CodeChickenLib.git",
                "1.20.1",
                "83b1a01c96f781eca59ca900caf660e1b83ba29e"
        ));
    }

    @Test
    public void testCheckoutSwitchCommitWithChanges(@TempDir Path tempDir) throws IOException {
        var repo = tempDir.resolve("repo");

        assertTrue(GIT.checkout(
                repo,
                "https://github.com/TheCBProject/CodeChickenLib.git",
                "1.20.1",
                "10905a968d82598ce4ac5abead1a91c238b4e112"
        ));
        assertTrue(Files.exists(repo.resolve("build.gradle")));
        // Delete, change and add some files.
        Files.delete(repo.resolve("build.gradle"));
        Files.writeString(repo.resolve("settings.gradle"), "ASDF");
        Files.writeString(repo.resolve("asdf.txt"), "ASDFASDFASDFASDF");
        Files.writeString(repo.resolve("src/asdf.txt"), "ASDFASDFASDFASDF");
        // Changes should be ignored, no branch/commit change was done.
        assertFalse(GIT.checkout(
                repo,
                "https://github.com/TheCBProject/CodeChickenLib.git",
                "1.20.1",
                "10905a968d82598ce4ac5abead1a91c238b4e112"
        ));
        // Checkout a different commit.
        assertTrue(GIT.checkout(
                repo,
                "https://github.com/TheCBProject/CodeChickenLib.git",
                "1.20.1",
                "83b1a01c96f781eca59ca900caf660e1b83ba29e"
        ));
        // Everything should be reset, except the untracked asdf.txt file.
        assertTrue(Files.exists(repo.resolve("build.gradle")));
        assertNotEquals("ASDF", Files.readString(repo.resolve("settings.gradle")));
        assertTrue(Files.exists(repo.resolve("asdf.txt"))); // File is untracked, should remain.
        assertFalse(Files.exists(repo.resolve("src/asdf.txt")));
        assertFalse(GIT.checkout(
                repo,
                "https://github.com/TheCBProject/CodeChickenLib.git",
                "1.20.1",
                "83b1a01c96f781eca59ca900caf660e1b83ba29e"
        ));
    }
}
