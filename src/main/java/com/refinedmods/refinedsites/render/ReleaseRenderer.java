package com.refinedmods.refinedsites.render;

import com.refinedmods.refinedsites.model.Site;
import com.refinedmods.refinedsites.model.release.Release;
import com.refinedmods.refinedsites.model.release.Releases;
import com.refinedmods.refinedsites.render.release.ParsedRelease;
import com.refinedmods.refinedsites.render.release.ProjectRelease;
import com.refinedmods.refinedsites.render.release.ProjectReleasesIndex;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import com.github.slugify.Slugify;
import com.google.gson.Gson;
import com.redfin.sitemapgenerator.ChangeFreq;
import com.redfin.sitemapgenerator.WebSitemapUrl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@RequiredArgsConstructor
@Slf4j
class ReleaseRenderer {
    private static final String RELEASE_TEMPLATE = "release.html";
    private static final String RELEASES_TEMPLATE = "releases.html";

    private final TemplateEngine templateEngine;
    private final Path sourcePath;
    private final Gson gson;
    private final Slugify slugify;

    void renderJson(final Releases releases, final Site site, final Path componentOutputPath) {
        try {
            final Path releasesIndexPath = componentOutputPath.resolve("releases.json");
            Files.writeString(releasesIndexPath, gson.toJson(new ProjectReleasesIndex(
                site.getUrl(),
                releases.getIndexedAt(),
                slugify,
                releases
            )));
            final Path releasesPath = componentOutputPath.resolve("releases/");
            Files.createDirectories(releasesPath);
            for (final Release release : releases.getReleases()) {
                final Path releasePath = releasesPath.resolve(release.getName() + ".json");
                Files.writeString(releasePath, gson.toJson(new ProjectRelease(
                    site.getUrl() + "/" + slugify.slugify(releases.getComponentName())
                        + "/releases/" + release.getName() + ".json",
                    release.getName(),
                    releases.getIndexedAt(),
                    release.getType(),
                    release.getSourceData(),
                    release.getStats()
                )));
            }
        } catch (final IOException e) {
            throw new RuntimeException(e);
        }
    }

    void renderPages(final ReleasePagesContext pagesContext,
                     final List<ParsedRelease> parsedReleases) throws IOException {
        final List<ParsedRelease> newestFirst = new ArrayList<>(parsedReleases);
        Collections.reverse(newestFirst);
        final Path releasesOutputPath = pagesContext.componentOutputPath().resolve("releases/");
        Files.createDirectories(releasesOutputPath);
        final String componentName = pagesContext.component().getName();
        if (templateExists(RELEASES_TEMPLATE) && !newestFirst.isEmpty()) {
            final Context context = createContext(pagesContext, newestFirst);
            context.setVariable("title", componentName + " releases");
            context.setVariable("description", "All releases of " + componentName + ".");
            context.setVariable("date", asLocalDate(newestFirst.getFirst().getRelease().getCreatedAt()));
            context.setVariable("breadcrumbs", List.of(createReleasesBreadcrumb(true)));
            renderPage(pagesContext, RELEASES_TEMPLATE, context, releasesOutputPath.resolve("index.html"),
                newestFirst.getFirst().getRelease().getCreatedAt());
        }
        if (templateExists(RELEASE_TEMPLATE)) {
            for (final ParsedRelease release : newestFirst) {
                final String releaseName = release.getRelease().getName();
                final Context context = createContext(pagesContext, newestFirst);
                context.setVariable("title", componentName + " " + releaseName);
                context.setVariable("description", "The changes and downloads of " + componentName + " "
                    + releaseName + ".");
                context.setVariable("date", asLocalDate(release.getRelease().getCreatedAt()));
                context.setVariable("release", release);
                final Breadcrumb releaseBreadcrumb = new Breadcrumb(releaseName, null, null);
                releaseBreadcrumb.setActive(true);
                context.setVariable("breadcrumbs", List.of(createReleasesBreadcrumb(false), releaseBreadcrumb));
                renderPage(pagesContext, RELEASE_TEMPLATE, context,
                    releasesOutputPath.resolve(releaseName + ".html"), release.getRelease().getCreatedAt());
            }
        }
    }

    private boolean templateExists(final String template) {
        return Files.exists(sourcePath.resolve(template));
    }

    private static Breadcrumb createReleasesBreadcrumb(final boolean active) {
        final Breadcrumb breadcrumb = new Breadcrumb("Releases", "releases/index.html", "bi-tag");
        breadcrumb.setActive(active);
        return breadcrumb;
    }

    private static Context createContext(final ReleasePagesContext pagesContext,
                                         final List<ParsedRelease> newestFirst) {
        final Context context = new Context();
        context.setVariable("icon", null);
        context.setVariable("toc", Collections.emptyList());
        context.setVariable("content", "");
        context.setVariable("currentComponent", pagesContext.component());
        context.setVariable("otherComponents", pagesContext.otherComponents());
        context.setVariable("navigationItems", pagesContext.navigationItems());
        context.setVariable("releases", newestFirst);
        context.setVariable("latestRelease", newestFirst.isEmpty() ? null : newestFirst.getFirst());
        context.setVariable("articles", pagesContext.articles());
        return context;
    }

    private void renderPage(final ReleasePagesContext pagesContext,
                            final String template,
                            final Context context,
                            final Path pageOutputPath,
                            final Date lastModified) throws IOException {
        log.info("Rendering release page {}", pageOutputPath);
        context.setVariable(LinkBuilderImpl.PAGE_OUTPUT_PATH_VARIABLE, pageOutputPath);
        try (FileWriter fileWriter = new FileWriter(pageOutputPath.toFile())) {
            templateEngine.process(template, context, fileWriter);
        }
        if (pagesContext.sitemapGenerator() != null) {
            pagesContext.sitemapGenerator().addUrl(new WebSitemapUrl.Options(
                pagesContext.sitemapBaseUrl() + "/" + pagesContext.componentOutputPath().relativize(pageOutputPath)
            ).lastMod(lastModified).changeFreq(ChangeFreq.DAILY).build());
        }
    }

    private static LocalDate asLocalDate(final Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
