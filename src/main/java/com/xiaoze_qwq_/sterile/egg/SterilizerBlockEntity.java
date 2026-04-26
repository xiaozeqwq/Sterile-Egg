package com.xiaoze_qwq_.sterile.egg.block.entity;

import com.xiaoze_qwq_.sterile.egg.SterileEgg;
import com.xiaoze_qwq_.sterile.egg.block.SterilizerBlock;
import com.xiaoze_qwq_.sterile.egg.recipe.SterilizerRecipeInput;
import com.xiaoze_qwq_.sterile.egg.recipe.SterilizingRecipe;
import com.xiaoze_qwq_.sterile.egg.screen.SterilizerScreenHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.jetbrains.annotations.Nullable;

public class SterilizerBlockEntity extends BlockEntity implements NamedScreenHandlerFactory, SidedInventory {
    private final DefaultedList<ItemStack> inventory = DefaultedList.ofSize(4, ItemStack.EMPTY);
    private int progress = 0;
    private int totalTime = 0;

    private final PropertyDelegate propertyDelegate = new PropertyDelegate() {
        @Override public int get(int index) { return index == 0 ? progress : totalTime; }
        @Override public void set(int index, int value) { if (index == 0) progress = value; else totalTime = value; markDirty(); }
        @Override public int size() { return 2; }
    };

    public SterilizerBlockEntity(BlockPos pos, BlockState state) {
        super(SterileEgg.STERILIZER_BLOCK_ENTITY, pos, state);
    }

    public void tick() {
        if (world == null || world.isClient) return;
        boolean powered = world.getBlockState(pos).get(SterilizerBlock.POWERED);
        if (!powered) return;

        ItemStack input0 = inventory.get(0);
        ItemStack input1 = inventory.get(1);
        ItemStack input2 = inventory.get(2);
        ItemStack output = inventory.get(3);

        boolean inputsValid = !input0.isEmpty() && !input1.isEmpty() && !input2.isEmpty()
                && ItemStack.areItemsEqual(input0, input1)
                && ItemStack.areItemsEqual(input0, input2);

        if (!inputsValid) {
            if (progress != 0) resetProgress();
            return;
        }

        SterilizerRecipeInput recipeInput = new SterilizerRecipeInput(input0);
        var recipeOpt = world.getRecipeManager()
                .getFirstMatch(SterileEgg.STERILIZING_RECIPE_TYPE, recipeInput, world);
        if (recipeOpt.isEmpty()) {
            if (progress != 0) resetProgress();
            return;
        }

        SterilizingRecipe recipe = recipeOpt.get().value();
        ItemStack result = recipe.getResult(world.getRegistryManager());
        int resultCount = result.getCount() * 3;

        if (!output.isEmpty() && (!ItemStack.areItemsEqual(output, result) || output.getCount() + resultCount > output.getMaxCount())) {
            return;
        }

        if (totalTime == 0) {
            totalTime = recipe.getTime();
            markDirty();
            sync();
        }

        if (progress < totalTime) {
            progress++;
            markDirty();
            sync();
            if (progress >= totalTime) {
                input0.decrement(1);
                input1.decrement(1);
                input2.decrement(1);
                if (output.isEmpty()) {
                    ItemStack newOutput = result.copy();
                    newOutput.setCount(resultCount);
                    inventory.set(3, newOutput);
                } else {
                    output.increment(resultCount);
                }
                resetProgress();
            }
        }
    }

    private void resetProgress() {
        progress = 0;
        totalTime = 0;
        markDirty();
        sync();
    }

    private void sync() {
        if (world != null && !world.isClient) {
            world.updateListeners(pos, getCachedState(), getCachedState(), 3);
        }
    }

    // ===== SidedInventory 实现 =====
    @Override
    public int[] getAvailableSlots(Direction side) {
        if (side == Direction.DOWN) {
            return new int[]{3};   // 底部只能访问输出槽
        } else {
            return new int[]{0, 1, 2}; // 其他面只能访问输入槽
        }
    }

    @Override
    public boolean canInsert(int slot, ItemStack stack, @Nullable Direction dir) {
        // 允许从非底部方向向输入槽放入任何物品
        return dir != Direction.DOWN && slot >= 0 && slot <= 2;
    }

    @Override
    public boolean canExtract(int slot, ItemStack stack, Direction dir) {
        // 只允许从底部抽取输出槽的物品
        return dir == Direction.DOWN && slot == 3;
    }

    // ===== Inventory 方法 =====
    @Override public int size() { return inventory.size(); }
    @Override public boolean isEmpty() { return inventory.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getStack(int slot) { return inventory.get(slot); }
    @Override public ItemStack removeStack(int slot, int amount) { return Inventories.splitStack(inventory, slot, amount); }
    @Override public ItemStack removeStack(int slot) { return Inventories.removeStack(inventory, slot); }
    @Override public void setStack(int slot, ItemStack stack) { inventory.set(slot, stack); if (stack.getCount() > getMaxCountPerStack()) stack.setCount(getMaxCountPerStack()); markDirty(); }
    @Override public boolean canPlayerUse(PlayerEntity player) { return player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64; }
    @Override public void clear() { inventory.clear(); }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        super.writeNbt(nbt, lookup);
        Inventories.writeNbt(nbt, inventory, lookup);
        nbt.putInt("Progress", progress);
        nbt.putInt("TotalTime", totalTime);
    }

    @Override
    public void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        super.readNbt(nbt, lookup);
        Inventories.readNbt(nbt, inventory, lookup);
        progress = nbt.getInt("Progress");
        totalTime = nbt.getInt("TotalTime");
    }

    @Override
    public Text getDisplayName() { return Text.translatable("container.sterilizer"); }
    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity player) {
        return new SterilizerScreenHandler(syncId, inv, this, propertyDelegate);
    }
}