package br.filipe.embosslimit.tconstruct;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import slimeknights.tconstruct.library.modifiers.ModifierAspect;

public final class TierRequirementAspect extends ModifierAspect {
    @Override
    public boolean canApply(ItemStack stack, ItemStack original) {
        return original != null && EmbossmentCapacity.hasModifier(original.getTagCompound(), EmbossmentCapacity.TIER_1);
    }

    @Override
    public void updateNBT(NBTTagCompound root, NBTTagCompound modifierTag) { }
}
