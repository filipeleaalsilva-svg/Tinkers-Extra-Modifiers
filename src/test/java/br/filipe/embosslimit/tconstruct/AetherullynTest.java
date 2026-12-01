package br.filipe.embosslimit.tconstruct;

import net.minecraft.init.Bootstrap;
import net.minecraft.nbt.NBTTagCompound;
import org.junit.BeforeClass;
import org.junit.Test;
import slimeknights.tconstruct.library.tools.ToolNBT;
import slimeknights.tconstruct.library.utils.TagUtil;
import slimeknights.tconstruct.library.utils.TinkerUtil;
import static org.junit.Assert.*;

public class AetherullynTest {
    @BeforeClass
    public static void setUp() {
        Bootstrap.register();
    }

    @Test
    public void testNetherSovereigntyMiningAndDamageScaling() {
        assertEquals(1.30F, TraitNetherSovereignty.calculateMiningSpeedMultiplier(false), 0.0001F);
        assertEquals(1.50F, TraitNetherSovereignty.calculateMiningSpeedMultiplier(true), 0.0001F);

        assertEquals(1.25F, TraitNetherSovereignty.calculateDamageMultiplier(10.0F), 0.0001F);
        assertEquals(1.25F, TraitNetherSovereignty.calculateDamageMultiplier(20.0F), 0.0001F);
        assertEquals(1.325F, TraitNetherSovereignty.calculateDamageMultiplier(110.0F), 0.0001F);
        assertEquals(1.40F, TraitNetherSovereignty.calculateDamageMultiplier(200.0F), 0.0001F);
        assertEquals(1.40F, TraitNetherSovereignty.calculateDamageMultiplier(500.0F), 0.0001F);
    }

    @Test
    public void testCatalyticResonanceAppliesOnce() {
        NBTTagCompound root = new NBTTagCompound();
        ToolNBT base = new ToolNBT();
        base.durability = 1000;
        base.speed = 10.0F;
        base.attack = 10.0F;
        base.modifiers = 3;
        TagUtil.setToolTag(root, base.get());

        TraitCatalyticResonance trait = new TraitCatalyticResonance();
        trait.applyEffect(root, new NBTTagCompound());

        assertTrue(TinkerUtil.hasTrait(root, TraitCatalyticResonance.IDENTIFIER));
        ToolNBT afterFirst = TagUtil.getToolStats(root);
        assertEquals(1100, afterFirst.durability);
        assertEquals(11.0F, afterFirst.speed, 0.001F);
        assertEquals(11.0F, afterFirst.attack, 0.001F);
        assertEquals(4, afterFirst.modifiers);

        // Calling applyEffect a second time (e.g. multiple Aetherullyn parts) must be idempotent
        trait.applyEffect(root, new NBTTagCompound());
        ToolNBT afterSecond = TagUtil.getToolStats(root);
        assertEquals(1100, afterSecond.durability);
        assertEquals(11.0F, afterSecond.speed, 0.001F);
        assertEquals(11.0F, afterSecond.attack, 0.001F);
        assertEquals(4, afterSecond.modifiers);
    }
}
