package br.filipe.embosslimit.tconstruct;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import net.minecraftforge.fluids.FluidStack;

/**
 * Fluid list returned by {@link ControlledSmelteryTank#getFluids()}.
 * Behaves identically to an {@link ArrayList} for rendering, network sync, and Tinkers UI,
 * while carrying the active Alloy Guard policy for {@link GuardedAlloyRecipe}.
 */
public class GuardedFluidList extends ArrayList<FluidStack> {
    private boolean alloyGuardActive;
    private final Map<String, Integer> selectiveAllowance = new HashMap<>();

    public GuardedFluidList() {
        super();
    }

    public GuardedFluidList(Collection<? extends FluidStack> c) {
        super(c);
    }

    public boolean isAlloyGuardActive() {
        return alloyGuardActive;
    }

    public void setAlloyGuardActive(boolean alloyGuardActive) {
        this.alloyGuardActive = alloyGuardActive;
    }

    public void allowResultOnce(String fluidName, int maxSteps) {
        if (fluidName == null || fluidName.isEmpty() || maxSteps <= 0) return;
        int current = selectiveAllowance.getOrDefault(fluidName, 0);
        selectiveAllowance.put(fluidName, current + maxSteps);
    }

    public boolean canFormAlloy(String resultFluidName) {
        if (!alloyGuardActive) {
            return true;
        }
        if (resultFluidName == null) {
            return false;
        }
        Integer remaining = selectiveAllowance.get(resultFluidName);
        return remaining != null && remaining > 0;
    }

    public int capSteps(String resultFluidName, int matchedSteps) {
        if (!alloyGuardActive || matchedSteps <= 0) {
            return matchedSteps;
        }
        if (resultFluidName == null) {
            return 0;
        }
        Integer remaining = selectiveAllowance.get(resultFluidName);
        if (remaining == null || remaining <= 0) {
            return 0;
        }
        int allowed = Math.min(matchedSteps, remaining);
        int left = remaining - allowed;
        if (left <= 0) {
            selectiveAllowance.remove(resultFluidName);
        } else {
            selectiveAllowance.put(resultFluidName, left);
        }
        return allowed;
    }

    public void clearSelectiveAllowances() {
        selectiveAllowance.clear();
    }

    public boolean hasSelectiveAllowance(String fluidName) {
        Integer remaining = selectiveAllowance.get(fluidName);
        return remaining != null && remaining > 0;
    }
}
