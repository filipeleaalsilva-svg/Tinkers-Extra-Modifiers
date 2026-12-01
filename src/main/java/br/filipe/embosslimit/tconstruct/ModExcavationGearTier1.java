package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.item.EmbossLimitItems;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import slimeknights.tconstruct.library.Util;
import slimeknights.tconstruct.library.modifiers.ModifierAspect;
import slimeknights.tconstruct.library.modifiers.TinkerGuiException;
import slimeknights.tconstruct.tools.modifiers.ToolModifier;

public final class ModExcavationGearTier1 extends ToolModifier {
    public ModExcavationGearTier1() {
        super(ExcavationGear.TIER_1_ID, 0xCC7A3E);
        addItem(EmbossLimitItems.EXCAVATION_GEAR_1);
        addAspects(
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
        if (!root.hasKey(ExcavationGear.MODE_TAG)) {
            root.setInteger(ExcavationGear.MODE_TAG, ExcavationGear.MODE_LINE);
        }
    }
}
