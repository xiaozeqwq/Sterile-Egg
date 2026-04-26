package com.xiaoze_qwq_.sterile.egg.recipe;

import net.minecraft.recipe.Recipe;

public interface SterilizingRecipe extends Recipe<SterilizerRecipeInput> {
    int getTime();   // 加工所需 tick 数
}