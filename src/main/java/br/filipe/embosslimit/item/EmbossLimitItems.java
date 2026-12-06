package br.filipe.embosslimit.item;

import br.filipe.embosslimit.EmbossLimitMod;
import br.filipe.embosslimit.tconstruct.AetherullynMaterial;
import br.filipe.embosslimit.tconstruct.BlockModifierRemovalBench;
import br.filipe.embosslimit.tconstruct.BlockSearedGlassDrain;
import br.filipe.embosslimit.tconstruct.BlockSearedMonitorController;
import br.filipe.embosslimit.tconstruct.BlockSearedRedstoneController;
import br.filipe.embosslimit.tconstruct.BlockToolCosmeticBench;
import br.filipe.embosslimit.tconstruct.EnderTraveler;
import br.filipe.embosslimit.tconstruct.ExcavationGear;
import br.filipe.embosslimit.tconstruct.PickaxeTilling;
import br.filipe.embosslimit.tconstruct.ReachGear;
import br.filipe.embosslimit.tconstruct.SilkFortuneHarmony;
import br.filipe.embosslimit.tconstruct.TileModifierRemovalBench;
import br.filipe.embosslimit.tconstruct.TileSearedMonitorController;
import br.filipe.embosslimit.tconstruct.TileSearedRedstoneController;
import br.filipe.embosslimit.tconstruct.TileToolCosmeticBench;
import br.filipe.embosslimit.tconstruct.ToolMagnet;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod.EventBusSubscriber(modid = EmbossLimitMod.MOD_ID)
public final class EmbossLimitItems {
    public static final Item EXPANDER_TIER_1 = new ItemEmbossmentExpander(1);
    public static final Item EXPANDER_TIER_2 = new ItemEmbossmentExpander(2);
    public static final Item PICKAXE_TILLER = new ItemEmbossmentExpander(PickaxeTilling.MODIFIER_ID);
    public static final Item ENDER_TRAVELER = new ItemEmbossmentExpander(EnderTraveler.MODIFIER_ID);
    public static final Item MAGNET_CORE = new ItemEmbossmentExpander(ToolMagnet.MODIFIER_ID);
    public static final Item SILK_FORTUNE_HARMONY = new ItemEmbossmentExpander(SilkFortuneHarmony.MODIFIER_ID);
    public static final Item REACH_GEAR_1 = new ItemEmbossmentExpander(ReachGear.TIER_1_ID);
    public static final Item REACH_GEAR_2 = new ItemEmbossmentExpander(ReachGear.TIER_2_ID);
    public static final Item EXCAVATION_GEAR_1 = new ItemEmbossmentExpander(ExcavationGear.TIER_1_ID);
    public static final Item EXCAVATION_GEAR_2 = new ItemEmbossmentExpander(ExcavationGear.TIER_2_ID);
    public static final Item AETHERULLYN_INGOT = new ItemEmbossmentExpander("aetherullyn_ingot");

    public static final Block AETHERULLYN_BLOCK = createAetherullynBlock();
    public static final Item AETHERULLYN_BLOCK_ITEM = new ItemBlock(AETHERULLYN_BLOCK)
        .setRegistryName(AETHERULLYN_BLOCK.getRegistryName());

    private static Block createAetherullynBlock() {
        Block block = new Block(Material.IRON);
        block.setHardness(5.0F);
        block.setResistance(30.0F);
        block.setHarvestLevel("pickaxe", 3);
        block.setRegistryName(new ResourceLocation(EmbossLimitMod.MOD_ID, "aetherullyn_block"));
        block.setTranslationKey(EmbossLimitMod.MOD_ID + ".aetherullyn_block");
        block.setCreativeTab(CreativeTabs.BUILDING_BLOCKS);
        return block;
    }

    public static final Block MODIFIER_REMOVAL_BENCH = new BlockModifierRemovalBench();
    public static final Item MODIFIER_REMOVAL_BENCH_ITEM = new ItemBlock(MODIFIER_REMOVAL_BENCH)
        .setRegistryName(MODIFIER_REMOVAL_BENCH.getRegistryName());

    public static final Block SEARED_REDSTONE_CONTROLLER = new BlockSearedRedstoneController();
    public static final Item SEARED_REDSTONE_CONTROLLER_ITEM = new ItemBlock(SEARED_REDSTONE_CONTROLLER)
        .setRegistryName(SEARED_REDSTONE_CONTROLLER.getRegistryName());

    public static final Block SEARED_GLASS_DRAIN = new BlockSearedGlassDrain();
    public static final Item SEARED_GLASS_DRAIN_ITEM = new ItemBlock(SEARED_GLASS_DRAIN)
        .setRegistryName(SEARED_GLASS_DRAIN.getRegistryName());

    public static final Block SEARED_MONITOR_CONTROLLER = new BlockSearedMonitorController();
    public static final Item SEARED_MONITOR_CONTROLLER_ITEM = new ItemBlock(SEARED_MONITOR_CONTROLLER)
        .setRegistryName(SEARED_MONITOR_CONTROLLER.getRegistryName());

    public static final Block TOOL_COSMETIC_BENCH = new BlockToolCosmeticBench();
    public static final Item TOOL_COSMETIC_BENCH_ITEM = new ItemBlock(TOOL_COSMETIC_BENCH)
        .setRegistryName(TOOL_COSMETIC_BENCH.getRegistryName());

    private EmbossLimitItems() { }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().register(MODIFIER_REMOVAL_BENCH);
        GameRegistry.registerTileEntity(TileModifierRemovalBench.class,
            new ResourceLocation(EmbossLimitMod.MOD_ID, "modifier_removal_bench"));

        event.getRegistry().register(SEARED_REDSTONE_CONTROLLER);
        GameRegistry.registerTileEntity(TileSearedRedstoneController.class,
            new ResourceLocation(EmbossLimitMod.MOD_ID, "seared_redstone_controller"));

        event.getRegistry().register(SEARED_GLASS_DRAIN);

        event.getRegistry().register(SEARED_MONITOR_CONTROLLER);
        GameRegistry.registerTileEntity(TileSearedMonitorController.class,
            new ResourceLocation(EmbossLimitMod.MOD_ID, "seared_monitor_controller"));

        event.getRegistry().register(TOOL_COSMETIC_BENCH);
        GameRegistry.registerTileEntity(TileToolCosmeticBench.class,
            new ResourceLocation(EmbossLimitMod.MOD_ID, "tool_cosmetic_bench"));

        event.getRegistry().register(AETHERULLYN_BLOCK);
        AetherullynMaterial.registerFluidBlock(event.getRegistry());
    }

    @SubscribeEvent
    public static void register(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(EXPANDER_TIER_1);
        event.getRegistry().register(EXPANDER_TIER_2);
        event.getRegistry().register(PICKAXE_TILLER);
        event.getRegistry().register(ENDER_TRAVELER);
        event.getRegistry().register(MAGNET_CORE);
        event.getRegistry().register(SILK_FORTUNE_HARMONY);
        event.getRegistry().register(REACH_GEAR_1);
        event.getRegistry().register(REACH_GEAR_2);
        event.getRegistry().register(EXCAVATION_GEAR_1);
        event.getRegistry().register(EXCAVATION_GEAR_2);
        event.getRegistry().register(AETHERULLYN_INGOT);
        event.getRegistry().register(AETHERULLYN_BLOCK_ITEM);
        event.getRegistry().register(MODIFIER_REMOVAL_BENCH_ITEM);
        event.getRegistry().register(SEARED_REDSTONE_CONTROLLER_ITEM);
        event.getRegistry().register(SEARED_GLASS_DRAIN_ITEM);
        event.getRegistry().register(SEARED_MONITOR_CONTROLLER_ITEM);
        event.getRegistry().register(TOOL_COSMETIC_BENCH_ITEM);
    }
}
