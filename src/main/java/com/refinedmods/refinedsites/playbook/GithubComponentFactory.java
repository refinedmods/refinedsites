package com.refinedmods.refinedsites.playbook;

import com.refinedmods.refinedsites.model.Component;
import com.refinedmods.refinedsites.model.Version;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import com.vdurmont.semver4j.Semver;
import lombok.extern.slf4j.Slf4j;
import org.kohsuke.github.GHRepository;
import org.kohsuke.github.GitHub;

@Slf4j
class GithubComponentFactory implements ComponentFactory {
    private final Path rootPath;
    private final String name;
    private final List<Tag> validTags = new ArrayList<>();
    private final GHRepository repo;
    private final boolean snapshotIsLatest;
    private final ExecutorService executor;

    GithubComponentFactory(final Path rootPath,
                           final GitHubConfig config,
                           final String name,
                           final GitHub github,
                           final ExecutorService executor) {
        try {
            this.rootPath = rootPath;
            this.name = name;
            this.snapshotIsLatest = config.isSnapshotIsLatest();
            this.executor = executor;
            this.repo = github.getRepository(config.getFullRepository());
            final Semver minVersion = new Semver(config.getMinimumVersion());
            log.info("Retrieving tags from GitHub repository");
            for (final var tag : repo.listTags().withPageSize(100).toList()) {
                final String tagName = tag.getName();
                if (!tagName.startsWith("v")) {
                    log.warn("Ignoring tag {}", tagName);
                    continue;
                }
                final Semver version = new Semver(tagName.substring(1));
                if (version.isGreaterThanOrEqualTo(minVersion)) {
                    log.info("Found valid version {}", version);
                    validTags.add(new Tag(
                        tagName,
                        version.getValue(),
                        "v" + version.getValue(),
                        false
                    ));
                } else {
                    log.info("Ignoring version {}", version);
                }
            }
            if (config.getSnapshotBranch() != null) {
                validTags.add(new Tag(
                    config.getSnapshotBranch(),
                    "snapshot",
                    "snapshot",
                    true
                ));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Stream<Component> getComponents() {
        final List<Future<List<Component>>> futures = validTags.stream()
            .map(tag -> executor.submit(() -> getComponents(tag)))
            .toList();
        return futures.stream().flatMap(future -> Concurrency.join(future).stream());
    }

    private List<Component> getComponents(final Tag tag) throws IOException {
        final Path path = rootPath.resolve("gh-" + UUID.randomUUID());
        log.info("Downloading version {} into {}", tag, path);
        repo.readZip(in -> {
            extractDocs(in, path);
            return null;
        }, tag.tagName());
        log.info("Downloaded version {}", tag);
        final LocalComponentFactory factory = new LocalComponentFactory(
            path,
            name,
            false,
            new Version(
                tag.version,
                tag.friendlyVersion,
                tag.snapshot
            ),
            snapshotIsLatest
        );
        return factory.getComponents().toList();
    }

    private static void extractDocs(final InputStream in, final Path destination) throws IOException {
        final Path normalizedDestination = destination.toAbsolutePath().normalize();
        try (ZipInputStream zip = new ZipInputStream(in)) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                final String entryName = entry.getName();
                final int slash = entryName.indexOf('/');
                if (entry.isDirectory() || slash == -1) {
                    continue;
                }
                final String relativeName = entryName.substring(slash + 1);
                if (!relativeName.startsWith("docs/") && !"CHANGELOG.md".equals(relativeName)) {
                    continue;
                }
                final Path target = normalizedDestination.resolve(relativeName).normalize();
                if (!target.startsWith(normalizedDestination)) {
                    throw new IOException("Zip entry " + entryName + " is outside of the destination");
                }
                Files.createDirectories(target.getParent());
                Files.copy(zip, target);
            }
        }
    }

    private record Tag(String tagName, String version, String friendlyVersion, boolean snapshot) {
    }
}
