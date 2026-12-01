package br.filipe.embosslimit.tconstruct;

import org.junit.Test;
import static org.junit.Assert.*;

public class ToolPartMeltingTest {
    @Test
    public void testFullCostRecovery() {
        assertEquals(144, ToolPartMeltingInstaller.calculateMeltingAmount(144));
        assertEquals(72, ToolPartMeltingInstaller.calculateMeltingAmount(72));
        assertEquals(288, ToolPartMeltingInstaller.calculateMeltingAmount(288));
        assertEquals(432, ToolPartMeltingInstaller.calculateMeltingAmount(432));
        assertEquals(1152, ToolPartMeltingInstaller.calculateMeltingAmount(1152));
    }
}
