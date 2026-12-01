package br.filipe.embosslimit.tconstruct;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;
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

    public static StationSummary summarize(World world, TileSmeltery smeltery, TargetFilter filter) {
        List<Station> stations = findStations(world, smeltery);
        FluidStack bottom = smeltery != null && smeltery.getTank() != null ? smeltery.getTank().getFluid() : null;
        int totalTables = 0;
        int totalBasins = 0;
        int readyTables = 0;
        int readyBasins = 0;

        for (Station s : stations) {
            boolean isTable = s.casting instanceof TileCastingTable;
            if (isTable) totalTables++; else totalBasins++;

            if (!filter.matches(s.casting) || s.faucet.isPouring || bottom == null) {
                continue;
            }
            if (computeNeededMb(s.casting, bottom) > 0) {
                if (isTable) readyTables++; else readyBasins++;
            }
        }
        return new StationSummary(totalTables, totalBasins, readyTables, readyBasins);
    }

    /**
     * Dispatches up to {@code maxToStart} whole-cast pours for the bottom fluid in the Smeltery.
     * Returns how many faucets were activated.
     */
    public static int dispatchPours(World world, TileSmeltery smeltery, TargetFilter filter, int maxToStart) {
        if (world == null || world.isRemote || smeltery == null || smeltery.getTank() == null || maxToStart <= 0) {
            return 0;
        }
        FluidStack bottom = smeltery.getTank().getFluid();
        if (bottom == null || bottom.getFluid() == null || bottom.amount <= 0) {
            return 0;
        }

        List<Station> stations = findStations(world, smeltery);
        int availableMb = bottom.amount;
        int reservedMb = computeInFlightMb(stations, bottom);
        int started = 0;

        for (Station s : stations) {
            if (started >= maxToStart) break;
            if (!filter.matches(s.casting) || s.faucet.isPouring) continue;

            int neededMb = computeNeededMb(s.casting, bottom);
            if (!canStartCast(availableMb, reservedMb, neededMb)) continue;

            if (s.faucet.activate()) {
                reservedMb += neededMb;
                started++;
            }
        }
        return started;
    }
}
