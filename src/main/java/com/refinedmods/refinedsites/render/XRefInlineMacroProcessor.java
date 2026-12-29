package com.refinedmods.refinedsites.render;

import java.nio.file.Path;
import java.util.Map;
import java.util.function.Supplier;

import org.asciidoctor.Asciidoctor;
import org.asciidoctor.ast.PhraseNode;
import org.asciidoctor.ast.StructuralNode;
import org.asciidoctor.extension.InlineMacroProcessor;

class XRefInlineMacroProcessor extends InlineMacroProcessor {
    private final Supplier<PageContext> context;
    private final Asciidoctor asciidoctor;

    XRefInlineMacroProcessor(final Supplier<PageContext> context, final Asciidoctor asciidoctor) {
        super("xref");
        this.context = context;
        this.asciidoctor = asciidoctor;
    }

    @Override
    public PhraseNode process(final StructuralNode parent, final String target, final Map<String, Object> attributes) {
        final PageContext page = context.get();
        final Path currentPagePath = page.pagePath();
        final String actualTarget;
        final String anchor;
        if (target.contains("#")) {
            actualTarget = target.substring(0, target.indexOf('#'));
            anchor = target.substring(target.indexOf('#') + 1);
        } else {
            actualTarget = target;
            anchor = null;
        }
        final Path referencedPagePath = currentPagePath.getParent().resolve(actualTarget).normalize();
        final StringBuilder result = new StringBuilder();
        result.append("<a href=\"");
        result.append(page.component().getRelativePagePath(currentPagePath.getParent(), referencedPagePath));
        if (anchor != null) {
            result.append("#").append(anchor);
        }
        result.append("\"");
        page.icons().resolve(asciidoctor, page.attributeCache(), referencedPagePath).ifPresent(iconId -> result
            .append(" data-icon-id=\"")
            .append(iconId)
            .append("\""));
        result.append(">");
        result.append(!attributes.containsKey("1")
            ? page.attributeCache().getName(asciidoctor, referencedPagePath)
            : (String) attributes.get("1"));
        result.append("</a>");
        return createPhraseNode(parent, "quoted", result.toString(), Map.of(), Map.of("type", "unquoted"));
    }
}
