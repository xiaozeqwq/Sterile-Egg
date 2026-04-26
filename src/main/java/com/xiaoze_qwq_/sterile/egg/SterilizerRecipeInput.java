package com.xiaoze_qwq_.sterile.egg.recipe;

import net.minecraft.item.ItemStack;
import net.minecraft.recipe.input.RecipeInput;

public record SterilizerRecipeInput(ItemStack stack) implements RecipeInput {
    @Override
    public ItemStack getStackInSlot(int slot) {
        return stack;
    }
    @Override
    public int getSize() {
        return 1;
    }
}