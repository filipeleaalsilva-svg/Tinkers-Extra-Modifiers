package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.item.EmbossLimitItems;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import slimeknights.tconstruct.library.modifiers.ModifierAspect;
import slimeknights.tconstruct.tools.modifiers.ToolModifier;

public final class ModEmbossmentExpanderTier1 extends ToolModifier {
    public ModEmbossmentExpanderTier1() {
        super(EmbossmentCapacity.TIER_1, 0xE6BA51);
        addItem(EmbossLimitItems.EXPANDER_TIER_1);
        addAspects(new ModifierAspect.SingleAspect(this), new ModifierAspect.DataAspect(this),
            ModifierAspect.freeModifier);
    }

    @Override
    protected boolean canApplyCustom(ItemStack stack) {
        return EmbossmentCapacity.isEligible(stack);
    }

    @Override
    public void applyEffect(NBTTagCompound root, NBTTagCompound modifierTag) {
        // Capacity is derived from modifier presence; native aspects account for slot cost.
    }
}
