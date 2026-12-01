package br.filipe.embosslimit.tconstruct;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import slimeknights.mantle.util.RecipeMatch;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.library.materials.Material;
import slimeknights.tconstruct.library.smeltery.MeltingRecipe;
import slimeknights.tconstruct.library.tinkering.IMaterialItem;
import slimeknights.tconstruct.library.tools.IToolPart;

public final class ToolPartMeltingInstaller {
    private static final Logger LOG = LogManager.getLogger("embosslimit");

    private ToolPartMeltingInstaller() { }

    public static int calculateMeltingAmount(int cost) {
        return Math.max(1, cost);
    }

    public static int install() {
        int count = 0;
        for (IToolPart part : TinkerRegistry.getToolParts()) {
            if (!(part instanceof IMaterialItem)) continue;
            IMaterialItem materialItem = (IMaterialItem) part;
            int cost = part.getCost();
            if (cost <= 0) continue;
            int returnAmount = calculateMeltingAmount(cost);

            for (Material material : TinkerRegistry.getAllMaterials()) {
                if (!material.hasFluid() || !part.canUseMaterial(material)) continue;
                Fluid fluid = material.getFluid();
                if (fluid == null) continue;

                ItemStack partStack = materialItem.getItemstackWithMaterial(material);
                if (partStack.isEmpty()) continue;

                if (TinkerRegistry.getMelting(partStack) != null) continue;

                RecipeMatch match = RecipeMatch.ofNBT(partStack, returnAmount);
                FluidStack output = new FluidStack(fluid, returnAmount);
                MeltingRecipe recipe = new MeltingRecipe(match, output);
                TinkerRegistry.registerMelting(recipe);
                count++;
            }
        }
        LOG.info("Registered {} tool part recycling melting recipes with full material cost", count);
        return count;
    }
}
