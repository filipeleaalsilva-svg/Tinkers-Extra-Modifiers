package br.filipe.embosslimit.tconstruct;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmbossmentCapacityTest {
    private NBTTagCompound tool(String... identifiers) {
        NBTTagCompound root = new NBTTagCompound();
        NBTTagList base = new NBTTagList();
        for (String id : identifiers) base.appendTag(new NBTTagString(id));
        NBTTagCompound tinkerData = new NBTTagCompound();
        tinkerData.setTag("Modifiers", base);
        root.setTag("TinkerData", tinkerData);
        return root;
    }

    @Test
    public void tiersMustFormAValidChain() {
        assertEquals(1, EmbossmentCapacity.capacity(null));
        assertEquals(1, EmbossmentCapacity.capacity(tool()));
        assertEquals(2, EmbossmentCapacity.capacity(tool(EmbossmentCapacity.TIER_1)));
        assertEquals(3, EmbossmentCapacity.capacity(tool(EmbossmentCapacity.TIER_1, EmbossmentCapacity.TIER_2)));
        assertEquals(1, EmbossmentCapacity.capacity(tool(EmbossmentCapacity.TIER_2)));
        assertEquals(2, EmbossmentCapacity.capacity(tool(EmbossmentCapacity.TIER_1, EmbossmentCapacity.TIER_1)));
        NBTTagCompound wrongPath = new NBTTagCompound();
        NBTTagList fake = new NBTTagList();
        fake.appendTag(new NBTTagString(EmbossmentCapacity.TIER_1));
        wrongPath.setTag("BaseModifiers", fake);
        assertEquals(1, EmbossmentCapacity.capacity(wrongPath));
    }

    @Test
    public void countsModifierEntriesInsteadOfTraitsOrBaseModifiers() {
        NBTTagCompound root = tool("extratrait_fake", "diamond", EmbossmentCapacity.TIER_1);
        NBTTagList modifiers = new NBTTagList();
        for (String id : new String[] {"extratraitcobalt", "diamond", "extratraitardite"}) {
            NBTTagCompound modifier = new NBTTagCompound();
            modifier.setString("identifier", id);
            modifiers.appendTag(modifier);
        }
        root.setTag("Modifiers", modifiers);
        NBTTagList traits = new NBTTagList();
        for (int i = 0; i < 8; i++) traits.appendTag(new NBTTagString("trait" + i));
        root.setTag("Traits", traits);
        NBTTagCompound before = root.copy();
        assertEquals(2, EmbossmentCapacity.count(root));
        assertEquals(2, EmbossmentCapacity.capacity(root));
        assertEquals(before, root);
    }

    @Test
    public void legacyDataIsNotClampedOrChanged() {
        NBTTagCompound root = tool();
        NBTTagList modifiers = new NBTTagList();
        for (int i = 0; i < 5; i++) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setString("identifier", "extratrait" + i);
            modifiers.appendTag(tag);
        }
        root.setTag("Modifiers", modifiers);
        NBTTagCompound before = root.copy();
        assertEquals(5, EmbossmentCapacity.count(root));
        assertEquals(1, EmbossmentCapacity.capacity(root));
        assertEquals(before, root);
        assertEquals(0, EmbossmentCapacity.count(null));
        assertEquals(0, EmbossmentCapacity.count(new NBTTagCompound()));
    }
}
