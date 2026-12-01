package br.filipe.embosslimit.tconstruct;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.init.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import slimeknights.tconstruct.library.Util;
import slimeknights.tconstruct.library.modifiers.IToolMod;
import slimeknights.tconstruct.library.modifiers.ModifierAspect;
import slimeknights.tconstruct.library.modifiers.TinkerGuiException;
import slimeknights.tconstruct.library.utils.TagUtil;
import slimeknights.tconstruct.library.utils.TinkerUtil;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.modifiers.ModSilktouch;

public final class HarmonySilktouch extends ModSilktouch {
    public HarmonySilktouch() {
        super();
        addAspects(new ModifierAspect() {
            @Override
            public boolean canApply(ItemStack stack, ItemStack original) throws TinkerGuiException {
                NBTTagCompound root = TagUtil.getTagSafe(stack);
                if (TinkerUtil.hasModifier(root, SilkFortuneHarmony.LUCK_ID)) {
                    if (!SilkFortuneHarmony.hasModifier(root)) {
                        throw new TinkerGuiException(Util.translateFormatted(
                            "gui.error.incompatible_modifier",
                            getLocalizedName(),
                            TinkerModifiers.modLuck != null ? TinkerModifiers.modLuck.getLocalizedName() : "Luck"
                        ));
                    }
                }
                return true;
            }

            @Override
            public void updateNBT(NBTTagCompound root, NBTTagCompound modifierTag) { }
        });
    }

    @Override
    public boolean canApplyTogether(IToolMod other) {
        if (other != null && (SilkFortuneHarmony.LUCK_ID.equals(other.getIdentifier())
                || SilkFortuneHarmony.SQUEAKY_ID.equals(other.getIdentifier()))) {
            return true;
        }
        return super.canApplyTogether(other);
    }

    @Override
    public boolean canApplyTogether(Enchantment ench) {
        if (ench == Enchantments.FORTUNE || ench == Enchantments.LOOTING) {
            return true;
        }
        return super.canApplyTogether(ench);
    }

    @Override
    public void applyEffect(NBTTagCompound root, NBTTagCompound modifierTag) {
        super.applyEffect(root, modifierTag);
        if (SilkFortuneHarmony.hasModifier(root)) {
            SilkFortuneHarmony.syncEnchantments(root);
        }
    }
}
