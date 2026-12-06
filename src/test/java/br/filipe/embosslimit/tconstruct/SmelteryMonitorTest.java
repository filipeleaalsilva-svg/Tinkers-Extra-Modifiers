package br.filipe.embosslimit.tconstruct;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import org.junit.Test;
import slimeknights.tconstruct.library.smeltery.AlloyRecipe;
import static org.junit.Assert.*;

public class SmelteryMonitorTest {
    @Test
    public void monitorSurvivesBothIndicatorTransitionsUntilReplaced() {
        Bootstrap.register();
        IBlockState off = new BlockSearedMonitorController().getDefaultState();
        IBlockState on = off.withProperty(BlockSearedMonitorController.ACTIVE, true);
        TileSearedMonitorController tile = new TileSearedMonitorController();
        assertFalse(tile.shouldRefresh(null, BlockPos.ORIGIN, off, on));
        assertFalse(tile.shouldRefresh(null, BlockPos.ORIGIN, on, off));
        assertTrue(tile.shouldRefresh(null, BlockPos.ORIGIN, on, Blocks.AIR.getDefaultState()));
    }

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

    @Test
    public void testTankSummaryAndPurgeableRemainder() {
        assertEquals(0, SmelteryFluidFormatter.computeFillPercent(500, 0));
        assertEquals(50, SmelteryFluidFormatter.computeFillPercent(5000, 10000));
        assertEquals("50% (5.0/10.0B)", SmelteryFluidFormatter.formatTankSummary(5000, 10000));

        Fluid water = FluidRegistry.WATER;
        // Bucket fluids (water/lava) do not have "broken remainders"
        FluidStack waterStack = new FluidStack(water, 500);
        assertEquals(0, SmelteryFluidFormatter.computePurgeableRemainder(waterStack));
        assertFalse(SmelteryFluidFormatter.analyze(500, SmelteryFluidFormatter.UnitKind.BUCKET).hasBrokenRemainder());

        // Metal remainder (144 + 16 + 11 = 171 mB) -> 11 mB purgeable
        SmelteryFluidFormatter.Breakdown metal =
            SmelteryFluidFormatter.analyze(171, SmelteryFluidFormatter.UnitKind.METAL);
        assertTrue(metal.hasBrokenRemainder());
        assertEquals(11, metal.remainderMb);
    }

    @Test
    public void testPurgeFluidRemainderAndCancelBatch() {
        // Test purgeFluidRemainder directly on a ControlledSmelteryTank without world/parent
        Fluid metalFluid = new Fluid("molten_test_metal", new net.minecraft.util.ResourceLocation("tconstruct:blocks/fluids/molten_metal"),
            new net.minecraft.util.ResourceLocation("tconstruct:blocks/fluids/molten_metal_flow"));
        FluidRegistry.registerFluid(metalFluid);

        ControlledSmelteryTank tank = new ControlledSmelteryTank(null, null);
        tank.setCapacity(10000);
        tank.getGuardedFluids().add(new FluidStack(metalFluid, 144 + 16 + 11)); // 171 mB

        int purged = TileSearedMonitorController.purgeFluidRemainder(tank, metalFluid.getName());
        assertEquals(11, purged);
        assertEquals(160, tank.getFluidAmount());

        // Calling again when no remainder exists returns 0
        assertEquals(0, TileSearedMonitorController.purgeFluidRemainder(tank, metalFluid.getName()));
        assertEquals(160, tank.getFluidAmount());

        // Test cancelBatchPour resets pendingCasts
        TileSearedMonitorController tile = new TileSearedMonitorController();
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setInteger("PendingCasts", 4);
        tile.readCustomNBT(nbt);
        assertEquals(4, tile.getPendingCasts());
        tile.cancelBatchPour();
        assertEquals(0, tile.getPendingCasts());
    }

    @Test
    public void testStationRoutesNbtRoundtripAndTankLookup() {
        TileSearedMonitorController tile = new TileSearedMonitorController();
        BlockPos tablePos = new BlockPos(10, 64, -5);
        BlockPos basinPos = new BlockPos(12, 64, -5);

        tile.setStationRoute(tablePos, "iron");
        tile.setStationRoute(basinPos, "gold");
        assertEquals("iron", tile.getStationRoute(tablePos));
        assertEquals("gold", tile.getStationRoute(basinPos));

        tile.setStationRoute(basinPos, "");
        assertNull(tile.getStationRoute(basinPos));

        NBTTagCompound tag = tile.writeCustomNBT(new NBTTagCompound());
        TileSearedMonitorController restored = new TileSearedMonitorController();
        restored.readCustomNBT(tag);

        assertEquals("iron", restored.getStationRoute(tablePos));
        assertNull(restored.getStationRoute(basinPos));

        ControlledSmelteryTank tank = new ControlledSmelteryTank(null, null);
        tank.setCapacity(10000);
        tank.getGuardedFluids().add(new FluidStack(FluidRegistry.WATER, 500));
        tank.getGuardedFluids().add(new FluidStack(FluidRegistry.LAVA, 300));
        FluidStack found = SmelteryCastCoordinator.findFluidInTank(tank, FluidRegistry.LAVA.getName());
        assertNotNull(found);
        assertEquals(300, found.amount);
        assertNull(SmelteryCastCoordinator.findFluidInTank(tank, "nonexistent_fluid"));

        String packed = ToggleTillingMessage.SmelteryMonitorActionMessage.encodeStationRoute(tablePos, "iron");
        assertTrue(packed.endsWith("|iron"));
    }
}
