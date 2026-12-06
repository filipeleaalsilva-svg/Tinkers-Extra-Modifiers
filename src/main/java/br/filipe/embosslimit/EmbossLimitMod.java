package br.filipe.embosslimit;

import br.filipe.embosslimit.tconstruct.AetherullynMaterial;
import br.filipe.embosslimit.tconstruct.ContainerModifierRemovalBench;
import br.filipe.embosslimit.tconstruct.ContainerSearedMonitorController;
import br.filipe.embosslimit.tconstruct.ContainerToolCosmeticBench;
import br.filipe.embosslimit.tconstruct.GuiModifierRemovalBench;
import br.filipe.embosslimit.tconstruct.GuiSearedMonitorController;
import br.filipe.embosslimit.tconstruct.GuiToolCosmeticBench;
import br.filipe.embosslimit.tconstruct.ModEmbossmentExpanderTier1;
import br.filipe.embosslimit.tconstruct.ModEmbossmentExpanderTier2;
import br.filipe.embosslimit.tconstruct.ModEnderTraveler;
import br.filipe.embosslimit.tconstruct.ModExcavationGearTier1;
import br.filipe.embosslimit.tconstruct.ModExcavationGearTier2;
import br.filipe.embosslimit.tconstruct.ModPickaxeTiller;
import br.filipe.embosslimit.tconstruct.ModReachGearTier1;
import br.filipe.embosslimit.tconstruct.ModReachGearTier2;
import br.filipe.embosslimit.tconstruct.ModToolMagnet;
import br.filipe.embosslimit.tconstruct.ModifierAspectAccessor;
import br.filipe.embosslimit.tconstruct.SmelteryMonitorInstaller;
import br.filipe.embosslimit.tconstruct.TileModifierRemovalBench;
import br.filipe.embosslimit.tconstruct.TileSearedMonitorController;
import br.filipe.embosslimit.tconstruct.TileToolCosmeticBench;
import br.filipe.embosslimit.tconstruct.ToggleTillingMessage;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.IGuiHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = EmbossLimitMod.MOD_ID, name = "Tinkers' Extra Modifiers", version = "0.2.1",
     acceptedMinecraftVersions = "[1.12.2]",
     dependencies = "required-after:forge@[14.23.5.2864,);required-after:mantle@[1.12-1.3.3.55];"
         + "required-after:tconstruct@[1.12.2-2.13.0.209,);after:tconmodmod;after:tconevo;after:conarm;after:enderio",
     updateJSON = "https://raw.githubusercontent.com/filipeleaalsilva-svg/Tinkers-Extra-Modifiers/master/update.json")
public final class EmbossLimitMod implements IGuiHandler {
    public static final String MOD_ID = "embosslimit";
    public static final int GUI_REMOVAL_BENCH = 0;
    public static final int GUI_SMELTERY_MONITOR = 1;
    public static final int GUI_COSMETIC_BENCH = 2;
    private static final Logger LOG = LogManager.getLogger(MOD_ID);
    private ModifierAspectAccessor aspectAccessor;

    public static ModEmbossmentExpanderTier1 EXPANDER_TIER_1;
    public static ModEmbossmentExpanderTier2 EXPANDER_TIER_2;
    public static ModPickaxeTiller PICKAXE_TILLER;
    public static ModEnderTraveler ENDER_TRAVELER;
    public static ModToolMagnet TOOL_MAGNET;
    public static br.filipe.embosslimit.tconstruct.ModSilkFortuneHarmony SILK_FORTUNE_HARMONY;
    public static ModReachGearTier1 REACH_GEAR_1;
    public static ModReachGearTier2 REACH_GEAR_2;
    public static ModExcavationGearTier1 EXCAVATION_GEAR_1;
    public static ModExcavationGearTier2 EXCAVATION_GEAR_2;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        EXPANDER_TIER_1 = new ModEmbossmentExpanderTier1();
        EXPANDER_TIER_2 = new ModEmbossmentExpanderTier2();
        PICKAXE_TILLER = new ModPickaxeTiller();
        ENDER_TRAVELER = new ModEnderTraveler();
        TOOL_MAGNET = new ModToolMagnet();
        SILK_FORTUNE_HARMONY = new br.filipe.embosslimit.tconstruct.ModSilkFortuneHarmony();
        REACH_GEAR_1 = new ModReachGearTier1();
        REACH_GEAR_2 = new ModReachGearTier2();
        EXCAVATION_GEAR_1 = new ModExcavationGearTier1();
        EXCAVATION_GEAR_2 = new ModExcavationGearTier2();
        AetherullynMaterial.preInit();
        if (event.getSide().isClient()) {
            br.filipe.embosslimit.client.ClientRegistration.initMaterialRender();
        }
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ToggleTillingMessage.init();
        AetherullynMaterial.init();
        NetworkRegistry.INSTANCE.registerGuiHandler(this, this);
        if (event.getSide().isClient()) {
            br.filipe.embosslimit.client.ClientRegistration.init();
        }
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        aspectAccessor = new ModifierAspectAccessor();
        LOG.info("Installed capacity policy on {} embossment modifiers", aspectAccessor.install());
        br.filipe.embosslimit.tconstruct.SilkFortuneInstaller.install();
        br.filipe.embosslimit.tconstruct.ToolPartMeltingInstaller.install();
        SmelteryMonitorInstaller.install();
        slimeknights.tconstruct.smeltery.TinkerSmeltery.validSmelteryBlocks =
            com.google.common.collect.ImmutableSet.<net.minecraft.block.Block>builder()
                .addAll(slimeknights.tconstruct.smeltery.TinkerSmeltery.validSmelteryBlocks)
                .add(br.filipe.embosslimit.item.EmbossLimitItems.SEARED_GLASS_DRAIN)
                .build();
        slimeknights.tconstruct.smeltery.TinkerSmeltery.validTinkerTankBlocks =
            com.google.common.collect.ImmutableSet.<net.minecraft.block.Block>builder()
                .addAll(slimeknights.tconstruct.smeltery.TinkerSmeltery.validTinkerTankBlocks)
                .add(br.filipe.embosslimit.item.EmbossLimitItems.SEARED_REDSTONE_CONTROLLER)
                .add(br.filipe.embosslimit.item.EmbossLimitItems.SEARED_GLASS_DRAIN)
                .build();
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        aspectAccessor.verify();
        br.filipe.embosslimit.tconstruct.SilkFortuneInstaller.verify();
        SmelteryMonitorInstaller.verify();
    }

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        if (id == GUI_REMOVAL_BENCH && te instanceof TileModifierRemovalBench) {
            return new ContainerModifierRemovalBench(player.inventory, (TileModifierRemovalBench) te);
        }
        if (id == GUI_SMELTERY_MONITOR && te instanceof TileSearedMonitorController) {
            return new ContainerSearedMonitorController((TileSearedMonitorController) te);
        }
        if (id == GUI_COSMETIC_BENCH && te instanceof TileToolCosmeticBench) {
            return new ContainerToolCosmeticBench(player.inventory, (TileToolCosmeticBench) te);
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        if (id == GUI_REMOVAL_BENCH && te instanceof TileModifierRemovalBench) {
            return new GuiModifierRemovalBench(player.inventory, (TileModifierRemovalBench) te);
        }
        if (id == GUI_SMELTERY_MONITOR && te instanceof TileSearedMonitorController) {
            return new GuiSearedMonitorController((TileSearedMonitorController) te);
        }
        if (id == GUI_COSMETIC_BENCH && te instanceof TileToolCosmeticBench) {
            return new GuiToolCosmeticBench(player.inventory, (TileToolCosmeticBench) te);
        }
        return null;
    }
}
