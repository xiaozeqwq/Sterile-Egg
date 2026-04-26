package com.xiaoze_qwq_.sterile.egg;

import com.xiaoze_qwq_.sterile.egg.block.SterilizerBlock;
import com.xiaoze_qwq_.sterile.egg.block.entity.SterilizerBlockEntity;
import com.xiaoze_qwq_.sterile.egg.item.SterileEggItem;
import com.xiaoze_qwq_.sterile.egg.recipe.SterilizingRecipe;
import com.xiaoze_qwq_.sterile.egg.recipe.SterilizingRecipeImpl;
import com.xiaoze_qwq_.sterile.egg.recipe.SterilizingRecipeSerializer;
import com.xiaoze_qwq_.sterile.egg.screen.SterilizerScreenHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.WeakHashMap;

public class SterileEgg implements ModInitializer {
    public static final String MOD_ID = "sterile-egg";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final WeakHashMap<PlayerEntity, ItemStack> lastUsedItem = new WeakHashMap<>();

    public static final Item STERILE_EGG = new SterileEggItem(new Item.Settings()
            .maxCount(16)
            .food(new FoodComponent.Builder()
                    .nutrition(2)
                    .saturationModifier(0.25f)
                    .alwaysEdible()
                    .build()));

    public static final RecipeType<SterilizingRecipe> STERILIZING_RECIPE_TYPE = new RecipeType<>() {};
    public static final RecipeSerializer<SterilizingRecipeImpl> STERILIZING_RECIPE_SERIALIZER = new SterilizingRecipeSerializer();

    public static Block STERILIZER_BLOCK;
    public static BlockEntityType<SterilizerBlockEntity> STERILIZER_BLOCK_ENTITY;
    public static ScreenHandlerType<SterilizerScreenHandler> STERILIZER_SCREEN_HANDLER;

    @Override
    public void onInitialize() {
        // 注册灭菌蛋物品
        Registry.register(Registries.ITEM, Identifier.of(MOD_ID, "sterile_egg"), STERILE_EGG);

        // 注册物品组
        RegistryKey<ItemGroup> itemGroupKey = RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.of(MOD_ID, "general"));
        Registry.register(Registries.ITEM_GROUP, itemGroupKey, FabricItemGroup.builder()
                .displayName(Text.literal("Sterile Egg Mod"))
                .icon(() -> new ItemStack(STERILE_EGG))
                .entries((context, entries) -> entries.add(STERILE_EGG))
                .build());

        // 监听玩家使用物品
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (isCleansingItem(stack)) {
                lastUsedItem.put(player, stack.copy());
                if (player instanceof ServerPlayerEntity serverPlayer) {
                    serverPlayer.getServer().execute(() -> {
                        ItemStack used = lastUsedItem.remove(player);
                        if (used != null && isCleansingItem(used)) {
                            if (player.hasStatusEffect(StatusEffects.POISON))
                                player.removeStatusEffect(StatusEffects.POISON);
                            if (player.hasStatusEffect(StatusEffects.HUNGER))
                                player.removeStatusEffect(StatusEffects.HUNGER);
                        }
                    });
                }
            }
            return TypedActionResult.pass(stack);
        });

        // 注册灭菌器方块
        STERILIZER_BLOCK = Registry.register(Registries.BLOCK, Identifier.of(MOD_ID, "sterilizer"),
                new SterilizerBlock(AbstractBlock.Settings.create()
                        .strength(2.0f)
                        .requiresTool()));

        Registry.register(Registries.ITEM, Identifier.of(MOD_ID, "sterilizer"),
                new BlockItem(STERILIZER_BLOCK, new Item.Settings()));

        STERILIZER_BLOCK_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE,
                Identifier.of(MOD_ID, "sterilizer"),
                FabricBlockEntityTypeBuilder.create(SterilizerBlockEntity::new, STERILIZER_BLOCK).build());

        Registry.register(Registries.RECIPE_TYPE, Identifier.of(MOD_ID, "sterilizing"), STERILIZING_RECIPE_TYPE);
        Registry.register(Registries.RECIPE_SERIALIZER, Identifier.of(MOD_ID, "sterilizing"), STERILIZING_RECIPE_SERIALIZER);

        // 注册 ScreenHandlerType - 使用显式 lambda 确保类型正确
        // 注册 ScreenHandlerType
        STERILIZER_SCREEN_HANDLER = Registry.register(
            Registries.SCREEN_HANDLER,
            Identifier.of(MOD_ID, "sterilizer"),
            new ScreenHandlerType<>(SterilizerScreenHandler::new, FeatureSet.empty())
        );

        LOGGER.info("Sterile Egg mod initialized!");
    }

    public static boolean isCleansingItem(ItemStack stack) {
        Item item = stack.getItem();
        if (item == Items.MILK_BUCKET) return true;
        if (item == Items.HONEY_BOTTLE) return true;
        if (item == Items.POTION) {
            PotionContentsComponent contents = stack.get(DataComponentTypes.POTION_CONTENTS);
            if (contents != null && contents.potion().isPresent() && contents.potion().get().value() == Potions.WATER) {
                return true;
            }
        }
        return false;
    }
}