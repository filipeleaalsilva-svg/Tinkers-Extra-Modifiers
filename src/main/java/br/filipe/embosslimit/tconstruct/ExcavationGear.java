package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.EmbossLimitMod;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import slimeknights.tconstruct.library.events.TinkerToolEvent;
import slimeknights.tconstruct.library.tools.IAoeTool;
import slimeknights.tconstruct.library.tools.ToolCore;
import slimeknights.tconstruct.library.utils.TinkerUtil;
import slimeknights.tconstruct.library.utils.ToolHelper;

@Mod.EventBusSubscriber(modid = EmbossLimitMod.MOD_ID)
public final class ExcavationGear {
    public static final String TIER_1_ID = "excavation_gear_1";
    public static final String TIER_2_ID = "excavation_gear_2";
    public static final String MODE_TAG = "embosslimit_excavation_mode";

    public static final int MODE_OFF = 0;
    public static final int MODE_LINE = 1;
    public static final int MODE_AREA = 2;

    private ExcavationGear() { }

    public static boolean isEligibleTool(ItemStack stack) {
        return !stack.isEmpty()
            && stack.getItem() instanceof ToolCore
            && stack.getItem() instanceof IAoeTool
            && ((IAoeTool) stack.getItem()).isAoeHarvestTool();
    }

    public static boolean hasTier1(NBTTagCompound root) {
        return root != null && TinkerUtil.hasModifier(root, TIER_1_ID);
    }

    public static boolean hasTier2(NBTTagCompound root) {
        return root != null && TinkerUtil.hasModifier(root, TIER_2_ID);
    }

    public static int getMaxTier(NBTTagCompound root) {
        if (!hasTier1(root)) {
            return 0;
        }
        return hasTier2(root) ? MODE_AREA : MODE_LINE;
    }

    public static int getActiveMode(NBTTagCompound root) {
        int max = getMaxTier(root);
        if (max == 0 || root == null) {
            return MODE_OFF;
        }
        int mode = root.getInteger(MODE_TAG);
        if (mode < MODE_OFF) return MODE_OFF;
        if (mode > max) return max;
        return mode;
    }

    public static int cycleMode(NBTTagCompound root) {
        int max = getMaxTier(root);
        if (max == 0 || root == null) {
            return MODE_OFF;
        }
        int current = getActiveMode(root);
        int next = (current + 1) % (max + 1);
        root.setInteger(MODE_TAG, next);
        return next;
    }

    public static int getWidthBonus(NBTTagCompound root) {
        return getActiveMode(root) >= MODE_LINE ? 2 : 0;
    }

    public static int getHeightBonus(NBTTagCompound root) {
        return getActiveMode(root) >= MODE_AREA ? 2 : 0;
    }

    public static ItemStack findExcavationTool(EntityPlayer player) {
        if (player == null) return ItemStack.EMPTY;
        ItemStack main = player.getHeldItemMainhand();
        if (isEligibleTool(main) && getMaxTier(main.getTagCompound()) > 0) {
            return main;
        }
        ItemStack off = player.getHeldItemOffhand();
        if (isEligibleTool(off) && getMaxTier(off.getTagCompound()) > 0) {
            return off;
        }
        return ItemStack.EMPTY;
    }

    public static void applyAreaBonus(TinkerToolEvent.ExtraBlockBreak event, NBTTagCompound root) {
        if (event == null || root == null) {
            return;
        }
        event.width += getWidthBonus(root);
        event.height += getHeightBonus(root);
    }

    @SubscribeEvent
    public static void onExtraBlockBreak(TinkerToolEvent.ExtraBlockBreak event) {
        if (event == null || event.itemStack == null
                || !isEligibleTool(event.itemStack)
                || ToolHelper.isBroken(event.itemStack)) {
            return;
        }
        applyAreaBonus(event, event.itemStack.getTagCompound());
    }
}
