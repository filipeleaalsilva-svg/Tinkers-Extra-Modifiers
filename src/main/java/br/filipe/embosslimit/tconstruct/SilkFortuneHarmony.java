package br.filipe.embosslimit.tconstruct;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import slimeknights.tconstruct.library.tools.ToolCore;
import slimeknights.tconstruct.library.utils.TagUtil;
import slimeknights.tconstruct.library.utils.TinkerUtil;
import slimeknights.tconstruct.tools.TinkerModifiers;

public final class SilkFortuneHarmony {
    public static final String MODIFIER_ID = "silk_fortune_harmony";
    public static final String MODE_TAG = "embosslimit_silk_fortune_mode";
    public static final String LUCK_ID = "luck";
    public static final String SILKTOUCH_ID = "silktouch";
    public static final String SQUEAKY_ID = "squeaky";

    public static final int MODE_FORTUNE = 0;
    public static final int MODE_SILK_TOUCH = 1;

    private SilkFortuneHarmony() { }

    public static boolean isEligibleTool(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ToolCore;
    }

    public static boolean hasModifier(NBTTagCompound root) {
        return root != null && TinkerUtil.hasModifier(root, MODIFIER_ID);
    }

    public static boolean hasFortune(NBTTagCompound root) {
        return root != null && TinkerUtil.hasModifier(root, LUCK_ID);
    }

    public static boolean hasSilkTouch(NBTTagCompound root) {
        return root != null && (TinkerUtil.hasModifier(root, SILKTOUCH_ID)
                || TinkerUtil.hasTrait(root, SQUEAKY_ID)
                || TinkerUtil.hasModifier(root, SQUEAKY_ID));
    }

    public static int getMode(NBTTagCompound root) {
        if (root == null) return MODE_FORTUNE;
        return root.getInteger(MODE_TAG);
    }

    public static int getLuckLevel(NBTTagCompound root) {
        if (root == null || !hasFortune(root)) return 0;
        NBTTagCompound modTag = TinkerUtil.getModifierTag(root, LUCK_ID);
        if (modTag.isEmpty()) return 1;
        if (TinkerModifiers.modLuck != null) {
            int lvl = TinkerModifiers.modLuck.getLuckLevel(modTag);
            if (lvl > 0) return lvl;
        }
        slimeknights.tconstruct.library.modifiers.ModifierNBT.IntegerNBT data =
            slimeknights.tconstruct.library.modifiers.ModifierNBT.readInteger(modTag);
        if (data.level > 0) return data.level;
        return 1;
    }

    public static int toggleMode(NBTTagCompound root) {
        if (!hasModifier(root)) return MODE_FORTUNE;
        int next = getMode(root) == MODE_FORTUNE ? MODE_SILK_TOUCH : MODE_FORTUNE;
        root.setInteger(MODE_TAG, next);
        syncEnchantments(root);
        return next;
    }

    public static void setMode(NBTTagCompound root, int mode) {
        if (root == null) return;
        root.setInteger(MODE_TAG, mode);
        syncEnchantments(root);
    }

    public static void syncEnchantments(NBTTagCompound root) {
        if (root == null || !hasModifier(root)) return;
        boolean hasLuck = hasFortune(root);
        boolean hasSilk = hasSilkTouch(root);

        // If tool only has one of them, keep that one active
        if (!hasLuck && hasSilk) {
            removeEnchantment(root, Enchantments.FORTUNE);
            setEnchantmentLevel(root, Enchantments.SILK_TOUCH, 1);
            root.setInteger(MODE_TAG, MODE_SILK_TOUCH);
            return;
        }
        if (hasLuck && !hasSilk) {
            removeEnchantment(root, Enchantments.SILK_TOUCH);
            int luckLevel = getLuckLevel(root);
            if (luckLevel > 0) {
                setEnchantmentLevel(root, Enchantments.FORTUNE, luckLevel);
            }
            root.setInteger(MODE_TAG, MODE_FORTUNE);
            return;
        }

        // Tool has both! Check mode:
        int mode = getMode(root);
        if (mode == MODE_SILK_TOUCH) {
            removeEnchantment(root, Enchantments.FORTUNE);
            setEnchantmentLevel(root, Enchantments.SILK_TOUCH, 1);
        } else {
            removeEnchantment(root, Enchantments.SILK_TOUCH);
            int luckLevel = getLuckLevel(root);
            if (luckLevel > 0) {
                setEnchantmentLevel(root, Enchantments.FORTUNE, luckLevel);
            }
        }
    }

    public static void removeEnchantment(NBTTagCompound root, Enchantment ench) {
        if (root == null || ench == null) return;
        NBTTagList enchList = root.getTagList("ench", 10);
        short targetId = (short) Enchantment.getEnchantmentID(ench);
        for (int i = 0; i < enchList.tagCount(); i++) {
            NBTTagCompound tag = enchList.getCompoundTagAt(i);
            if (tag.getShort("id") == targetId) {
                enchList.removeTag(i);
                i--;
            }
        }
        if (enchList.isEmpty()) {
            root.removeTag("ench");
        } else {
            root.setTag("ench", enchList);
        }
    }

    public static void setEnchantmentLevel(NBTTagCompound root, Enchantment ench, int level) {
        if (root == null || ench == null) return;
        if (level <= 0) {
            removeEnchantment(root, ench);
            return;
        }
        NBTTagList enchList = root.getTagList("ench", 10);
        short targetId = (short) Enchantment.getEnchantmentID(ench);
        boolean found = false;
        for (int i = 0; i < enchList.tagCount(); i++) {
            NBTTagCompound tag = enchList.getCompoundTagAt(i);
            if (tag.getShort("id") == targetId) {
                tag.setShort("lvl", (short) level);
                found = true;
                break;
            }
        }
        if (!found) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setShort("id", targetId);
            tag.setShort("lvl", (short) level);
            enchList.appendTag(tag);
        }
        root.setTag("ench", enchList);
    }

    public static ItemStack findHarmonyTool(EntityPlayer player) {
        if (player == null) return ItemStack.EMPTY;
        ItemStack main = player.getHeldItemMainhand();
        if (isEligibleTool(main) && hasModifier(TagUtil.getTagSafe(main))) return main;
        ItemStack off = player.getHeldItemOffhand();
        if (isEligibleTool(off) && hasModifier(TagUtil.getTagSafe(off))) return off;
        return ItemStack.EMPTY;
    }
}
