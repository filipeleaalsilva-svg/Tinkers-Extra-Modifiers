package br.filipe.embosslimit.tconstruct;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerToolCosmeticBench extends Container {
    public static final int TOOL_SLOT_INDEX = 0;
    public static final int PIGMENT_SLOT_INDEX = 1;

    private final TileToolCosmeticBench tile;

    public ContainerToolCosmeticBench(InventoryPlayer playerInv, TileToolCosmeticBench tile) {
        this.tile = tile;

        // Slot 0: Tinkers tool (left column)
        addSlotToContainer(new SlotItemHandler(tile.getInventory(), TileToolCosmeticBench.SLOT_TOOL, 14, 24) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return ToolCosmeticLogic.isEligibleTool(stack);
            }

            @Override
            public int getSlotStackLimit() {
                return 1;
            }
        });

        // Slot 1: Dye / Lapis pigment (symbolic cost)
        addSlotToContainer(new SlotItemHandler(tile.getInventory(), TileToolCosmeticBench.SLOT_PIGMENT, 44, 24) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return ToolCosmeticLogic.isValidPigment(stack);
            }

            @Override
            public int getSlotStackLimit() {
                return 64;
            }
        });

        // Player Inventory (3x9), centered inside 248px wide GUI: x = (248 - 162)/2 + 1 = 44
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 44 + col * 18, 128 + row * 18));
            }
        }

        // Player Hotbar (1x9)
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(playerInv, col, 44 + col * 18, 186));
        }
    }

    public TileToolCosmeticBench getTile() {
        return tile;
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        if (tile == null || tile.isInvalid()) return false;
        if (tile.getWorld() != null && tile.getWorld().getTileEntity(tile.getPos()) != tile) return false;
        return playerIn.getDistanceSq(
            tile.getPos().getX() + 0.5D,
            tile.getPos().getY() + 0.5D,
            tile.getPos().getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack itemstack1 = slot.getStack();
            itemstack = itemstack1.copy();

            if (index == TOOL_SLOT_INDEX || index == PIGMENT_SLOT_INDEX) {
                if (!this.mergeItemStack(itemstack1, 2, this.inventorySlots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (ToolCosmeticLogic.isEligibleTool(itemstack1)) {
                    if (!this.mergeItemStack(itemstack1, TOOL_SLOT_INDEX, TOOL_SLOT_INDEX + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (ToolCosmeticLogic.isValidPigment(itemstack1)) {
                    if (!this.mergeItemStack(itemstack1, PIGMENT_SLOT_INDEX, PIGMENT_SLOT_INDEX + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else {
                    return ItemStack.EMPTY;
                }
            }

            if (itemstack1.isEmpty()) {
                slot.putStack(ItemStack.EMPTY);
            } else {
                slot.onSlotChanged();
            }
        }
        return itemstack;
    }
}
