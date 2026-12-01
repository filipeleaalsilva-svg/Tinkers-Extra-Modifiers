package br.filipe.embosslimit.tconstruct;

import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.junit.BeforeClass;
import org.junit.Test;
import slimeknights.tconstruct.library.events.TinkerToolEvent;
import slimeknights.tconstruct.library.materials.Material;
import slimeknights.tconstruct.library.tools.IAoeTool;
import slimeknights.tconstruct.library.tools.ToolCore;
import slimeknights.tconstruct.library.utils.TagUtil;
import static org.junit.Assert.*;

public class GearModifiersTest {
    private static final class StubAoeTool extends ToolCore implements IAoeTool {
        @Override
        public float damagePotential() {
            return 1.0F;
        }

        @Override
        public double attackSpeed() {
            return 1.0D;
        }

        @Override
        public NBTTagCompound buildTag(List<Material> materials) {
            return new NBTTagCompound();
        }

        @Override
        public ImmutableList<BlockPos> getAOEBlocks(ItemStack stack, World world, EntityPlayer player, BlockPos origin) {
            return ImmutableList.of();
        }

        @Override
        public boolean isAoeHarvestTool() {
            return true;
        }
    }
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

        // Verify ExtraBlockBreak expansion on 1x1 tool (1x1 -> 3x3) and 3x3 tool (3x3 -> 5x5)
        StubAoeTool stubTool = new StubAoeTool();
        ItemStack pickStack = new ItemStack(stubTool);
        pickStack.setTagCompound(tier2.copy());
        TinkerToolEvent.ExtraBlockBreak pickEvent = new TinkerToolEvent.ExtraBlockBreak(
            pickStack, null, Blocks.STONE.getDefaultState());
        pickEvent.width = 1;
        pickEvent.height = 1;
        pickEvent.depth = 1;
        ExcavationGear.onExtraBlockBreak(pickEvent);
        assertEquals(3, pickEvent.width);
        assertEquals(3, pickEvent.height);

        ItemStack hammerStack = new ItemStack(stubTool);
        hammerStack.setTagCompound(tier2.copy());
        TinkerToolEvent.ExtraBlockBreak hammerEvent = new TinkerToolEvent.ExtraBlockBreak(
            hammerStack, null, Blocks.STONE.getDefaultState());
        hammerEvent.width = 3;
        hammerEvent.height = 3;
        hammerEvent.depth = 1;
        ExcavationGear.onExtraBlockBreak(hammerEvent);
        assertEquals(5, hammerEvent.width);
        assertEquals(5, hammerEvent.height);

        // Tier I (LINE mode) expands width only: 1x1 -> 3x1
        ItemStack lineStack = new ItemStack(stubTool);
        lineStack.setTagCompound(tier1.copy());
        TinkerToolEvent.ExtraBlockBreak lineEvent = new TinkerToolEvent.ExtraBlockBreak(
            lineStack, null, Blocks.STONE.getDefaultState());
        lineEvent.width = 1;
        lineEvent.height = 1;
        lineEvent.depth = 1;
        ExcavationGear.onExtraBlockBreak(lineEvent);
        assertEquals(3, lineEvent.width);
        assertEquals(1, lineEvent.height);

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
