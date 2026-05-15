package com.xiaoze_qwq_.sterile.egg.mixin;

import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class EggItemFinishMixin {

    @Inject(method = "finishUsing", at = @At("RETURN"))
    private void onFinishUsing(World world, LivingEntity user, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack stack = cir.getReturnValue();
        // 仅当物品是鸡蛋且为服务端时触发
        if (stack.getItem() == Items.EGG && !world.isClient && user instanceof PlayerEntity player) {
            // 75% 几率触发坏蛋效果（中毒、饥饿、恶心，428秒）
            if (world.getRandom().nextDouble() < 0.75) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 428 * 20, 0));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 428 * 20, 0));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 428 * 20, 0));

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
    }
}