package com.xiaoze_qwq_.sterile.egg.item;

import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.EggEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class SterileEggItem extends Item {
    private static final double BAD_EGG_CHANCE = 0.10; // 10% 几率触发坏蛋效果

    public SterileEggItem(Settings settings) {
        super(settings);
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return 16;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (user.isSneaking()) {
            // 投掷
            if (!world.isClient) {
                EggEntity eggEntity = new EggEntity(world, user);
                eggEntity.setItem(stack);
                eggEntity.setVelocity(user, user.getPitch(), user.getYaw(), 0.0F, 1.5F, 1.0F);
                world.spawnEntity(eggEntity);
                world.playSound(null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.ENTITY_EGG_THROW, SoundCategory.PLAYERS, 0.5F, 0.4F);
            }
            if (!user.getAbilities().creativeMode) {
                stack.decrement(1);
            }
            user.incrementStat(Stats.USED.getOrCreateStat(this));
            return TypedActionResult.success(stack, world.isClient);
        } else {
            // 食用
            user.setCurrentHand(hand);
            return TypedActionResult.consume(stack);
        }
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        // 先应用食物组件效果
        FoodComponent food = stack.get(DataComponentTypes.FOOD);
        if (food != null && user instanceof PlayerEntity player) {
            player.getHungerManager().add(food.nutrition(), food.saturation());
        }
        // 食用音效
        world.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.PLAYERS, 1.0f, 1.0f);
        if (user instanceof PlayerEntity player) {
            player.incrementStat(Stats.USED.getOrCreateStat(this));
        }

        // 坏蛋效果
        if (!world.isClient && user instanceof PlayerEntity player && world.getRandom().nextDouble() < BAD_EGG_CHANCE) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 428 * 20, 0));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 428 * 20, 0));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 428 * 20, 0));

            if (player instanceof ServerPlayerEntity serverPlayer) {
                Identifier advancementId = Identifier.of("sterile-egg", "all_microbe_attack");
                AdvancementEntry advancementEntry = serverPlayer.server.getAdvancementLoader().get(advancementId);
                if (advancementEntry != null) {
                    AdvancementProgress progress = serverPlayer.getAdvancementTracker().getProgress(advancementEntry);
                    if (!progress.isDone()) {
                        for (String criterion : progress.getUnobtainedCriteria()) {
                            serverPlayer.getAdvancementTracker().grantCriterion(advancementEntry, criterion);
                        }
                    }
                }
            }
        }

        // 减少物品数量（创造模式不消耗）
        if (!(user instanceof PlayerEntity player) || !player.getAbilities().creativeMode) {
            stack.decrement(1);
        }
        return stack;
    }
}