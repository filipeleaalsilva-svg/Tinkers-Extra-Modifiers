package br.filipe.embosslimit.tconstruct;

import net.minecraft.init.Bootstrap;
import net.minecraft.init.Enchantments;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import org.junit.BeforeClass;
import org.junit.Test;
import slimeknights.tconstruct.library.utils.TagUtil;

import static org.junit.Assert.*;

public class SilkFortuneHarmonyTest {
    @BeforeClass
    public static void setUp() {
        Bootstrap.register();
    }

    private NBTTagCompound tool(String... identifiers) {
        NBTTagCompound root = new NBTTagCompound();
        NBTTagList base = new NBTTagList();
        NBTTagList mods = new NBTTagList();
        for (String id : identifiers) {
            base.appendTag(new NBTTagString(id));
            NBTTagCompound modTag = new NBTTagCompound();
            modTag.setString("identifier", id);
            modTag.setInteger("level", 1);
            if (SilkFortuneHarmony.LUCK_ID.equals(id)) {
                modTag.setInteger("current", 360);
                modTag.setInteger("max", 360);
                modTag.setInteger("level", 3);
            }
            mods.appendTag(modTag);
        }
        NBTTagCompound tinkerData = new NBTTagCompound();
        tinkerData.setTag("Modifiers", base);
        tinkerData.setInteger("UsedModifiers", identifiers.length);
        root.setTag("TinkerData", tinkerData);
        root.setTag("Modifiers", mods);
        NBTTagCompound stats = new NBTTagCompound();
        stats.setInteger("FreeModifiers", 0);
        root.setTag("Stats", stats);
        return root;
    }

    private short getEnchLevel(NBTTagCompound root, net.minecraft.enchantment.Enchantment ench) {
        if (root == null || !root.hasKey("ench")) return 0;
        NBTTagList list = root.getTagList("ench", 10);
        short targetId = (short) net.minecraft.enchantment.Enchantment.getEnchantmentID(ench);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            if (tag.getShort("id") == targetId) {
                return tag.getShort("lvl");
            }
        }
        return 0;
    }

    @Test
    public void startsInFortuneModeAndTogglesCleanly() {
        assertFalse(SilkFortuneHarmony.hasModifier(null));
        assertEquals(SilkFortuneHarmony.MODE_FORTUNE, SilkFortuneHarmony.getMode(null));

        NBTTagCompound plain = tool("diamond");
        assertFalse(SilkFortuneHarmony.hasModifier(plain));
        assertEquals(SilkFortuneHarmony.MODE_FORTUNE, SilkFortuneHarmony.getMode(plain));
        assertEquals(SilkFortuneHarmony.MODE_FORTUNE, SilkFortuneHarmony.toggleMode(plain));

        NBTTagCompound harmonized = tool(SilkFortuneHarmony.MODIFIER_ID, SilkFortuneHarmony.LUCK_ID, SilkFortuneHarmony.SILKTOUCH_ID);
        assertTrue(SilkFortuneHarmony.hasModifier(harmonized));
        assertEquals(SilkFortuneHarmony.MODE_FORTUNE, SilkFortuneHarmony.getMode(harmonized));

        // Toggle to Silk Touch
        assertEquals(SilkFortuneHarmony.MODE_SILK_TOUCH, SilkFortuneHarmony.toggleMode(harmonized));
        assertEquals(SilkFortuneHarmony.MODE_SILK_TOUCH, SilkFortuneHarmony.getMode(harmonized));

        // Toggle back to Fortune
        assertEquals(SilkFortuneHarmony.MODE_FORTUNE, SilkFortuneHarmony.toggleMode(harmonized));
        assertEquals(SilkFortuneHarmony.MODE_FORTUNE, SilkFortuneHarmony.getMode(harmonized));
    }

    @Test
    public void syncEnchantmentsCorrectlySwitchesBetweenSilkTouchAndFortune() {
        NBTTagCompound root = tool(SilkFortuneHarmony.MODIFIER_ID, SilkFortuneHarmony.LUCK_ID, SilkFortuneHarmony.SILKTOUCH_ID);

        // In Fortune mode, FORTUNE should be present and SILK_TOUCH absent
        SilkFortuneHarmony.setMode(root, SilkFortuneHarmony.MODE_FORTUNE);
        assertEquals(3, getEnchLevel(root, Enchantments.FORTUNE));
        assertEquals(0, getEnchLevel(root, Enchantments.SILK_TOUCH));

        // In Silk Touch mode, SILK_TOUCH should be present and FORTUNE absent
        SilkFortuneHarmony.setMode(root, SilkFortuneHarmony.MODE_SILK_TOUCH);
        assertEquals(0, getEnchLevel(root, Enchantments.FORTUNE));
        assertEquals(1, getEnchLevel(root, Enchantments.SILK_TOUCH));

        // Toggle back to Fortune mode
        SilkFortuneHarmony.toggleMode(root);
        assertEquals(SilkFortuneHarmony.MODE_FORTUNE, SilkFortuneHarmony.getMode(root));
        assertEquals(3, getEnchLevel(root, Enchantments.FORTUNE));
        assertEquals(0, getEnchLevel(root, Enchantments.SILK_TOUCH));
    }

    @Test
    public void singleEffectSyncMaintainsRespectiveEnchantment() {
        // Tool with only fortune
        NBTTagCompound fortuneOnly = tool(SilkFortuneHarmony.MODIFIER_ID, SilkFortuneHarmony.LUCK_ID);
        SilkFortuneHarmony.syncEnchantments(fortuneOnly);
        assertEquals(SilkFortuneHarmony.MODE_FORTUNE, SilkFortuneHarmony.getMode(fortuneOnly));
        assertEquals(3, getEnchLevel(fortuneOnly, Enchantments.FORTUNE));
        assertEquals(0, getEnchLevel(fortuneOnly, Enchantments.SILK_TOUCH));

        // Tool with only silktouch
        NBTTagCompound silkOnly = tool(SilkFortuneHarmony.MODIFIER_ID, SilkFortuneHarmony.SILKTOUCH_ID);
        SilkFortuneHarmony.syncEnchantments(silkOnly);
        assertEquals(SilkFortuneHarmony.MODE_SILK_TOUCH, SilkFortuneHarmony.getMode(silkOnly));
        assertEquals(0, getEnchLevel(silkOnly, Enchantments.FORTUNE));
        assertEquals(1, getEnchLevel(silkOnly, Enchantments.SILK_TOUCH));
    }

    @Test
    public void modifierRemovalBenchCleansUpProperly() {
        NBTTagCompound root = tool(SilkFortuneHarmony.MODIFIER_ID, SilkFortuneHarmony.LUCK_ID);
        assertTrue(ModifierRemovalLogic.removeModifierFromTag(root, SilkFortuneHarmony.MODIFIER_ID, 1));
        assertFalse(SilkFortuneHarmony.hasModifier(root));
        assertEquals(1, TagUtil.getBaseModifiersUsed(root));
        assertEquals(1, TagUtil.getToolTag(root).getInteger("FreeModifiers"));
    }

    @Test
    public void harmonyModifiersAllowMutualCompatibility() {
        HarmonySilktouch silk = new HarmonySilktouch();
        HarmonyLuck luck = new HarmonyLuck();
        HarmonySqueaky squeaky = new HarmonySqueaky();

        assertTrue(silk.canApplyTogether(luck));
        assertTrue(silk.canApplyTogether(Enchantments.FORTUNE));
        assertTrue(silk.canApplyTogether(Enchantments.LOOTING));
        assertTrue(luck.canApplyTogether(Enchantments.SILK_TOUCH));
        assertTrue(squeaky.canApplyTogether(luck));
        assertTrue(squeaky.canApplyTogether(Enchantments.FORTUNE));
        assertTrue(squeaky.canApplyTogether(Enchantments.LOOTING));
    }

    @Test
    public void squeakyInTraitsTagWorksWithHarmony() {
        NBTTagCompound root = tool(SilkFortuneHarmony.MODIFIER_ID, SilkFortuneHarmony.LUCK_ID);
        NBTTagList traits = new NBTTagList();
        traits.appendTag(new NBTTagString(SilkFortuneHarmony.SQUEAKY_ID));
        root.setTag("Traits", traits);

        assertTrue(SilkFortuneHarmony.hasSilkTouch(root));

        HarmonySqueaky squeaky = new HarmonySqueaky();
        SilkFortuneHarmony.setMode(root, SilkFortuneHarmony.MODE_FORTUNE);
        squeaky.applyEffect(root, new NBTTagCompound());
        assertEquals(3, getEnchLevel(root, Enchantments.FORTUNE));
        assertEquals(0, getEnchLevel(root, Enchantments.SILK_TOUCH));

        SilkFortuneHarmony.setMode(root, SilkFortuneHarmony.MODE_SILK_TOUCH);
        squeaky.applyEffect(root, new NBTTagCompound());
        assertEquals(1, getEnchLevel(root, Enchantments.SILK_TOUCH));
        assertEquals(0, getEnchLevel(root, Enchantments.FORTUNE));
    }
}
