package br.filipe.embosslimit.tconstruct;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import slimeknights.tconstruct.library.Util;
import slimeknights.tconstruct.library.modifiers.ModifierAspect;
import slimeknights.tconstruct.library.modifiers.TinkerGuiException;

public final class TierRequirementAspect extends ModifierAspect {
    private final String requiredModifierId;
    private final String errorKey;

    public TierRequirementAspect() {
        this(EmbossmentCapacity.TIER_1, null);
    }

    public TierRequirementAspect(String requiredModifierId, String errorKey) {
        this.requiredModifierId = requiredModifierId;
        this.errorKey = errorKey;
    }

    @Override
    public boolean canApply(ItemStack stack, ItemStack original) throws TinkerGuiException {
        boolean ok = original != null && EmbossmentCapacity.hasModifier(original.getTagCompound(), requiredModifierId);
        if (!ok && errorKey != null) {
            throw new TinkerGuiException(Util.translate(errorKey));
        }
        return ok;
    }

    @Override
    public void updateNBT(NBTTagCompound root, NBTTagCompound modifierTag) { }
}
