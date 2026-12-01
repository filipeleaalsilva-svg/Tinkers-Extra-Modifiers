package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.item.EmbossLimitItems;
import com.google.common.collect.ImmutableSet;
import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.block.Block;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.library.smeltery.AlloyRecipe;
import slimeknights.tconstruct.library.smeltery.SmelteryTank;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.smeltery.tileentity.TileSmeltery;

/**
 * Installs Smeltery multiblock block registration and idempotent Alloy Guard wrappers
 * on Tinkers' Construct 1.12.2 without Mixins/ASM.
 */
public final class SmelteryMonitorInstaller {
    private static final Logger LOG = LogManager.getLogger("embosslimit");
    private static Field smelteryLiquidsField;

    private SmelteryMonitorInstaller() { }

    public static void install() {
        registerValidSmelteryBlocks();
        wrapAlloyRegistry();
    }

    public static void verify() {
        if (TinkerSmeltery.validSmelteryBlocks == null
                || !TinkerSmeltery.validSmelteryBlocks.contains(EmbossLimitItems.SEARED_MONITOR_CONTROLLER)) {
            throw new IllegalStateException("EmbossLimit failed to register seared_monitor_controller in TinkerSmeltery.validSmelteryBlocks");
        }
        wrapAlloyRegistry();
    }

    private static void registerValidSmelteryBlocks() {
        if (TinkerSmeltery.validSmelteryBlocks == null) {
            throw new IllegalStateException("TinkerSmeltery.validSmelteryBlocks is not initialized yet");
        }
        if (TinkerSmeltery.validSmelteryBlocks.contains(EmbossLimitItems.SEARED_MONITOR_CONTROLLER)
                && TinkerSmeltery.validSmelteryBlocks.contains(EmbossLimitItems.SEARED_REDSTONE_CONTROLLER)) {
            return;
        }
        ImmutableSet.Builder<Block> builder = ImmutableSet.builder();
        builder.addAll(TinkerSmeltery.validSmelteryBlocks);
        builder.add(EmbossLimitItems.SEARED_MONITOR_CONTROLLER);
        builder.add(EmbossLimitItems.SEARED_REDSTONE_CONTROLLER);
        TinkerSmeltery.validSmelteryBlocks = builder.build();
        LOG.info("Registered seared_monitor_controller and seared_redstone_controller as valid Smeltery blocks");
    }

    @SuppressWarnings("unchecked")
    private static void wrapAlloyRegistry() {
        try {
            Field field = TinkerRegistry.class.getDeclaredField("alloyRegistry");
            field.setAccessible(true);
            List<AlloyRecipe> registry = (List<AlloyRecipe>) field.get(null);
            if (registry == null) return;
            int wrapped = 0;
            for (int i = 0; i < registry.size(); i++) {
                AlloyRecipe recipe = registry.get(i);
                if (recipe != null && !(recipe instanceof GuardedAlloyRecipe)) {
                    registry.set(i, new GuardedAlloyRecipe(recipe));
                    wrapped++;
                }
            }
            if (wrapped > 0) {
                LOG.info("Wrapped {} Tinkers alloy recipes with Alloy Guard support", wrapped);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("EmbossLimit cannot access TinkerRegistry.alloyRegistry", e);
        }
    }

    public static ControlledSmelteryTank ensureControlledTank(TileSmeltery smeltery) {
        if (smeltery == null) return null;
        SmelteryTank current = smeltery.getTank();
        if (current instanceof ControlledSmelteryTank) {
            return (ControlledSmelteryTank) current;
        }
        try {
            if (smelteryLiquidsField == null) {
                smelteryLiquidsField = TileSmeltery.class.getDeclaredField("liquids");
                smelteryLiquidsField.setAccessible(true);
            }
            ControlledSmelteryTank controlled = new ControlledSmelteryTank(smeltery, current);
            smelteryLiquidsField.set(smeltery, controlled);
            return controlled;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("EmbossLimit cannot attach ControlledSmelteryTank to TileSmeltery", e);
        }
    }
}
