package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.item.EmbossLimitItems;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import slimeknights.tconstruct.library.modifiers.ModifierAspect;
import slimeknights.tconstruct.tools.modifiers.ToolModifier;

public final class ModPickaxeTiller extends ToolModifier {
    public ModPickaxeTiller() {
        super(PickaxeTilling.MODIFIER_ID, 0x2EA86B);
        addItem(EmbossLimitItems.PICKAXE_TILLER);
        addAspects(new ModifierAspect.SingleAspect(this), new ModifierAspect.DataAspect(this),
            ModifierAspect.freeModifier);
    }

    @Override
    protected boolean canApplyCustom(ItemStack stack) {
        return PickaxeTilling.isEligiblePickaxe(stack);
    }

    @Override
    public void applyEffect(NBTTagCompound root, NBTTagCompound modifierTag) {
        if (!root.hasKey(PickaxeTilling.ACTIVE_TAG)) {
            root.setBoolean(PickaxeTilling.ACTIVE_TAG, false);
        }
    }
}
