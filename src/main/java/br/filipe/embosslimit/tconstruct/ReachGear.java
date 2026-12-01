package br.filipe.embosslimit.tconstruct;

import java.util.UUID;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import slimeknights.tconstruct.library.tools.ToolCore;
import slimeknights.tconstruct.library.utils.TinkerUtil;

public final class ReachGear {
    public static final String TIER_1_ID = "reach_gear_1";
    public static final String TIER_2_ID = "reach_gear_2";
    public static final UUID REACH_UUID = UUID.fromString("8d83f2e1-47b6-4c32-9b14-51a8927c4e01");
    public static final double TIER_1_BONUS = 2.0D;
    public static final double TIER_2_BONUS = 4.0D;

    private ReachGear() { }

    public static boolean isEligibleTool(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ToolCore;
    }

    public static boolean hasTier1(NBTTagCompound root) {
        return root != null && TinkerUtil.hasModifier(root, TIER_1_ID);
    }

    public static boolean hasTier2(NBTTagCompound root) {
        return root != null && TinkerUtil.hasModifier(root, TIER_2_ID);
    }

    public static int getTier(NBTTagCompound root) {
        if (!hasTier1(root)) {
            return 0;
        }
        return hasTier2(root) ? 2 : 1;
    }

    public static double getBonusReach(NBTTagCompound root) {
        int tier = getTier(root);
        if (tier >= 2) {
            return TIER_2_BONUS;
        }
        if (tier == 1) {
            return TIER_1_BONUS;
        }
        return 0.0D;
    }
}
