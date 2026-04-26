package com.xiaoze_qwq_.sterile.egg.item;

import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.EggEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class SterileEggItem extends Item {
    private static final double BAD_EGG_CHANCE = 50.00;

    public SterileEggItem(Settings settings) {
        super(settings);
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return 16; // 0.8 秒
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        // 潜行时投掷鸡蛋
        if (user.isSneaking()) {
            if (!world.isClient) {
                // 生成鸡蛋实体
                EggEntity eggEntity = new EggEntity(world, user);
                eggEntity.setItem(stack);
                eggEntity.setVelocity(user, user.getPitch(), user.getYaw(), 0.0F, 1.5F, 1.0F);
                world.spawnEntity(eggEntity);

                // 播放投掷音效
                world.playSound(null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.ENTITY_EGG_THROW, SoundCategory.PLAYERS, 0.5F, 0.4F);
            }

            // 消耗物品（非创造模式）
            if (!user.getAbilities().creativeMode) {
                stack.decrement(1);
            }

            // 增加统计
            user.incrementStat(Stats.USED.getOrCreateStat(this));

            return TypedActionResult.success(stack, world.isClient);
        } else {
            // 正常食用：调用父类方法（会触发 finishUsing 及食物逻辑）
            return super.use(world, user, hand);
        }
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (!world.isClient && user instanceof PlayerEntity player) {
            // 播放鸡蛋破碎声
            var eggBreakSound = Registries.SOUND_EVENT.get(Identifier.of("minecraft", "entity.egg.break"));
            if (eggBreakSound != null) {
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        eggBreakSound, SoundCategory.PLAYERS, 1.0f, 1.0f);
            }
            // 食用声
            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.PLAYERS, 1.0f, 1.0f);

            player.incrementStat(Stats.USED.getOrCreateStat(this));

            // 0.1% 概率触发坏蛋效果
            if (world.getRandom().nextDouble() < BAD_EGG_CHANCE) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 428 * 20, 0));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 428 * 20, 0));

                // 授予成就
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
        }
        // 调用父类，会再应用一次食物组件的效果（饥饿+2，饱和度+1）
        // 加上游戏内部已经自动应用的一次，共：饥饿+4，饱和度+2
        return super.finishUsing(stack, world, user);
    }
}