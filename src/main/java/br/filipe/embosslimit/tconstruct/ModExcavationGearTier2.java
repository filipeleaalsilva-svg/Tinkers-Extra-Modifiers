package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.item.EmbossLimitItems;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import slimeknights.tconstruct.library.Util;
import slimeknights.tconstruct.library.modifiers.ModifierAspect;
import slimeknights.tconstruct.library.modifiers.TinkerGuiException;
import slimeknights.tconstruct.tools.modifiers.ToolModifier;

public final class ModExcavationGearTier2 extends ToolModifier {
    public ModExcavationGearTier2() {
        super(ExcavationGear.TIER_2_ID, 0xE6B836);
        addItem(EmbossLimitItems.EXCAVATION_GEAR_2);
        addAspects(
            new TierRequirementAspect(ExcavationGear.TIER_1_ID, "gui.embosslimit.requires_excavation_1"),
            new ModifierAspect.SingleAspect(this),
            new ModifierAspect.DataAspect(this),
            ModifierAspect.freeModifier);
    }

    @Override
    protected boolean canApplyCustom(ItemStack stack) throws TinkerGuiException {
        if (!ExcavationGear.isEligibleTool(stack)) {
            throw new TinkerGuiException(Util.translate("gui.embosslimit.harvest_aoe_only"));
        }
        return true;
    }

    @Override
    public void applyEffect(NBTTagCompound root, NBTTagCompound modifierTag) {
        if (!modifierTag.getBoolean("init")) {
            modifierTag.setBoolean("init", true);
            root.setInteger(ExcavationGear.MODE_TAG, ExcavationGear.MODE_AREA);
        }
    }
}
