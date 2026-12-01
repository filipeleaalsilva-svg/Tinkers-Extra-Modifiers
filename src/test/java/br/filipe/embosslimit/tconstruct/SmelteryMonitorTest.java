package br.filipe.embosslimit.tconstruct;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import org.junit.Test;
import slimeknights.tconstruct.library.smeltery.AlloyRecipe;
import static org.junit.Assert.*;

public class SmelteryMonitorTest {
    @Test
    public void testFluidFormatterMetalGemAndRemainder() {
        SmelteryFluidFormatter.Breakdown metal =
            SmelteryFluidFormatter.analyze(1296 + 288 + 32 + 11, SmelteryFluidFormatter.UnitKind.METAL);
        assertEquals(1, metal.blocks);
        assertEquals(2, metal.ingotsOrGems);
        assertEquals(2, metal.nuggets);
        assertEquals(11, metal.remainderMb);
        assertTrue(metal.hasBrokenRemainder());
        assertEquals("1B 2I 2N +11mB", SmelteryFluidFormatter.formatCompact(metal));

        SmelteryFluidFormatter.Breakdown exact =
            SmelteryFluidFormatter.analyze(144 * 4, SmelteryFluidFormatter.UnitKind.METAL);
        assertFalse(exact.hasBrokenRemainder());
        assertEquals("4I", SmelteryFluidFormatter.formatCompact(exact));

        SmelteryFluidFormatter.Breakdown gem =
            SmelteryFluidFormatter.analyze(666 * 2 + 100, SmelteryFluidFormatter.UnitKind.GEM);
        assertEquals(0, gem.blocks);
        assertEquals(2, gem.ingotsOrGems);
        assertEquals(100, gem.remainderMb);
        assertTrue(gem.hasBrokenRemainder());
    }

    @Test
    public void testAlloyGuardBlocksAndSelectivelyAllows() {
        Fluid fIron = FluidRegistry.WATER;
        Fluid fNickel = FluidRegistry.LAVA;
        // Use distinct registered fluids from Forge FluidRegistry for pure unit testing
        AlloyRecipe raw = new AlloyRecipe(
            new FluidStack(fIron, 3),
            new FluidStack(fIron, 2),
            new FluidStack(fNickel, 1)
        ) {
            @Override
            public boolean isValid() {
                return true;
            }
        };
        GuardedAlloyRecipe guarded = new GuardedAlloyRecipe(raw);

        GuardedFluidList list = new GuardedFluidList();
        list.add(new FluidStack(fIron, 200));
        list.add(new FluidStack(fNickel, 100));

        // Guard OFF: matches normally
        list.setAlloyGuardActive(false);
        assertTrue(guarded.matches(list) > 0);

        // Guard ON: blocks all alloys
        list.setAlloyGuardActive(true);
        assertEquals(0, guarded.matches(list));

        // Selective allowance for this result fluid only
        list.allowResultOnce(fIron.getName(), 5);
        assertEquals(5, guarded.matches(list));
        // Allowance consumed after 5 steps
        assertEquals(0, guarded.matches(list));
    }

    @Test
    public void testCastReservationPreventsHalfPours() {
        // 288 mB in tank, 144 mB already reserved by an active faucet -> only 144 mB free
        assertTrue(SmelteryCastCoordinator.canStartCast(288, 144, 144));
        assertFalse(SmelteryCastCoordinator.canStartCast(288, 144, 288));
        assertFalse(SmelteryCastCoordinator.canStartCast(140, 0, 144));
        assertFalse(SmelteryCastCoordinator.canStartCast(144, 0, 0));
    }

    @Test
    public void testTileMonitorNbtRoundtripAndFilterCycle() {
        TileSearedMonitorController tile = new TileSearedMonitorController();
        assertTrue(tile.isAlloyGuardActive());
        assertEquals(SmelteryCastCoordinator.TargetFilter.BOTH, tile.getTargetFilter());

        tile.setPinnedFluidName("iron");
        tile.toggleAlloyGuard();
        tile.cycleTargetFilter();
        tile.toggleAutoPour();

        NBTTagCompound tag = tile.writeCustomNBT(new NBTTagCompound());
        TileSearedMonitorController restored = new TileSearedMonitorController();
        restored.readCustomNBT(tag);

        assertEquals("iron", restored.getPinnedFluidName());
        assertFalse(restored.isAlloyGuardActive());
        assertEquals(SmelteryCastCoordinator.TargetFilter.TABLES_ONLY, restored.getTargetFilter());
        assertTrue(restored.isAutoPour());
    }
}
