package br.filipe.embosslimit.tconstruct;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import slimeknights.tconstruct.library.Util;
import slimeknights.tconstruct.library.modifiers.ModifierAspect;
import slimeknights.tconstruct.library.modifiers.TinkerGuiException;

public final class EmbossLimitAspect extends ModifierAspect {
    private final ModifierAspect originalAspect;

    public EmbossLimitAspect(ModifierAspect originalAspect) {
        this.originalAspect = originalAspect;
    }

    @Override
    public boolean canApply(ItemStack stack, ItemStack original) throws TinkerGuiException {
        if (!EmbossmentCapacity.isEligible(stack)) return originalAspect.canApply(stack, original);
        NBTTagCompound root = stack.getTagCompound();
        int count = EmbossmentCapacity.count(root);
        int capacity = EmbossmentCapacity.capacity(root);
        if (count >= capacity) {
            throw new TinkerGuiException(Util.translateFormatted("gui.embosslimit.capacity_reached", count, capacity));
        }
        return true;
    }

    @Override
    public void updateNBT(NBTTagCompound root, NBTTagCompound modifierTag) {
        // The original aspect is read-only, too. Never migrate existing tools.
    }
}
