package com.refinedmods.refinedsites.render;

import com.refinedmods.refinedsites.model.Component;

import java.nio.file.Path;
import java.util.List;

import com.redfin.sitemapgenerator.WebSitemapGenerator;
import org.jspecify.annotations.Nullable;

record ReleasePagesContext(Component component,
                           List<Component> otherComponents,
                           List<NavigationItemRender> navigationItems,
                           Path componentOutputPath,
                           String sitemapBaseUrl,
                           @Nullable WebSitemapGenerator sitemapGenerator,
                           List<ArticleRender> articles) {
}
