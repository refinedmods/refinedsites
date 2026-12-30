package com.refinedmods.refinedsites.playbook;

import com.refinedmods.refinedsites.model.Component;
import com.refinedmods.refinedsites.model.Site;
import com.refinedmods.refinedsites.model.Version;
import com.refinedmods.refinedsites.model.release.AbstractSourceData;
import com.refinedmods.refinedsites.model.release.Release;
import com.refinedmods.refinedsites.model.release.Releases;
import com.refinedmods.refinedsites.model.release.SourceDataProvider;
import com.refinedmods.refinedsites.model.release.Stats;
import com.refinedmods.refinedsites.model.release.curseforge.CurseForgeSourceDataProvider;
import com.refinedmods.refinedsites.model.release.github.GitHubSourceDataProvider;
import com.refinedmods.refinedsites.model.release.modrinth.ModrinthSourceDataProvider;

import java.io.IOException;
import java.net.http.HttpClient;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.vdurmont.semver4j.Semver;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.kohsuke.github.GitHub;

@Slf4j
public class SiteFactory {
    private static final Gson GSON = new GsonBuilder().create();

    private final Path rootPath;
    private final HttpClient httpClient = HttpClient.newHttpClient();
    @Nullable
    private GitHub github;
    @Nullable
    private ExecutorService executor;

    public SiteFactory(final Path rootPath) {
        this.rootPath = rootPath;
    }

    public Site getSite(final String playbookJsonFilename) {
        // everything that is loaded here is network bound (GitHub, CurseForge, Modrinth), so do it concurrently
        try (ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor()) {
            this.executor = executorService;
            return doGetSite(playbookJsonFilename);
        } finally {
            this.executor = null;
        }
    }

    private ExecutorService getExecutor() {
        if (executor == null) {
            throw new IllegalStateException("Executor is only available while building a site");
        }
        return executor;
    }

    private Site doGetSite(final String playbookJsonFilename) {
        try {
            log.info("Loading playbook");
            final Path playbookPath = rootPath.resolve(playbookJsonFilename);
            final PlaybookConfig json = GSON.fromJson(Files.readString(playbookPath), PlaybookConfig.class);
            log.info("Loaded playbook");
            log.info("Retrieving releases");
            final Map<String, Future<Releases>> releasesFutures = getReleases(json);
            final List<Future<List<Component>>> componentFutures = json.getComponents().stream()
                .map(component -> getExecutor().submit(() -> {
                    log.info("Loading component {}", component.getName());
                    final ComponentFactory factory = getComponentFactory(component);
                    final List<Component> result = factory.getComponents().toList();
                    log.info("Component config yielded {} components", result.size());
                    return result;
                }))
                .toList();
            final List<Component> components = componentFutures.stream()
                .flatMap(future -> Concurrency.join(future).stream())
                .collect(Collectors.toList());
            log.info("Adding root component");
            addRootComponent(components, json);
            final Map<String, List<Component>> componentsByName = components.stream().collect(Collectors.groupingBy(
                Component::getName
            ));
            final Map<String, Releases> releasesByComponentName = new HashMap<>();
            releasesFutures.forEach((componentName, future) ->
                releasesByComponentName.put(componentName, Concurrency.join(future)));
            log.info("Site building complete");
            return new Site(
                json.getName(),
                json.getUrl(),
                components,
                componentsByName,
                releasesByComponentName
            );
        } catch (final IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Map<String, Future<Releases>> getReleases(final PlaybookConfig json) {
        final Map<String, Future<Releases>> releasesByComponentName = new HashMap<>();
        if (json.getReleases() != null) {
            for (final var releaseEntry : json.getReleases().entrySet()) {
                final ReleaseConfig releaseConfig = releaseEntry.getValue();
                final String componentName = releaseEntry.getKey();
                final List<SourceDataProvider<?>> sourceDataProviders = getSourceDataProviders(releaseConfig);
                final List<Future<? extends List<? extends AbstractSourceData>>> sourceDataFutures =
                    sourceDataProviders.stream()
                        .<Future<? extends List<? extends AbstractSourceData>>>map(
                            provider -> getExecutor().submit(provider::getSourceData)
                        )
                        .toList();
                final Date indexedAt = new Date();
                releasesByComponentName.put(componentName, getExecutor().submit(() -> getReleases(
                    componentName,
                    indexedAt,
                    sourceDataFutures.stream().<AbstractSourceData>flatMap(f -> Concurrency.join(f).stream()).toList()
                )));
            }
        }
        return releasesByComponentName;
    }

    private Releases getReleases(final String componentName,
                                 final Date indexedAt,
                                 final List<AbstractSourceData> sourceData) {
        final Map<String, List<AbstractSourceData>> sourceDataByName = sourceData.stream().collect(
            Collectors.groupingBy(AbstractSourceData::getName)
        );
        final List<Release> releases = sourceDataByName.entrySet()
            .stream()
            .map(entry -> new Release(entry.getKey(), entry.getValue()))
            .sorted((a, b) -> {
                // -milestone.x is a special case. -milestone.x should always come AFTER -beta.x. -beta.x is NEWER.
                if (a.getName().contains("2.0.0-milestone.") && b.getName().contains("2.0.0-beta.")) {
                    return -1;
                }
                if (a.getName().contains("2.0.0-beta.") && b.getName().contains("2.0.0-milestone.")) {
                    return 1;
                }
                final Semver sa = new Semver(a.getName().substring(1));
                final Semver sb = new Semver(b.getName().substring(1));
                return sa.compareTo(sb);
            })
            .toList();
        return new Releases(indexedAt, releases, componentName, Stats.of(sourceData));
    }

    private List<SourceDataProvider<?>> getSourceDataProviders(final ReleaseConfig releaseConfig) {
        final List<SourceDataProvider<?>> sourceDataProviders = new ArrayList<>();
        if (releaseConfig.getGithub() != null) {
            releaseConfig.getGithub()
                .forEach(repo -> sourceDataProviders.add(new GitHubSourceDataProvider(repo, getGitHub())));
        }
        if (releaseConfig.getCurseforge() != null) {
            sourceDataProviders.add(new CurseForgeSourceDataProvider(
                releaseConfig.getCurseforge().getId(),
                releaseConfig.getCurseforge().getSlug(),
                httpClient
            ));
        }
        if (releaseConfig.getModrinth() != null) {
            sourceDataProviders.add(new ModrinthSourceDataProvider(releaseConfig.getModrinth(), httpClient));
        }
        return sourceDataProviders;
    }

    private synchronized GitHub getGitHub() {
        if (github == null) {
            try {
                github = GitHub.connectUsingOAuth(getGhToken());
            } catch (final IOException e) {
                throw new RuntimeException(e);
            }
        }
        return github;
    }

    private static String getGhToken() {
        final String token = System.getenv("GITHUB_TOKEN");
        if (token == null) {
            throw new RuntimeException("GITHUB_TOKEN environment variable is not set");
        }
        return token;
    }

    private ComponentFactory getComponentFactory(final ComponentConfig component) {
        if (component.getGithub() != null) {
            log.info("Loading components from GitHub for {}", component.getName());
            return new GithubComponentFactory(
                rootPath,
                component.getGithub(),
                component.getName(),
                getGitHub(),
                getExecutor()
            );
        }
        if (component.getPath() != null) {
            log.info("Loading local component {}", component.getName());
            return new LocalComponentFactory(
                rootPath.resolve(component.getPath()),
                component.getName(),
                false,
                new Version(
                    component.getVersion(),
                    "v" + component.getVersion(),
                    false
                ),
                false
            );
        }
        log.info("Loading empty component {}", component.getName());
        return () -> Stream.of(Component.builder()
            .name(component.getName())
            .rootPath(null)
            .pagesPath(null)
            .changelogPath(null)
            .assetsPath(null)
            .root(false)
            .version(new Version("0.0.0", "v0.0.0", false))
            .navigationItems(Collections.emptyList())
            .pages(Collections.emptyList())
            .snapshotIsLatest(false)
            .build());
    }

    private void addRootComponent(final List<Component> components, final PlaybookConfig json) {
        components.addAll(new LocalComponentFactory(rootPath, json.getName(), true, new Version(
            "0.0.0",
            "v0.0.0",
            false
        ), false).getComponents().toList());
    }
}
