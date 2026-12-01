package br.filipe.embosslimit.tconstruct;

import java.util.List;
import net.minecraftforge.fluids.FluidStack;
import slimeknights.tconstruct.library.smeltery.AlloyRecipe;

/**
 * Wrapper around a Tinkers {@link AlloyRecipe} that respects {@link GuardedFluidList}
 * when an active Smeltery Monitor Controller has Alloy Guard enabled.
 */
public class GuardedAlloyRecipe extends AlloyRecipe {
    private final AlloyRecipe delegate;

    public GuardedAlloyRecipe(AlloyRecipe delegate) {
        super(
            delegate.getResult().copy(),
            delegate.getFluids().toArray(new FluidStack[0])
        );
        this.delegate = delegate;
    }

    public AlloyRecipe getDelegate() {
        return delegate;
    }

    @Override
    public int matches(List<FluidStack> input) {
        int matched = delegate.matches(input);
        if (matched <= 0) {
            return 0;
        }
        if (input instanceof GuardedFluidList) {
            GuardedFluidList guarded = (GuardedFluidList) input;
            FluidStack result = delegate.getResult();
            String resultName = result != null && result.getFluid() != null ? result.getFluid().getName() : null;
            if (!guarded.canFormAlloy(resultName)) {
                return 0;
            }
            return guarded.capSteps(resultName, matched);
        }
        return matched;
    }

    @Override
    public List<FluidStack> getFluids() {
        return delegate.getFluids();
    }

    @Override
    public FluidStack getResult() {
        return delegate.getResult();
    }

    @Override
    public boolean isValid() {
        return delegate.isValid();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o instanceof GuardedAlloyRecipe) {
            return delegate.equals(((GuardedAlloyRecipe) o).delegate);
        }
        return delegate.equals(o);
    }

    @Override
    public int hashCode() {
        return delegate.hashCode();
    }
}
