package br.filipe.embosslimit.tconstruct;

import net.minecraft.nbt.NBTTagCompound;
import slimeknights.tconstruct.library.tools.ToolNBT;
import slimeknights.tconstruct.library.traits.AbstractTrait;
import slimeknights.tconstruct.library.utils.TagUtil;
import slimeknights.tconstruct.library.utils.TinkerUtil;

public final class TraitCatalyticResonance extends AbstractTrait {
    public static final String IDENTIFIER = "catalytic_resonance";

    public TraitCatalyticResonance() {
        super(IDENTIFIER, 0x38B6FF);
    }

    public static void applyResonanceBonus(NBTTagCompound root) {
        if (root == null) return;
        ToolNBT data = TagUtil.getToolStats(root);
        data.durability = Math.max(1, Math.round(data.durability * 1.10F));
        data.speed = data.speed * 1.10F;
        data.attack = data.attack * 1.10F;
        data.modifiers = Math.max(0, data.modifiers + 1);
        TagUtil.setToolTag(root, data.get());
    }

    @Override
    public void applyEffect(NBTTagCompound root, NBTTagCompound modifierTag) {
        if (root == null) return;
        if (TinkerUtil.hasTrait(root, this.identifier)) {
            return;
        }
        super.applyEffect(root, modifierTag);
        applyResonanceBonus(root);
    }
}
