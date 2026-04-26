package com.xiaoze_qwq_.sterile.egg.screen;

import com.xiaoze_qwq_.sterile.egg.SterileEgg;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

public class SterilizerScreenHandler extends ScreenHandler {
    private final Inventory inventory;
    private final PropertyDelegate propertyDelegate;

    public SterilizerScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, new SimpleInventory(4), new ArrayPropertyDelegate(2));
    }

    public SterilizerScreenHandler(int syncId, PlayerInventory playerInventory, Inventory inventory, PropertyDelegate propertyDelegate) {
        super(SterileEgg.STERILIZER_SCREEN_HANDLER, syncId);
        this.inventory = inventory;
        this.propertyDelegate = propertyDelegate;
        inventory.onOpen(playerInventory.player);
        this.addProperties(propertyDelegate);

        // 输入槽（0,1,2）
        this.addSlot(new Slot(inventory, 0, 8, 48));
        this.addSlot(new Slot(inventory, 1, 26, 48));
        this.addSlot(new Slot(inventory, 2, 44, 48));

        // 输出槽（3，不可放入）
        this.addSlot(new OutputSlot(inventory, 3, 98, 48));

        // 玩家背包
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        // 热键栏
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    static class OutputSlot extends Slot {
        public OutputSlot(Inventory inventory, int index, int x, int y) {
            super(inventory, index, x, y);
        }
        @Override
        public boolean canInsert(ItemStack stack) {
            return false;
        }
    }

    public int getProgress() {
        int progress = propertyDelegate.get(0);
        int total = propertyDelegate.get(1);
        return total == 0 ? 0 : progress * 24 / total;
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slotIndex) {
        ItemStack original = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasStack()) {
            ItemStack stack = slot.getStack();
            original = stack.copy();
            if (slotIndex == 3) {
                if (!this.insertItem(stack, 4, this.slots.size(), true))
                    return ItemStack.EMPTY;
            } else if (slotIndex < 3) {
                if (!this.insertItem(stack, 4, this.slots.size(), true))
                    return ItemStack.EMPTY;
            } else {
                if (!this.insertItem(stack, 0, 3, false))
                    return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.setStack(ItemStack.EMPTY);
            else slot.markDirty();
        }
        return original;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return inventory.canPlayerUse(player);
    }
}