package br.filipe.embosslimit.tconstruct;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import slimeknights.tconstruct.smeltery.tileentity.TileSmeltery;

/**
 * Server/client container for the Seared Smeltery Monitor Controller.
 * Synchronizes station counts, thermal info, and pending batch casts via window properties.
 */
public class ContainerSearedMonitorController extends Container {
    private final TileSearedMonitorController tile;

    private int lastConnected = -1;
    private int lastReadyTables = -1;
    private int lastReadyBasins = -1;
    private int lastTotalTables = -1;
    private int lastTotalBasins = -1;
    private int lastTemp = -1;
    private int lastFuel = -1;
    private int lastPending = -1;

    public int connected;
    public int readyTables;
    public int readyBasins;
    public int totalTables;
    public int totalBasins;
    public int temperature;
    public int fuel;
    public int pendingCasts;

    public ContainerSearedMonitorController(TileSearedMonitorController tile) {
        this.tile = tile;
    }

    public TileSearedMonitorController getTile() {
        return tile;
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        if (tile == null || tile.isInvalid()) return false;
        if (tile.getWorld() != null && tile.getWorld().getTileEntity(tile.getPos()) != tile) return false;
        return playerIn.getDistanceSq(
            tile.getPos().getX() + 0.5D,
            tile.getPos().getY() + 0.5D,
            tile.getPos().getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        if (tile == null || tile.getWorld() == null || tile.getWorld().isRemote) {
            return;
        }
        TileSmeltery smeltery = tile.getMasterSmeltery();
        boolean isConnected = smeltery != null && smeltery.isActive();
        int curConnected = isConnected ? 1 : 0;
        int curReadyT = 0;
        int curReadyB = 0;
        int curTotalT = 0;
        int curTotalB = 0;
        int curTemp = 0;
        int curFuel = 0;

        if (isConnected) {
            SmelteryCastCoordinator.StationSummary summary =
                SmelteryCastCoordinator.summarize(tile.getWorld(), smeltery, tile.getTargetFilter(), tile.getStationRoutes());
            curReadyT = summary.readyTables;
            curReadyB = summary.readyBasins;
            curTotalT = summary.totalTables;
            curTotalB = summary.totalBasins;
            curTemp = smeltery.getTemperature();
            curFuel = smeltery.getFuel();
        }
        int curPending = tile.getPendingCasts();

        for (IContainerListener listener : this.listeners) {
            if (curConnected != lastConnected) listener.sendWindowProperty(this, 0, curConnected);
            if (curReadyT != lastReadyTables) listener.sendWindowProperty(this, 1, curReadyT);
            if (curReadyB != lastReadyBasins) listener.sendWindowProperty(this, 2, curReadyB);
            if (curTotalT != lastTotalTables) listener.sendWindowProperty(this, 3, curTotalT);
            if (curTotalB != lastTotalBasins) listener.sendWindowProperty(this, 4, curTotalB);
            if (curTemp != lastTemp) listener.sendWindowProperty(this, 5, curTemp);
            if (curFuel != lastFuel) listener.sendWindowProperty(this, 6, curFuel);
            if (curPending != lastPending) listener.sendWindowProperty(this, 7, curPending);
        }

        lastConnected = curConnected;
        lastReadyTables = curReadyT;
        lastReadyBasins = curReadyB;
        lastTotalTables = curTotalT;
        lastTotalBasins = curTotalB;
        lastTemp = curTemp;
        lastFuel = curFuel;
        lastPending = curPending;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void updateProgressBar(int id, int data) {
        switch (id) {
            case 0: this.connected = data; break;
            case 1: this.readyTables = data; break;
            case 2: this.readyBasins = data; break;
            case 3: this.totalTables = data; break;
            case 4: this.totalBasins = data; break;
            case 5: this.temperature = data; break;
            case 6: this.fuel = data; break;
            case 7: this.pendingCasts = data; break;
            default: break;
        }
    }
}
