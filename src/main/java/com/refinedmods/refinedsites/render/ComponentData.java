package com.refinedmods.refinedsites.render;

import com.refinedmods.refinedsites.model.Component;

// The data files of a component that pages can refer to.
record ComponentData(RecipeBook recipeBook, Variables variables) {
    static ComponentData load(final Component component) {
        return new ComponentData(RecipeBook.load(component), Variables.load(component));
    }
}
