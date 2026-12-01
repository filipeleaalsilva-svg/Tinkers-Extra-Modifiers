package br.filipe.embosslimit.tconstruct;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import slimeknights.tconstruct.library.modifiers.ModifierAspect;

public final class TierRequirementAspect extends ModifierAspect {
    private final String requiredModifierId;

    public TierRequirementAspect() {
        this(EmbossmentCapacity.TIER_1);
    }

    public TierRequirementAspect(String requiredModifierId) {
        this.requiredModifierId = requiredModifierId;
    }

    public TierRequirementAspect(String requiredModifierId, String errorKey) {
        this(requiredModifierId);
    }

    @Override
    public boolean canApply(ItemStack stack, ItemStack original) {
        return original != null && EmbossmentCapacity.hasModifier(original.getTagCompound(), requiredModifierId);
    }

    @Override
    public void updateNBT(NBTTagCompound root, NBTTagCompound modifierTag) { }
}
