package br.filipe.embosslimit.tconstruct;

import java.util.Arrays;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import org.junit.Test;
import slimeknights.tconstruct.library.utils.TagUtil;
import static org.junit.Assert.*;

public class PickaxeTillingTest {
    private NBTTagCompound tool(String... identifiers) {
        NBTTagCompound root = new NBTTagCompound();
        NBTTagList base = new NBTTagList();
        NBTTagList mods = new NBTTagList();
        for (String id : identifiers) {
            base.appendTag(new NBTTagString(id));
            NBTTagCompound modTag = new NBTTagCompound();
            modTag.setString("identifier", id);
            modTag.setInteger("level", 1);
            mods.appendTag(modTag);
        }
        NBTTagCompound tinkerData = new NBTTagCompound();
        tinkerData.setTag("Modifiers", base);
        tinkerData.setInteger("UsedModifiers", identifiers.length);
        root.setTag("TinkerData", tinkerData);
        root.setTag("Modifiers", mods);
        NBTTagCompound stats = new NBTTagCompound();
        stats.setInteger("FreeModifiers", 0);
        root.setTag("Stats", stats);
        return root;
    }

    @Test
    public void startsDisabledAndOnlyTogglesWhenModifierIsPresent() {
        assertFalse(PickaxeTilling.hasModifier(null));
        assertFalse(PickaxeTilling.isActive(null));
        assertFalse(PickaxeTilling.toggle(null));

        NBTTagCompound plain = tool("diamond");
        assertFalse(PickaxeTilling.hasModifier(plain));
        assertFalse(PickaxeTilling.isActive(plain));
        assertFalse(PickaxeTilling.toggle(plain));
        assertFalse(plain.hasKey(PickaxeTilling.ACTIVE_TAG));

        NBTTagCompound modified = tool("diamond", PickaxeTilling.MODIFIER_ID);
        assertTrue(PickaxeTilling.hasModifier(modified));
        assertFalse("Should start disabled upon installation", PickaxeTilling.isActive(modified));

        assertTrue(PickaxeTilling.toggle(modified));
        assertTrue(PickaxeTilling.isActive(modified));

        assertFalse(PickaxeTilling.toggle(modified));
        assertFalse(PickaxeTilling.isActive(modified));
    }

    @Test
    public void magnetAndTravelerAndBenchRemovalWorkCleanly() {
        NBTTagCompound root = tool(PickaxeTilling.MODIFIER_ID, ToolMagnet.MODIFIER_ID, EnderTraveler.MODIFIER_ID);
        assertTrue(PickaxeTilling.toggle(root));
        assertTrue(ToolMagnet.toggle(root));
        assertTrue(EnderTraveler.hasModifier(root));

        assertEquals(Arrays.asList(PickaxeTilling.MODIFIER_ID, ToolMagnet.MODIFIER_ID, EnderTraveler.MODIFIER_ID),
            ModifierRemovalLogic.listRemovableModifiers(root));

        assertTrue(ModifierRemovalLogic.removeModifierFromTag(root, ToolMagnet.MODIFIER_ID, 1));
        assertFalse(ToolMagnet.hasModifier(root));
        assertFalse(ToolMagnet.isActive(root));
        assertFalse(root.hasKey(ToolMagnet.ACTIVE_TAG));
        assertEquals(2, TagUtil.getBaseModifiersUsed(root));
        assertEquals(1, TagUtil.getToolTag(root).getInteger("FreeModifiers"));
        assertEquals(Arrays.asList(PickaxeTilling.MODIFIER_ID, EnderTraveler.MODIFIER_ID),
            ModifierRemovalLogic.listRemovableModifiers(root));

        assertTrue(ModifierRemovalLogic.removeModifierFromTag(root, PickaxeTilling.MODIFIER_ID, 1));
        assertFalse(PickaxeTilling.hasModifier(root));
        assertFalse(root.hasKey(PickaxeTilling.ACTIVE_TAG));
        assertEquals(1, TagUtil.getBaseModifiersUsed(root));
        assertEquals(2, TagUtil.getToolTag(root).getInteger("FreeModifiers"));
    }

    @Test
    public void enderTravelerConstantsAndNullSafetyHold() {
        assertEquals(64, EnderTraveler.ANCHOR_RANGE);
        assertEquals(16, EnderTraveler.BLINK_RANGE);
        assertNull(EnderTraveler.findBlinkDestination(null, null));
        assertFalse(EnderTraveler.executeTravel(null, null, true));
    }
}
