package br.filipe.embosslimit.tconstruct;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.items.ItemStackHandler;

public class TileToolCosmeticBench extends TileEntity {
    public static final int SLOT_TOOL = 0;
    public static final int SLOT_PIGMENT = 1;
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
                return ToolCosmeticLogic.isEligibleTool(stack);
            }
            if (slot == SLOT_PIGMENT) {
                return ToolCosmeticLogic.isValidPigment(stack);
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

    public ItemStack getPigmentStack() {
        return inventory.getStackInSlot(SLOT_PIGMENT);
    }

    public boolean hasPigment() {
        ItemStack pigment = getPigmentStack();
        return !pigment.isEmpty() && ToolCosmeticLogic.isValidPigment(pigment) && pigment.getCount() >= 1;
    }

    public void consumePigment() {
        ItemStack pigment = getPigmentStack();
        if (!pigment.isEmpty() && ToolCosmeticLogic.isValidPigment(pigment)) {
            pigment.shrink(1);
            if (pigment.getCount() <= 0) {
                inventory.setStackInSlot(SLOT_PIGMENT, ItemStack.EMPTY);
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
