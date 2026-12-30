package net.covers1624.wstool.api;

import net.covers1624.quack.collection.FastStream;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.ResetCommand;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.*;
import org.eclipse.jgit.revwalk.RevWalk;
import org.eclipse.jgit.transport.RemoteConfig;
import org.eclipse.jgit.transport.URIish;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * Created by covers1624 on 1/13/25.
 */
public class GitCommands {

    private static final Logger LOGGER = LoggerFactory.getLogger(GitCommands.class);

    /**
     * Checkout the given repo's commit on the specified branch.
     * <p>
     * Any changes in the working directory will be voided.
     *
     * @return If any actions were performed.
     */
    public boolean checkout(Path repoDir, String url, String branch, String commit) throws IOException {
        LOGGER.info("Validating clone of {} in {}", url, repoDir);
        ProgressMonitor pm = new TextProgressMonitor(new OutputStreamWriter(System.out, UTF_8));

        Git git;
        if (Files.notExists(repoDir.resolve(".git/objects"))) {
            try {
                git = Git.init()
                        .setDirectory(repoDir.toFile())
                        .call();
            } catch (GitAPIException ex) {
                throw new RuntimeException("Failed to initialize git repo.", ex);
            }
        } else {
            git = Git.open(repoDir.toFile());
        }
        Repository repo = git.getRepository();
        RevWalk revWalk = new RevWalk(repo);

        try (git; revWalk) {
            RemoteConfig remote = FastStream.of(git.remoteList().call())
                    .filter(e -> e.getName().equals("origin"))
                    .firstOrDefault();
            URIish remoteUri = remote != null && !remote.getURIs().isEmpty() ? remote.getURIs().get(0) : null;
            if (remoteUri == null || !url.equals(remoteUri.toString())) {
                LOGGER.info("Setting 'origin' to '{}'", url);
                git.remoteRemove()
                        .setRemoteName("origin")
                        .call();
                git.remoteAdd()
                        .setName("origin")
                        .setUri(new URIish(url))
                        .call();
            }

            String currentBranch = repo.getBranch();
            ObjectId currentCommitObject = repo.resolve("HEAD");
            String currentCommit = currentCommitObject != null ? currentCommitObject.name() : null;

            boolean correctBranch = branch.equals(currentBranch);
            boolean correctCommit = commit.equals(currentCommit);
            if (correctBranch && correctCommit) {
                LOGGER.info("Validated. No changes.");
                return false;
            }

            LOGGER.info("Commit or branch changed.");
            LOGGER.info("Fetching remote changes..");
            git.fetch()
                    .setProgressMonitor(pm)
                    .call();

            ObjectId commitObject = repo.resolve(commit);
            if (commitObject == null) {
                throw new RuntimeException("Commit " + commit + " does not exist.");
            }

            boolean branchExists = repo.findRef(Constants.R_HEADS + branch) != null;

            if (!branchExists) {
                LOGGER.info("Checking out new branch {} at {}.", branch, commit);
                git.checkout()
                        .setCreateBranch(true)
                        .setName(branch)
                        .setStartPoint(revWalk.parseCommit(commitObject))
                        .call();
            } else {
                LOGGER.info("Resetting current branch to HEAD..");
                git.reset()
                        .setMode(ResetCommand.ResetType.HARD)
                        .call();
                git.clean()
                        .setForce(true)
                        .setCleanDirectories(true)
                        .call();

                if (!correctBranch) {
                    LOGGER.info("Switching to existing branch {}.", branch);
                    git.checkout()
                            .setName(branch)
                            .call();
                }

                LOGGER.info("Resetting branch to commit {}.", commit);
                git.reset()
                        .setMode(ResetCommand.ResetType.HARD)
                        .setRef(commit)
                        .call();
            }
            LOGGER.info("Validated. Commit/branch changed.");
            return true;
        } catch (GitAPIException | URISyntaxException ex) {
            throw new IOException(ex);
        }
    }
}
