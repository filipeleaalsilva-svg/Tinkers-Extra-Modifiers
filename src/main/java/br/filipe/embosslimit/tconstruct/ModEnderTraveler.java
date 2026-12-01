package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.item.EmbossLimitItems;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import slimeknights.tconstruct.library.modifiers.ModifierAspect;
import slimeknights.tconstruct.tools.modifiers.ToolModifier;

public final class ModEnderTraveler extends ToolModifier {
    public ModEnderTraveler() {
        super(EnderTraveler.MODIFIER_ID, 0x1B7B6C);
        addItem(EmbossLimitItems.ENDER_TRAVELER);
        addAspects(new ModifierAspect.SingleAspect(this), new ModifierAspect.DataAspect(this),
            ModifierAspect.freeModifier);
    }

    @Override
    protected boolean canApplyCustom(ItemStack stack) {
        return EnderTraveler.isEligibleTool(stack);
    }

    @Override
    public void applyEffect(NBTTagCompound root, NBTTagCompound modifierTag) { }
}
