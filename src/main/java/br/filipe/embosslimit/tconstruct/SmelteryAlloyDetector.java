package br.filipe.embosslimit.tconstruct;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.library.smeltery.AlloyRecipe;
import slimeknights.tconstruct.library.smeltery.MeltingRecipe;
import slimeknights.tconstruct.smeltery.tileentity.TileSmeltery;

/**
 * Inspects a {@link TileSmeltery}'s current tank and heating slots to detect
 * alloys that are either currently blocked/ready in the tank or about to form
 * from items being melted.
 */
public final class SmelteryAlloyDetector {
    public static final class DetectedAlloy {
        public final String resultFluidName;
        public final String resultLocalizedName;
        public final String ingredientsSummary;
        public final boolean readyInTank;
        public final int maxBatchSteps;

        public DetectedAlloy(String resultFluidName, String resultLocalizedName,
                String ingredientsSummary, boolean readyInTank, int maxBatchSteps) {
            this.resultFluidName = resultFluidName;
            this.resultLocalizedName = resultLocalizedName;
            this.ingredientsSummary = ingredientsSummary;
            this.readyInTank = readyInTank;
            this.maxBatchSteps = maxBatchSteps;
        }
    }

    private SmelteryAlloyDetector() { }

    public static List<DetectedAlloy> detect(TileSmeltery smeltery) {
        if (smeltery == null || smeltery.getTank() == null) {
            return Collections.emptyList();
        }
        List<FluidStack> tankFluids = smeltery.getTank().getFluids();
        Map<String, FluidStack> projectedByName = new HashMap<>();
        for (FluidStack fs : tankFluids) {
            if (fs != null && fs.getFluid() != null && fs.amount > 0) {
                projectedByName.put(fs.getFluid().getName(), fs.copy());
            }
        }

        int invSize = smeltery.getSizeInventory();
        for (int i = 0; i < invSize; i++) {
            ItemStack stack = smeltery.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            MeltingRecipe melting = TinkerRegistry.getMelting(stack);
            if (melting != null && melting.output != null && melting.output.getFluid() != null) {
                String name = melting.output.getFluid().getName();
                FluidStack existing = projectedByName.get(name);
                if (existing == null) {
                    projectedByName.put(name, melting.output.copy());
                } else {
                    existing.amount += melting.output.amount;
                }
            }
        }

        List<FluidStack> projectedList = new ArrayList<>(projectedByName.values());
        List<DetectedAlloy> detected = new ArrayList<>();
        Set<String> seenResults = new HashSet<>();

        for (AlloyRecipe recipe : TinkerRegistry.getAlloys()) {
            AlloyRecipe effective = (recipe instanceof GuardedAlloyRecipe)
                ? ((GuardedAlloyRecipe) recipe).getDelegate()
                : recipe;
            if (!effective.isValid()) continue;
            FluidStack result = effective.getResult();
            if (result == null || result.getFluid() == null) continue;
            String resultName = result.getFluid().getName();

            int tankSteps = effective.matches(tankFluids);
            int projectedSteps = effective.matches(projectedList);
            if (tankSteps > 0 || projectedSteps > 0) {
                if (!seenResults.add(resultName)) continue;
                StringBuilder ing = new StringBuilder();
                for (FluidStack req : effective.getFluids()) {
                    if (req == null || req.getFluid() == null) continue;
                    if (ing.length() > 0) ing.append(" + ");
                    ing.append(req.getLocalizedName());
                }
                detected.add(new DetectedAlloy(
                    resultName,
                    result.getLocalizedName(),
                    ing.toString(),
                    tankSteps > 0,
                    Math.max(1, tankSteps)
                ));
            }
        }
        return detected;
    }
}
