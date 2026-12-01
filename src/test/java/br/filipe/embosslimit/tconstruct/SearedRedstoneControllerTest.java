package br.filipe.embosslimit.tconstruct;

import net.minecraft.util.math.BlockPos;
import org.junit.Test;
import static org.junit.Assert.*;

public class SearedRedstoneControllerTest {
    @Test
    public void testRedstoneDeactivationLogic() {
        // Normal mode (inverted = false):
        // Unpowered (powered = false) -> does NOT deactivate smeltery (smeltery is active)
        assertFalse(TileSearedRedstoneController.isDeactivating(false, false));

        // Powered (powered = true) -> DEACTIVATES smeltery
        assertTrue(TileSearedRedstoneController.isDeactivating(true, false));

        // Inverted mode (inverted = true):
        // Unpowered (powered = false) -> DEACTIVATES smeltery (waiting for redstone to turn on)
        assertTrue(TileSearedRedstoneController.isDeactivating(false, true));

        // Powered (powered = true) -> does NOT deactivate smeltery (smeltery turns on with redstone)
        assertFalse(TileSearedRedstoneController.isDeactivating(true, true));
    }

    @Test
    public void testTileMasterTracking() {
        TileSearedRedstoneController tile = new TileSearedRedstoneController();
        BlockPos master = new BlockPos(10, 64, 10);

        tile.overrideMaster(master);
        assertEquals(master, tile.getRealMasterPos());

        tile.removeMaster();
        assertNull(tile.getRealMasterPos());
    }
}
