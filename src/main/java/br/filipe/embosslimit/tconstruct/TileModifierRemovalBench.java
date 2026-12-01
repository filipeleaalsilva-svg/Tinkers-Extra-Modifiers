package br.filipe.embosslimit.tconstruct;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.items.ItemStackHandler;

public class TileModifierRemovalBench extends TileEntity {
    public static final int SLOT_TOOL = 0;
    public static final int SLOT_STAR = 1;
    public static final int INVENTORY_SIZE = 2;

    private final ItemStackHandler inventory = new ItemStackHandler(INVENTORY_SIZE) {
        @Override
        protected void onContentsChanged(int slot) {
            markDirty();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (stack == null || stack.isEmpty()) return false;
            if (slot == SLOT_TOOL) {
                return ModifierRemovalLogic.isEligibleTool(stack);
            }
            if (slot == SLOT_STAR) {
                return stack.getItem() == Items.NETHER_STAR;
            }
            return false;
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == SLOT_TOOL ? 1 : 64;
        }
    };

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public ItemStack getToolStack() {
        return inventory.getStackInSlot(SLOT_TOOL);
    }

    public ItemStack getStarStack() {
        return inventory.getStackInSlot(SLOT_STAR);
    }

    public boolean hasNetherStar() {
        ItemStack star = getStarStack();
        return !star.isEmpty() && star.getItem() == Items.NETHER_STAR && star.getCount() >= 1;
    }

    public void consumeNetherStar() {
        ItemStack star = getStarStack();
        if (!star.isEmpty() && star.getItem() == Items.NETHER_STAR) {
            star.shrink(1);
            if (star.getCount() <= 0) {
                inventory.setStackInSlot(SLOT_STAR, ItemStack.EMPTY);
            }
            markDirty();
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        if (compound.hasKey("Inventory")) {
            inventory.deserializeNBT(compound.getCompoundTag("Inventory"));
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setTag("Inventory", inventory.serializeNBT());
        return compound;
    }
}
