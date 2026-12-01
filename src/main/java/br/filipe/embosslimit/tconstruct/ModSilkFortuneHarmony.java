package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.item.EmbossLimitItems;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import slimeknights.tconstruct.library.modifiers.ModifierAspect;
import slimeknights.tconstruct.library.modifiers.TinkerGuiException;
import slimeknights.tconstruct.tools.modifiers.ToolModifier;

public final class ModSilkFortuneHarmony extends ToolModifier {
    public ModSilkFortuneHarmony() {
        super(SilkFortuneHarmony.MODIFIER_ID, 0xE2BA48);
        addItem(EmbossLimitItems.SILK_FORTUNE_HARMONY);
        addAspects(new ModifierAspect.SingleAspect(this), new ModifierAspect.DataAspect(this),
            ModifierAspect.freeModifier);
    }

    @Override
    protected boolean canApplyCustom(ItemStack stack) throws TinkerGuiException {
        return SilkFortuneHarmony.isEligibleTool(stack);
    }

    @Override
    public void applyEffect(NBTTagCompound root, NBTTagCompound modifierTag) {
        if (!root.hasKey(SilkFortuneHarmony.MODE_TAG)) {
            root.setInteger(SilkFortuneHarmony.MODE_TAG, SilkFortuneHarmony.MODE_FORTUNE);
        }
        SilkFortuneHarmony.syncEnchantments(root);
    }
}
