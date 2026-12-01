package br.filipe.embosslimit.tconstruct;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import slimeknights.tconstruct.library.tools.ToolCore;
import slimeknights.tconstruct.library.utils.TinkerUtil;

public final class EmbossmentCapacity {
    public static final String TIER_1 = "embossment_expander_1";
    public static final String TIER_2 = "embossment_expander_2";

    private EmbossmentCapacity() { }

    public static boolean isEligible(ItemStack stack) {
        // ArmorCore has a separate armor hierarchy, not ToolCore.
        return !stack.isEmpty() && stack.getItem() instanceof ToolCore;
    }

    public static int capacity(NBTTagCompound root) {
        if (!hasModifier(root, TIER_1)) return 1;
        return hasModifier(root, TIER_2) ? 3 : 2;
    }

    public static boolean hasModifier(NBTTagCompound root, String identifier) {
        return root != null && TinkerUtil.hasModifier(root, identifier);
    }

    public static int count(NBTTagCompound root) {
        if (root == null) return 0;
        int result = 0;
        NBTTagList modifiers = root.getTagList("Modifiers", 10);
        for (int i = 0; i < modifiers.tagCount(); i++) {
            if (modifiers.getCompoundTagAt(i).getString("identifier").startsWith("extratrait")) result++;
        }
        return result;
    }
}
