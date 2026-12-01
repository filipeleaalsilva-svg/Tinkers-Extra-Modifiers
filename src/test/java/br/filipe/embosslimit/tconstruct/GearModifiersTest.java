package br.filipe.embosslimit.tconstruct;

import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import org.junit.BeforeClass;
import org.junit.Test;
import slimeknights.tconstruct.library.events.TinkerToolEvent;
import slimeknights.tconstruct.library.utils.TagUtil;
import slimeknights.tconstruct.tools.harvest.TinkerHarvestTools;
import static org.junit.Assert.*;

public class GearModifiersTest {
    @BeforeClass
    public static void setUp() {
        Bootstrap.register();
    }
    private static NBTTagCompound withModifiers(String... ids) {
        NBTTagCompound root = new NBTTagCompound();
        NBTTagList baseMods = new NBTTagList();
        NBTTagList modTags = new NBTTagList();
        for (String id : ids) {
            baseMods.appendTag(new NBTTagString(id));
            NBTTagCompound mod = new NBTTagCompound();
            mod.setString("identifier", id);
            modTags.appendTag(mod);
        }
        TagUtil.setBaseModifiersTagList(root, baseMods);
        TagUtil.setModifiersTagList(root, modTags);
        return root;
    }

    @Test
    public void testReachGearTiersAndSlotCost() {
        assertEquals(0, ReachGear.getTier(null));
        assertEquals(0.0D, ReachGear.getBonusReach(null), 0.0001D);

        NBTTagCompound onlyTier2 = withModifiers(ReachGear.TIER_2_ID);
        assertEquals(0, ReachGear.getTier(onlyTier2));
        assertEquals(0.0D, ReachGear.getBonusReach(onlyTier2), 0.0001D);

        NBTTagCompound tier1 = withModifiers(ReachGear.TIER_1_ID);
        assertEquals(1, ReachGear.getTier(tier1));
        assertEquals(2.0D, ReachGear.getBonusReach(tier1), 0.0001D);

        NBTTagCompound both = withModifiers(ReachGear.TIER_1_ID, ReachGear.TIER_2_ID);
        assertEquals(2, ReachGear.getTier(both));
        assertEquals(4.0D, ReachGear.getBonusReach(both), 0.0001D);

        // Verify ModifierTrait does not double-charge freeModifier when instantiated
        ModReachGearTier1 mod1 = new ModReachGearTier1();
        assertEquals(1, ModifierRemovalLogic.getModifierSlotCost(mod1.getIdentifier(), tier1));
    }

    @Test
    public void testExcavationGearCycleAndExtraBlockBreak() {
        NBTTagCompound tier1 = withModifiers(ExcavationGear.TIER_1_ID);
        tier1.setInteger(ExcavationGear.MODE_TAG, ExcavationGear.MODE_LINE);
        assertEquals(1, ExcavationGear.getMaxTier(tier1));
        assertEquals(ExcavationGear.MODE_LINE, ExcavationGear.getActiveMode(tier1));
        assertEquals(2, ExcavationGear.getWidthBonus(tier1));
        assertEquals(0, ExcavationGear.getHeightBonus(tier1));

        // Cycle Tier I: LINE -> OFF -> LINE
        assertEquals(ExcavationGear.MODE_OFF, ExcavationGear.cycleMode(tier1));
        assertEquals(0, ExcavationGear.getWidthBonus(tier1));
        assertEquals(ExcavationGear.MODE_LINE, ExcavationGear.cycleMode(tier1));
        assertEquals(2, ExcavationGear.getWidthBonus(tier1));

        // Tier II: LINE -> AREA -> OFF -> LINE
        NBTTagCompound tier2 = withModifiers(ExcavationGear.TIER_1_ID, ExcavationGear.TIER_2_ID);
        tier2.setInteger(ExcavationGear.MODE_TAG, ExcavationGear.MODE_AREA);
        assertEquals(2, ExcavationGear.getMaxTier(tier2));
        assertEquals(2, ExcavationGear.getWidthBonus(tier2));
        assertEquals(2, ExcavationGear.getHeightBonus(tier2));
        assertEquals(ExcavationGear.MODE_OFF, ExcavationGear.cycleMode(tier2));
        assertEquals(ExcavationGear.MODE_LINE, ExcavationGear.cycleMode(tier2));
        assertEquals(ExcavationGear.MODE_AREA, ExcavationGear.cycleMode(tier2));

        // Verify ExtraBlockBreak expansion on Pickaxe (1x1 -> 3x3) and Hammer (3x3 -> 5x5)
        if (TinkerHarvestTools.pickaxe != null) {
            ItemStack pick = new ItemStack(TinkerHarvestTools.pickaxe);
            pick.setTagCompound(tier2.copy());
            TinkerToolEvent.ExtraBlockBreak ev = new TinkerToolEvent.ExtraBlockBreak(
                pick, null, Blocks.STONE.getDefaultState());
            ev.width = 1;
            ev.height = 1;
            ev.depth = 1;
            ExcavationGear.onExtraBlockBreak(ev);
            assertEquals(3, ev.width);
            assertEquals(3, ev.height);
        }
        if (TinkerHarvestTools.hammer != null) {
            ItemStack hammer = new ItemStack(TinkerHarvestTools.hammer);
            hammer.setTagCompound(tier2.copy());
            TinkerToolEvent.ExtraBlockBreak ev = new TinkerToolEvent.ExtraBlockBreak(
                hammer, null, Blocks.STONE.getDefaultState());
            ev.width = 3;
            ev.height = 3;
            ev.depth = 1;
            ExcavationGear.onExtraBlockBreak(ev);
            assertEquals(5, ev.width);
            assertEquals(5, ev.height);
        }

        // Removing Tier II clamps MODE_AREA down to MODE_LINE
        NBTTagCompound removalTag = withModifiers(ExcavationGear.TIER_1_ID, ExcavationGear.TIER_2_ID);
        removalTag.setInteger(ExcavationGear.MODE_TAG, ExcavationGear.MODE_AREA);
        assertTrue(ModifierRemovalLogic.removeModifierFromTag(removalTag, ExcavationGear.TIER_2_ID, 1));
        assertEquals(ExcavationGear.MODE_LINE, removalTag.getInteger(ExcavationGear.MODE_TAG));

        // Removing Tier I cleans MODE_TAG completely
        assertTrue(ModifierRemovalLogic.removeModifierFromTag(removalTag, ExcavationGear.TIER_1_ID, 1));
        assertFalse(removalTag.hasKey(ExcavationGear.MODE_TAG));
    }
}
