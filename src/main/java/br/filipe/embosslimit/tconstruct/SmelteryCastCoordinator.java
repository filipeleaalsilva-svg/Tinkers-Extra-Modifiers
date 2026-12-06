package br.filipe.embosslimit.tconstruct;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import slimeknights.tconstruct.library.smeltery.SmelteryTank;
import slimeknights.tconstruct.smeltery.tileentity.TileCasting;
import slimeknights.tconstruct.smeltery.tileentity.TileCastingBasin;
import slimeknights.tconstruct.smeltery.tileentity.TileCastingTable;
import slimeknights.tconstruct.smeltery.tileentity.TileDrain;
import slimeknights.tconstruct.smeltery.tileentity.TileFaucet;
import slimeknights.tconstruct.smeltery.tileentity.TileSmeltery;

/**
 * Discovers drains, faucets, and casting stations connected to a {@link TileSmeltery}
 * and dispatches whole-cast pours with in-flight fluid reservation so multiple
 * faucets never starve each other or leave partially filled casts.
 */
public final class SmelteryCastCoordinator {
    public enum TargetFilter {
        BOTH(0),
        TABLES_ONLY(1),
        BASINS_ONLY(2);

        public final int id;

        TargetFilter(int id) {
            this.id = id;
        }

        public TargetFilter next() {
            switch (this) {
                case BOTH: return TABLES_ONLY;
                case TABLES_ONLY: return BASINS_ONLY;
                default: return BOTH;
            }
        }

        public static TargetFilter fromId(int id) {
            for (TargetFilter f : values()) {
                if (f.id == id) return f;
            }
            return BOTH;
        }

        public boolean matches(TileCasting casting) {
            if (this == TABLES_ONLY) return casting instanceof TileCastingTable;
            if (this == BASINS_ONLY) return casting instanceof TileCastingBasin;
            return true;
        }
    }

    public static final class Station {
        public final TileFaucet faucet;
        public final TileCasting casting;

        public Station(TileFaucet faucet, TileCasting casting) {
            this.faucet = faucet;
            this.casting = casting;
        }
    }

    public static final class StationSummary {
        public final int totalTables;
        public final int totalBasins;
        public final int readyTables;
        public final int readyBasins;

        public StationSummary(int totalTables, int totalBasins, int readyTables, int readyBasins) {
            this.totalTables = totalTables;
            this.totalBasins = totalBasins;
            this.readyTables = readyTables;
            this.readyBasins = readyBasins;
        }
    }

    private SmelteryCastCoordinator() { }

    /**
     * Pure calculation helper: checks whether a casting station requiring {@code neededMb}
     * can be started given {@code availableMb} in the tank and {@code reservedMb} already
     * committed to in-flight faucets.
     */
    public static boolean canStartCast(int availableMb, int reservedMb, int neededMb) {
        return neededMb > 0 && (availableMb - reservedMb) >= neededMb;
    }

    public static List<Station> findStations(World world, TileSmeltery smeltery) {
        if (world == null || smeltery == null || !smeltery.isActive()) {
            return Collections.emptyList();
        }
        BlockPos min = smeltery.getMinPos();
        BlockPos max = smeltery.getMaxPos();
        BlockPos masterPos = smeltery.getPos();
        if (min == null || max == null || masterPos == null) {
            return Collections.emptyList();
        }

        // Smeltery walls sit 1 block outside minPos..maxPos on X/Z, and from minPos.y - 1 up to maxPos.y.
        int x0 = min.getX() - 1;
        int x1 = max.getX() + 1;
        int y0 = Math.max(0, min.getY() - 1);
        int y1 = Math.min(255, max.getY());
        int z0 = min.getZ() - 1;
        int z1 = max.getZ() + 1;

        List<Station> stations = new ArrayList<>();
        Set<BlockPos> seenFaucets = new HashSet<>();

        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    if (x > x0 && x < x1 && z > z0 && z < z1) {
                        continue; // Skip interior air/liquid cavity
                    }
                    BlockPos pos = new BlockPos(x, y, z);
                    TileEntity te = world.getTileEntity(pos);
                    if (!(te instanceof TileDrain)) continue;
                    TileDrain drain = (TileDrain) te;
                    if (!masterPos.equals(drain.getMasterPosition())) continue;

                    for (EnumFacing face : EnumFacing.HORIZONTALS) {
                        BlockPos faucetPos = pos.offset(face);
                        if (!seenFaucets.add(faucetPos)) continue;
                        TileEntity fTe = world.getTileEntity(faucetPos);
                        if (!(fTe instanceof TileFaucet)) continue;
                        TileFaucet faucet = (TileFaucet) fTe;

                        TileEntity cTe = world.getTileEntity(faucetPos.down());
                        if (cTe instanceof TileCasting) {
                            stations.add(new Station(faucet, (TileCasting) cTe));
                        }
                    }
                }
            }
        }
        return stations;
    }

    public static int computeInFlightMb(List<Station> stations, FluidStack targetFluid) {
        if (targetFluid == null || targetFluid.getFluid() == null) {
            return 0;
        }
        int reserved = 0;
        for (Station station : stations) {
            TileFaucet faucet = station.faucet;
            if (!faucet.isPouring || faucet.drained == null) continue;
            if (!targetFluid.isFluidEqual(faucet.drained)) continue;
            int remaining = station.casting.tank.getCapacity() - station.casting.tank.getFluidAmount();
            if (remaining > 0) {
                reserved += remaining;
            } else {
                reserved += faucet.drained.amount;
            }
        }
        return reserved;
    }

    public static int computeNeededMb(TileCasting casting, FluidStack activeFluid) {
        if (casting == null || activeFluid == null || activeFluid.getFluid() == null) {
            return 0;
        }
        int currentInCasting = casting.tank.getFluidAmount();
        if (currentInCasting > 0) {
            FluidStack existing = casting.tank.getFluid();
            if (existing == null || !activeFluid.isFluidEqual(existing)) {
                return 0;
            }
            int cap = casting.tank.getCapacity();
            return cap > currentInCasting ? (cap - currentInCasting) : 0;
        }
        int totalRequired = casting.initNewCasting(activeFluid.getFluid(), false);
        return Math.max(0, totalRequired);
    }

    public static FluidStack findFluidInTank(SmelteryTank tank, String fluidName) {
        if (tank == null || fluidName == null || fluidName.isEmpty()) {
            return null;
        }
        for (FluidStack fs : tank.getFluids()) {
            if (fs != null && fs.getFluid() != null && fluidName.equals(fs.getFluid().getName())) {
                return fs;
            }
        }
        return null;
    }

    /**
     * Transfers the exact whole-cast amount of {@code targetFluid} directly from the Smeltery tank
     * into {@code casting}, allowing multiple stations to pour different fluids simultaneously.
     */
    public static boolean tryDirectPour(TileSmeltery smeltery, TileCasting casting, FluidStack targetFluid) {
        if (smeltery == null || smeltery.getTank() == null || casting == null
                || targetFluid == null || targetFluid.getFluid() == null || targetFluid.amount <= 0) {
            return false;
        }
        int neededMb = computeNeededMb(casting, targetFluid);
        if (neededMb <= 0 || targetFluid.amount < neededMb) {
            return false;
        }
        IFluidHandler handler = casting.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, EnumFacing.UP);
        if (handler == null) {
            return false;
        }
        FluidStack request = new FluidStack(targetFluid.getFluid(), neededMb);
        if (handler.fill(request, false) < neededMb) {
            return false;
        }
        FluidStack drained = smeltery.getTank().drain(request, true);
        if (drained == null || drained.amount <= 0) {
            return false;
        }
        int filled = handler.fill(drained, true);
        if (filled < drained.amount) {
            smeltery.getTank().fill(new FluidStack(drained.getFluid(), drained.amount - filled), true);
        }
        return filled > 0;
    }

    public static StationSummary summarize(World world, TileSmeltery smeltery, TargetFilter filter) {
        return summarize(world, smeltery, filter, Collections.<BlockPos, String>emptyMap());
    }

    public static StationSummary summarize(World world, TileSmeltery smeltery, TargetFilter filter,
            Map<BlockPos, String> stationRoutes) {
        List<Station> stations = findStations(world, smeltery);
        SmelteryTank tank = smeltery != null ? smeltery.getTank() : null;
        FluidStack bottom = tank != null ? tank.getFluid() : null;
        int totalTables = 0;
        int totalBasins = 0;
        int readyTables = 0;
        int readyBasins = 0;

        for (Station s : stations) {
            boolean isTable = s.casting instanceof TileCastingTable;
            if (isTable) totalTables++; else totalBasins++;

            if (!filter.matches(s.casting) || s.faucet.isPouring) {
                continue;
            }
            String routedName = stationRoutes != null ? stationRoutes.get(s.casting.getPos()) : null;
            FluidStack target = (routedName != null && !routedName.isEmpty())
                ? findFluidInTank(tank, routedName)
                : bottom;
            if (target != null && computeNeededMb(s.casting, target) > 0) {
                if (isTable) readyTables++; else readyBasins++;
            }
        }
        return new StationSummary(totalTables, totalBasins, readyTables, readyBasins);
    }

    /**
     * Dispatches up to {@code maxToStart} whole-cast pours for the bottom fluid in the Smeltery.
     * Returns how many stations were started.
     */
    public static int dispatchPours(World world, TileSmeltery smeltery, TargetFilter filter, int maxToStart) {
        return dispatchPours(world, smeltery, filter, maxToStart, Collections.<BlockPos, String>emptyMap());
    }

    /**
     * Dispatches up to {@code maxToStart} whole-cast pours.
     * Routed stations receive their assigned fluid directly (supporting different fluids at once);
     * unrouted stations fall back to standard faucet pouring from the bottom fluid.
     */
    public static int dispatchPours(World world, TileSmeltery smeltery, TargetFilter filter, int maxToStart,
            Map<BlockPos, String> stationRoutes) {
        if (world == null || world.isRemote || smeltery == null || smeltery.getTank() == null || maxToStart <= 0) {
            return 0;
        }
        SmelteryTank tank = smeltery.getTank();
        List<Station> stations = findStations(world, smeltery);
        int started = 0;

        if (stationRoutes != null && !stationRoutes.isEmpty()) {
            for (Station s : stations) {
                if (started >= maxToStart) break;
                if (!filter.matches(s.casting) || s.faucet.isPouring) continue;
                String routedName = stationRoutes.get(s.casting.getPos());
                if (routedName == null || routedName.isEmpty()) continue;

                FluidStack targetFluid = findFluidInTank(tank, routedName);
                if (tryDirectPour(smeltery, s.casting, targetFluid)) {
                    started++;
                }
            }
        }

        if (started >= maxToStart) {
            return started;
        }

        FluidStack bottom = tank.getFluid();
        if (bottom == null || bottom.getFluid() == null || bottom.amount <= 0) {
            return started;
        }
        int availableMb = bottom.amount;
        int reservedMb = computeInFlightMb(stations, bottom);

        for (Station s : stations) {
            if (started >= maxToStart) break;
            if (!filter.matches(s.casting) || s.faucet.isPouring) continue;
            if (stationRoutes != null && stationRoutes.containsKey(s.casting.getPos())) continue;

            int neededMb = computeNeededMb(s.casting, bottom);
            if (!canStartCast(availableMb, reservedMb, neededMb)) continue;

            if (s.faucet.activate()) {
                reservedMb += neededMb;
                started++;
            }
        }
        return started;
    }

    /**
     * Dispatches a single pour for the specified {@code castingPos} station.
     */
    public static boolean dispatchSingleStation(World world, TileSmeltery smeltery, BlockPos castingPos,
            Map<BlockPos, String> stationRoutes) {
        if (world == null || world.isRemote || smeltery == null || smeltery.getTank() == null || castingPos == null) {
            return false;
        }
        SmelteryTank tank = smeltery.getTank();
        List<Station> stations = findStations(world, smeltery);
        for (Station s : stations) {
            if (!castingPos.equals(s.casting.getPos())) continue;
            if (s.faucet.isPouring) return false;

            String routedName = stationRoutes != null ? stationRoutes.get(castingPos) : null;
            if (routedName != null && !routedName.isEmpty()) {
                FluidStack targetFluid = findFluidInTank(tank, routedName);
                return tryDirectPour(smeltery, s.casting, targetFluid);
            }
            FluidStack bottom = tank.getFluid();
            if (bottom == null || bottom.getFluid() == null || bottom.amount <= 0) {
                return false;
            }
            int reservedMb = computeInFlightMb(stations, bottom);
            int neededMb = computeNeededMb(s.casting, bottom);
            return canStartCast(bottom.amount, reservedMb, neededMb) && s.faucet.activate();
        }
        return false;
    }
}
