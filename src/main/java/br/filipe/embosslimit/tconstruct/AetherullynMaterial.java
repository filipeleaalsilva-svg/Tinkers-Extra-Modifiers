package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.item.EmbossLimitItems;
import net.minecraft.block.Block;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.registries.IForgeRegistry;
import slimeknights.tconstruct.library.MaterialIntegration;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.library.fluid.FluidMolten;
import slimeknights.tconstruct.library.materials.BowMaterialStats;
import slimeknights.tconstruct.library.materials.ExtraMaterialStats;
import slimeknights.tconstruct.library.materials.HandleMaterialStats;
import slimeknights.tconstruct.library.materials.HeadMaterialStats;
import slimeknights.tconstruct.library.materials.Material;
import slimeknights.tconstruct.library.materials.MaterialTypes;
import slimeknights.tconstruct.library.utils.HarvestLevels;
import slimeknights.tconstruct.shared.TinkerFluids;

public final class AetherullynMaterial {
    public static final String ID = "aetherullyn";
    public static final String ORE_SUFFIX = "Aetherullyn";
    public static final int COLOR = 0x9A3B82;

    public static FluidMolten FLUID_AETHERULLYN;
    public static Material MATERIAL_AETHERULLYN;
    public static TraitNetherSovereignty TRAIT_NETHER_SOVEREIGNTY;
    public static TraitCatalyticResonance TRAIT_CATALYTIC_RESONANCE;
    public static MaterialIntegration INTEGRATION;

    private AetherullynMaterial() { }

    public static void preInit() {
        TRAIT_NETHER_SOVEREIGNTY = new TraitNetherSovereignty();
        TRAIT_CATALYTIC_RESONANCE = new TraitCatalyticResonance();

        FLUID_AETHERULLYN = new FluidMolten(ID, COLOR);
        FLUID_AETHERULLYN.setTemperature(1100);
        FLUID_AETHERULLYN.setDensity(2200);
        FLUID_AETHERULLYN.setViscosity(10000);
        FLUID_AETHERULLYN.setLuminosity(12);
        FluidRegistry.registerFluid(FLUID_AETHERULLYN);
        FluidRegistry.addBucketForFluid(FLUID_AETHERULLYN);

        MATERIAL_AETHERULLYN = new Material(ID, COLOR);
        MATERIAL_AETHERULLYN.setCraftable(false).setCastable(true);
        MATERIAL_AETHERULLYN.setFluid(FLUID_AETHERULLYN);

        TinkerRegistry.addMaterialStats(MATERIAL_AETHERULLYN,
            new HeadMaterialStats(1450, 13.5F, 10.5F, HarvestLevels.COBALT),
            new HandleMaterialStats(1.35F, 180),
            new ExtraMaterialStats(220),
            new BowMaterialStats(0.75F, 1.35F, 5.5F));

        TinkerRegistry.addMaterialTrait(MATERIAL_AETHERULLYN, TRAIT_NETHER_SOVEREIGNTY, MaterialTypes.HEAD);
        TinkerRegistry.addMaterialTrait(MATERIAL_AETHERULLYN, TRAIT_CATALYTIC_RESONANCE, MaterialTypes.HANDLE);
        TinkerRegistry.addMaterialTrait(MATERIAL_AETHERULLYN, TRAIT_CATALYTIC_RESONANCE, MaterialTypes.EXTRA);
        TinkerRegistry.addMaterialTrait(MATERIAL_AETHERULLYN, TRAIT_CATALYTIC_RESONANCE, MaterialTypes.BOW);

        INTEGRATION = TinkerRegistry.integrate(
            new MaterialIntegration(MATERIAL_AETHERULLYN, FLUID_AETHERULLYN, ORE_SUFFIX).toolforge());
        INTEGRATION.preInit();
    }

    public static void registerFluidBlock(IForgeRegistry<Block> registry) {
        if (INTEGRATION != null) {
            INTEGRATION.registerFluidBlock(registry);
        }
    }

    public static void init() {
        OreDictionary.registerOre("ingotAetherullyn", EmbossLimitItems.AETHERULLYN_INGOT);
        OreDictionary.registerOre("blockAetherullyn", EmbossLimitItems.AETHERULLYN_BLOCK);

        if (MATERIAL_AETHERULLYN != null) {
            MATERIAL_AETHERULLYN.addItem(EmbossLimitItems.AETHERULLYN_INGOT, 1, Material.VALUE_Ingot);
            MATERIAL_AETHERULLYN.setRepresentativeItem(EmbossLimitItems.AETHERULLYN_INGOT);
        }

        if (INTEGRATION != null) {
            INTEGRATION.integrate();
        }

        if (TinkerFluids.manyullyn != null && TinkerFluids.cobalt != null && TinkerFluids.ardite != null
                && FLUID_AETHERULLYN != null) {
            TinkerRegistry.registerAlloy(
                new FluidStack(FLUID_AETHERULLYN, Material.VALUE_Ingot),
                new FluidStack(TinkerFluids.manyullyn, Material.VALUE_Ingot * 2),
                new FluidStack(TinkerFluids.cobalt, Material.VALUE_Ingot),
                new FluidStack(TinkerFluids.ardite, Material.VALUE_Ingot));
        }
    }
}
