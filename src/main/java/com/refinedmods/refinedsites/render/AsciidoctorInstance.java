package com.refinedmods.refinedsites.render;

import org.asciidoctor.Asciidoctor;

// An Asciidoctor instance with its own extensions, for use by a single thread.
record AsciidoctorInstance(Asciidoctor asciidoctor, PageContextHolder pageContextHolder) implements AutoCloseable {
    static AsciidoctorInstance create() {
        final Asciidoctor asciidoctor = Asciidoctor.Factory.create();
        final PageContextHolder pageContextHolder = new PageContextHolder();
        asciidoctor.createGroup()
            .includeProcessor(new IncludeProcessorImpl())
            .treeprocessor(new ImageTreeprocessor(pageContextHolder))
            .inlineMacro(new XRefInlineMacroProcessor(pageContextHolder, asciidoctor))
            .blockMacro(new RecipesBlockMacroProcessor(pageContextHolder))
            .inlineMacro(new VariableInlineMacroProcessor(pageContextHolder))
            .register();
        return new AsciidoctorInstance(asciidoctor, pageContextHolder);
    }

    @Override
    public void close() {
        asciidoctor.close();
    }
}
