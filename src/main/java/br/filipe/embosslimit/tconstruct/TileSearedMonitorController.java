package br.filipe.embosslimit.tconstruct;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;
import slimeknights.tconstruct.smeltery.tileentity.TileSmeltery;
import slimeknights.tconstruct.smeltery.tileentity.TileSmelteryComponent;

/**
 * TileEntity for the Seared Smeltery Monitor Controller.
 * Stores all controller preferences in its own NBT so the Smeltery remains untouched.
 */
public class TileSearedMonitorController extends TileSmelteryComponent implements ITickable {
    private static final String TAG_PINNED_FLUID = "PinnedFluid";
    private static final String TAG_ALLOY_GUARD = "AlloyGuard";
    private static final String TAG_TARGET_FILTER = "TargetFilter";
    private static final String TAG_AUTO_POUR = "AutoPour";
    private static final String TAG_PENDING_CASTS = "PendingCasts";
    private static final String TAG_STATION_ROUTES = "StationRoutes";

    private String pinnedFluidName;
    private boolean alloyGuardActive = true;
    private SmelteryCastCoordinator.TargetFilter targetFilter = SmelteryCastCoordinator.TargetFilter.BOTH;
    private boolean autoPour;
    private int pendingCasts;
    private int tickCounter;
    private final Map<BlockPos, String> stationRoutes = new LinkedHashMap<>();

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    public TileSmeltery getMasterSmeltery() {
        if (this.world == null || !this.hasValidMaster()) {
            return null;
        }
        BlockPos masterPos = this.getMasterPosition();
        if (masterPos == null) return null;
        TileEntity te = this.world.getTileEntity(masterPos);
        if (te instanceof TileSmeltery) {
            return (TileSmeltery) te;
        }
        return null;
    }

    public ControlledSmelteryTank getControlledTank() {
        TileSmeltery smeltery = getMasterSmeltery();
        if (smeltery == null || !smeltery.isActive()) {
            return null;
        }
        ControlledSmelteryTank tank = SmelteryMonitorInstaller.ensureControlledTank(smeltery);
        syncTankPolicies(tank);
        return tank;
    }

    private void syncTankPolicies(ControlledSmelteryTank tank) {
        if (tank == null) return;
        tank.setAlloyGuardActive(this.alloyGuardActive);
        tank.setPinnedFluidName(this.pinnedFluidName);
    }

    @Override
    public void update() {
        if (this.world == null || this.world.isRemote) {
            return;
        }
        tickCounter++;
        if (tickCounter % 10 != 0) {
            return;
        }

        TileSmeltery smeltery = getMasterSmeltery();
        boolean connected = smeltery != null && smeltery.isActive();
        updateActiveBlockState(connected);

        if (!connected) {
            pendingCasts = 0;
            return;
        }

        ControlledSmelteryTank tank = SmelteryMonitorInstaller.ensureControlledTank(smeltery);
        syncTankPolicies(tank);

        if (pendingCasts > 0) {
            int started = SmelteryCastCoordinator.dispatchPours(
                this.world, smeltery, targetFilter, pendingCasts, stationRoutes);
            if (started > 0) {
                pendingCasts = Math.max(0, pendingCasts - started);
                markDirty();
            } else {
                // Stop batch if no eligible stations or insufficient fluid for a full cast.
                pendingCasts = 0;
                markDirty();
            }
        } else if (autoPour) {
            SmelteryCastCoordinator.dispatchPours(this.world, smeltery, targetFilter, 64, stationRoutes);
        }
    }

    private void updateActiveBlockState(boolean active) {
        if (this.world == null) return;
        IBlockState state = this.world.getBlockState(this.pos);
        if (state.getBlock() instanceof BlockSearedMonitorController) {
            if (state.getValue(BlockSearedMonitorController.ACTIVE) != active) {
                this.world.setBlockState(this.pos, state.withProperty(BlockSearedMonitorController.ACTIVE, active), 3);
            }
        }
    }

    public void releaseControlledSmeltery() {
        TileSmeltery smeltery = getMasterSmeltery();
        if (smeltery != null && smeltery.getTank() instanceof ControlledSmelteryTank) {
            ((ControlledSmelteryTank) smeltery.getTank()).releaseControl();
        }
    }

    @Override
    public void removeMaster() {
        releaseControlledSmeltery();
        super.removeMaster();
    }

    @Override
    public void invalidate() {
        if (this.world != null && !this.world.isRemote) {
            releaseControlledSmeltery();
        }
        super.invalidate();
    }

    public String getPinnedFluidName() {
        return pinnedFluidName;
    }

    public void setPinnedFluidName(String pinnedFluidName) {
        this.pinnedFluidName = (pinnedFluidName != null && !pinnedFluidName.isEmpty()) ? pinnedFluidName : null;
        ControlledSmelteryTank tank = getControlledTank();
        if (tank != null) {
            tank.setPinnedFluidName(this.pinnedFluidName);
        }
        markDirty();
        syncToClient();
    }

    public boolean isAlloyGuardActive() {
        return alloyGuardActive;
    }

    public void toggleAlloyGuard() {
        this.alloyGuardActive = !this.alloyGuardActive;
        ControlledSmelteryTank tank = getControlledTank();
        if (tank != null) {
            tank.setAlloyGuardActive(this.alloyGuardActive);
        }
        markDirty();
        syncToClient();
    }

    public void allowSingleAlloy(String resultFluidName) {
        if (resultFluidName == null || resultFluidName.isEmpty()) return;
        ControlledSmelteryTank tank = getControlledTank();
        if (tank != null) {
            // Allow up to 100 steps (one full alloying batch of that specific alloy).
            tank.allowSingleAlloy(resultFluidName, 100);
        }
    }

    public SmelteryCastCoordinator.TargetFilter getTargetFilter() {
        return targetFilter;
    }

    public void cycleTargetFilter() {
        this.targetFilter = this.targetFilter.next();
        markDirty();
        syncToClient();
    }

    public boolean isAutoPour() {
        return autoPour;
    }

    public void toggleAutoPour() {
        this.autoPour = !this.autoPour;
        markDirty();
        syncToClient();
    }

    public int getPendingCasts() {
        return pendingCasts;
    }

    public Map<BlockPos, String> getStationRoutes() {
        return Collections.unmodifiableMap(stationRoutes);
    }

    public String getStationRoute(BlockPos castingPos) {
        return castingPos != null ? stationRoutes.get(castingPos) : null;
    }

    public void setStationRoute(BlockPos castingPos, String fluidName) {
        if (castingPos == null) return;
        if (fluidName == null || fluidName.isEmpty()) {
            stationRoutes.remove(castingPos);
        } else {
            stationRoutes.put(castingPos.toImmutable(), fluidName);
        }
        markDirty();
        syncToClient();
    }

    public boolean pourSingleStation(BlockPos castingPos) {
        TileSmeltery smeltery = getMasterSmeltery();
        if (smeltery == null || !smeltery.isActive() || castingPos == null) {
            return false;
        }
        getControlledTank();
        return SmelteryCastCoordinator.dispatchSingleStation(this.world, smeltery, castingPos, stationRoutes);
    }

    public void triggerBatchPour(int count) {
        TileSmeltery smeltery = getMasterSmeltery();
        if (smeltery == null || !smeltery.isActive()) return;
        getControlledTank();
        int requested = count < 0 ? 64 : Math.max(1, Math.min(64, count));
        int started = SmelteryCastCoordinator.dispatchPours(
            this.world, smeltery, targetFilter, requested, stationRoutes);
        int remaining = count < 0 ? 0 : Math.max(0, requested - started);
        this.pendingCasts = remaining;
        markDirty();
        syncToClient();
    }

    public void cancelBatchPour() {
        if (this.pendingCasts != 0) {
            this.pendingCasts = 0;
            markDirty();
            syncToClient();
        }
    }

    public static int purgeFluidRemainder(slimeknights.tconstruct.library.smeltery.SmelteryTank tank, String fluidName) {
        if (tank == null || fluidName == null || fluidName.isEmpty()) {
            return 0;
        }
        for (net.minecraftforge.fluids.FluidStack fs : tank.getFluids()) {
            if (fs != null && fs.getFluid() != null && fluidName.equals(fs.getFluid().getName())) {
                int rem = SmelteryFluidFormatter.computePurgeableRemainder(fs);
                if (rem <= 0) {
                    return 0;
                }
                net.minecraftforge.fluids.FluidStack drained = tank.drain(
                    new net.minecraftforge.fluids.FluidStack(fs.getFluid(), rem), true);
                return drained != null ? drained.amount : 0;
            }
        }
        return 0;
    }

    public int purgeBrokenRemainder(String fluidName) {
        TileSmeltery smeltery = getMasterSmeltery();
        if (smeltery == null || !smeltery.isActive()) {
            return 0;
        }
        int purged = purgeFluidRemainder(smeltery.getTank(), fluidName);
        if (purged > 0) {
            markDirty();
            syncToClient();
        }
        return purged;
    }

    private void syncToClient() {
        if (this.world != null && !this.world.isRemote) {
            IBlockState state = this.world.getBlockState(this.pos);
            this.world.notifyBlockUpdate(this.pos, state, state, 3);
        }
    }

    @Override
    public NBTTagCompound writeCustomNBT(NBTTagCompound tags) {
        tags = super.writeCustomNBT(tags);
        if (pinnedFluidName != null && !pinnedFluidName.isEmpty()) {
            tags.setString(TAG_PINNED_FLUID, pinnedFluidName);
        }
        tags.setBoolean(TAG_ALLOY_GUARD, alloyGuardActive);
        tags.setInteger(TAG_TARGET_FILTER, targetFilter.id);
        tags.setBoolean(TAG_AUTO_POUR, autoPour);
        tags.setInteger(TAG_PENDING_CASTS, pendingCasts);
        if (!stationRoutes.isEmpty()) {
            NBTTagList routesList = new NBTTagList();
            for (Map.Entry<BlockPos, String> entry : stationRoutes.entrySet()) {
                if (entry.getKey() == null || entry.getValue() == null || entry.getValue().isEmpty()) continue;
                NBTTagCompound routeTag = new NBTTagCompound();
                routeTag.setLong("Pos", entry.getKey().toLong());
                routeTag.setString("Fluid", entry.getValue());
                routesList.appendTag(routeTag);
            }
            tags.setTag(TAG_STATION_ROUTES, routesList);
        }
        return tags;
    }

    @Override
    public void readCustomNBT(NBTTagCompound tags) {
        super.readCustomNBT(tags);
        this.pinnedFluidName = tags.hasKey(TAG_PINNED_FLUID) ? tags.getString(TAG_PINNED_FLUID) : null;
        this.alloyGuardActive = !tags.hasKey(TAG_ALLOY_GUARD) || tags.getBoolean(TAG_ALLOY_GUARD);
        this.targetFilter = SmelteryCastCoordinator.TargetFilter.fromId(tags.getInteger(TAG_TARGET_FILTER));
        this.autoPour = tags.getBoolean(TAG_AUTO_POUR);
        this.pendingCasts = tags.getInteger(TAG_PENDING_CASTS);
        this.stationRoutes.clear();
        if (tags.hasKey(TAG_STATION_ROUTES, Constants.NBT.TAG_LIST)) {
            NBTTagList routesList = tags.getTagList(TAG_STATION_ROUTES, Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < routesList.tagCount(); i++) {
                NBTTagCompound routeTag = routesList.getCompoundTagAt(i);
                if (routeTag.hasKey("Pos") && routeTag.hasKey("Fluid")) {
                    String fluid = routeTag.getString("Fluid");
                    if (!fluid.isEmpty()) {
                        this.stationRoutes.put(BlockPos.fromLong(routeTag.getLong("Pos")), fluid);
                    }
                }
            }
        }
    }
}
