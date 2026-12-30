package com.refinedmods.refinedsites.render;

import com.refinedmods.refinedsites.model.NavigationItem;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.github.slugify.Slugify;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
class NavigationItemMapper {
    private static final String DEFAULT_RELEASES_NAME = "Releases";

    private final Map<Path, PageInfo> pageInfo;
    @Nullable
    private final String releasesUrl;
    private final Slugify slugify;

    List<NavigationItemRender> mapForPage(final List<NavigationItem> navigationItems, final PageInfo currentPage) {
        return map(navigationItems, currentPage, false);
    }

    List<NavigationItemRender> mapForReleasePage(final List<NavigationItem> navigationItems) {
        return map(navigationItems, null, true);
    }

    private List<NavigationItemRender> map(final List<NavigationItem> navigationItems,
                                           @Nullable final PageInfo currentPage,
                                           final boolean releasePage) {
        return navigationItems.stream()
            .filter(item -> !item.isReleases() || releasesUrl != null)
            .map(item -> item.isReleases()
                ? mapReleasesItem(item, releasePage)
                : mapPageItem(item, currentPage, releasePage))
            .toList();
    }

    private NavigationItemRender mapReleasesItem(final NavigationItem navigationItem, final boolean releasePage) {
        final String name = navigationItem.getName() != null ? navigationItem.getName() : DEFAULT_RELEASES_NAME;
        return new NavigationItemRender(
            name,
            slugify.slugify(name),
            releasesUrl,
            null,
            UUID.randomUUID().toString(),
            navigationItem.getIcon(),
            releasePage
        );
    }

    private NavigationItemRender mapPageItem(final NavigationItem navigationItem,
                                             @Nullable final PageInfo currentPage,
                                             final boolean releasePage) {
        final String name = Objects.requireNonNull(navigationItem.getName(),
            "Navigation item must have a title or a ref");
        final PageInfo navigationItemPageInfo = pageInfo.get(navigationItem.getPath());
        final List<NavigationItemRender> children = navigationItem.getChildren() == null
            ? null
            : map(navigationItem.getChildren(), currentPage, releasePage);
        final boolean active = (currentPage != null && currentPage == navigationItemPageInfo)
            || (children != null && children.stream().anyMatch(NavigationItemRender::isActive));
        return new NavigationItemRender(
            name,
            slugify.slugify(name),
            navigationItemPageInfo == null ? null : navigationItemPageInfo.relativePath(),
            children,
            UUID.randomUUID().toString(),
            navigationItem.getIcon() != null
                ? navigationItem.getIcon()
                : (navigationItemPageInfo == null ? null : navigationItemPageInfo.icon()),
            active
        );
    }
}
