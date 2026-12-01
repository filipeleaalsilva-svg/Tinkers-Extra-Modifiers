package br.filipe.embosslimit.tconstruct;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerModifierRemovalBench extends Container {
    public static final int TOOL_SLOT_INDEX = 0;
    public static final int STAR_SLOT_INDEX = 1;

    private final TileModifierRemovalBench tile;

    public ContainerModifierRemovalBench(InventoryPlayer playerInv, TileModifierRemovalBench tile) {
        this.tile = tile;

        // Slot 0: Tool slot (x=14, y=22)
        addSlotToContainer(new SlotItemHandler(tile.getInventory(), TileModifierRemovalBench.SLOT_TOOL, 14, 22) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return ModifierRemovalLogic.isEligibleTool(stack);
            }

            @Override
            public int getSlotStackLimit() {
                return 1;
            }
        });

        // Slot 1: Nether Star slot (x=14, y=52)
        addSlotToContainer(new SlotItemHandler(tile.getInventory(), TileModifierRemovalBench.SLOT_STAR, 14, 52) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return !stack.isEmpty() && stack.getItem() == Items.NETHER_STAR;
            }

            @Override
            public int getSlotStackLimit() {
                return 64;
            }
        });

        // Player Inventory (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 101 + row * 18));
            }
        }

        // Player Hotbar (1x9)
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, 160));
        }
    }

    public TileModifierRemovalBench getTile() {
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

            if (index == TOOL_SLOT_INDEX || index == STAR_SLOT_INDEX) {
                if (!this.mergeItemStack(itemstack1, 2, this.inventorySlots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (ModifierRemovalLogic.isEligibleTool(itemstack1)) {
                    if (!this.mergeItemStack(itemstack1, TOOL_SLOT_INDEX, TOOL_SLOT_INDEX + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!itemstack1.isEmpty() && itemstack1.getItem() == Items.NETHER_STAR) {
                    if (!this.mergeItemStack(itemstack1, STAR_SLOT_INDEX, STAR_SLOT_INDEX + 1, false)) {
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
