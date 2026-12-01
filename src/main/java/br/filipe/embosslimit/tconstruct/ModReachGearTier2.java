package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.item.EmbossLimitItems;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import slimeknights.tconstruct.library.modifiers.ModifierAspect;
import slimeknights.tconstruct.tools.modifiers.ToolModifier;

public final class ModReachGearTier2 extends ToolModifier {
    public ModReachGearTier2() {
        super(ReachGear.TIER_2_ID, 0x26E6A6);
        addItem(EmbossLimitItems.REACH_GEAR_2);
        addAspects(
            new TierRequirementAspect(ReachGear.TIER_1_ID, "gui.embosslimit.requires_reach_1"),
            new ModifierAspect.SingleAspect(this),
            new ModifierAspect.DataAspect(this),
            ModifierAspect.freeModifier);
    }

    @Override
    protected boolean canApplyCustom(ItemStack stack) {
        return ReachGear.isEligibleTool(stack);
    }

    @Override
    public void applyEffect(NBTTagCompound root, NBTTagCompound modifierTag) { }
}
