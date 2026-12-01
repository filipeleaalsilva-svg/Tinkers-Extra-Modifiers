package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.item.EmbossLimitItems;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import slimeknights.tconstruct.library.modifiers.ModifierAspect;
import slimeknights.tconstruct.library.modifiers.TinkerGuiException;
import slimeknights.tconstruct.tools.modifiers.ToolModifier;

public final class ModToolMagnet extends ToolModifier {
    public ModToolMagnet() {
        super(ToolMagnet.MODIFIER_ID, 0xD63B3B);
        addItem(EmbossLimitItems.MAGNET_CORE);
        addAspects(new ModifierAspect.SingleAspect(this), new ModifierAspect.DataAspect(this),
            ModifierAspect.freeModifier);
    }

    @Override
    protected boolean canApplyCustom(ItemStack stack) throws TinkerGuiException {
        return ToolMagnet.isEligibleTool(stack);
    }

    @Override
    public void applyEffect(NBTTagCompound root, NBTTagCompound modifierTag) {
        if (!root.hasKey(ToolMagnet.ACTIVE_TAG)) {
            root.setBoolean(ToolMagnet.ACTIVE_TAG, false);
        }
    }
}
