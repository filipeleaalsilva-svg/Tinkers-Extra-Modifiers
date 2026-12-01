package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.item.EmbossLimitItems;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import slimeknights.tconstruct.library.modifiers.ModifierAspect;
import slimeknights.tconstruct.tools.modifiers.ToolModifier;

public final class ModEmbossmentExpanderTier2 extends ToolModifier {
    public ModEmbossmentExpanderTier2() {
        super(EmbossmentCapacity.TIER_2, 0xB37CE6);
        addItem(EmbossLimitItems.EXPANDER_TIER_2);
        addAspects(new TierRequirementAspect(), new ModifierAspect.SingleAspect(this),
            new ModifierAspect.DataAspect(this), ModifierAspect.freeModifier);
    }

    @Override
    protected boolean canApplyCustom(ItemStack stack) {
        return EmbossmentCapacity.isEligible(stack);
    }

    @Override
    public void applyEffect(NBTTagCompound root, NBTTagCompound modifierTag) { }
}
