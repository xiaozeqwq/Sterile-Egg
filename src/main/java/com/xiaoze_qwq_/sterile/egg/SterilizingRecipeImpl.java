package com.xiaoze_qwq_.sterile.egg.recipe;

import com.xiaoze_qwq_.sterile.egg.SterileEgg;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class SterilizingRecipeImpl implements SterilizingRecipe {
    private final Identifier id;
    private final Ingredient input;
    private final ItemStack output;
    private final int time;   // 新增

    public SterilizingRecipeImpl(Identifier id, Ingredient input, ItemStack output, int time) {
        this.id = id;
        this.input = input;
        this.output = output;
        this.time = time;
    }

    public Identifier getId() {
        return id;
    }

    public Ingredient getInput() {
        return input;
    }

    public ItemStack getOutput() {
        return output;
    }

    @Override
    public int getTime() {
        return time;
    }

    @Override
    public boolean matches(SterilizerRecipeInput inv, World world) {
        return input.test(inv.getStackInSlot(0));
    }

    @Override
    public ItemStack craft(SterilizerRecipeInput inv, RegistryWrapper.WrapperLookup registries) {
        return output.copy();
    }

    @Override
    public boolean fits(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResult(RegistryWrapper.WrapperLookup registries) {
        return output.copy();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SterileEgg.STERILIZING_RECIPE_SERIALIZER;
    }

    @Override
    public RecipeType<?> getType() {
        return SterileEgg.STERILIZING_RECIPE_TYPE;
    }
}