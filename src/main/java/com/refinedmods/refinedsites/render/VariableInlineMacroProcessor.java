package com.refinedmods.refinedsites.render;

import java.util.Map;
import java.util.function.Supplier;

import org.apache.commons.text.StringEscapeUtils;
import org.asciidoctor.ast.PhraseNode;
import org.asciidoctor.ast.StructuralNode;
import org.asciidoctor.extension.InlineMacroProcessor;

// Renders the value of a variable: var:config.controller.energyCapacity[]
class VariableInlineMacroProcessor extends InlineMacroProcessor {
    private final Supplier<PageContext> context;

    VariableInlineMacroProcessor(final Supplier<PageContext> context) {
        super("var");
        this.context = context;
    }

    @Override
    public PhraseNode process(final StructuralNode parent, final String target, final Map<String, Object> attributes) {
        final PageContext page = context.get();
        final String value = page.data().variables().get(target).orElseThrow(() -> new RuntimeException(
            "Variable " + target + " on page " + page.pagePath() + " not found, or it isn't a single value"
        ));
        return createPhraseNode(parent, "quoted", StringEscapeUtils.escapeHtml4(value), Map.of(),
            Map.of("type", "unquoted"));
    }
}
