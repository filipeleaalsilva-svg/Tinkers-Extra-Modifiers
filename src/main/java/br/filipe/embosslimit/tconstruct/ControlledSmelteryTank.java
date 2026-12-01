package br.filipe.embosslimit.tconstruct;

import java.util.List;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;
import slimeknights.tconstruct.library.smeltery.ISmelteryTankHandler;
import slimeknights.tconstruct.library.smeltery.SmelteryTank;

/**
 * Drop-in replacement for {@link SmelteryTank} attached to a monitored {@code TileSmeltery}.
 * Supports Fluid Pinning (keeping a target fluid at index 0) and Alloy Guard policy.
 */
public class ControlledSmelteryTank extends SmelteryTank {
    private final GuardedFluidList guardedLiquids;
    private String pinnedFluidName;

    public ControlledSmelteryTank(ISmelteryTankHandler parent, SmelteryTank previous) {
        super(parent);
        this.guardedLiquids = new GuardedFluidList();
        this.liquids = this.guardedLiquids;
        if (previous != null) {
            this.maxCapacity = previous.getCapacity();
            for (FluidStack stack : previous.getFluids()) {
                if (stack != null && stack.amount > 0) {
                    this.guardedLiquids.add(stack.copy());
                }
            }
        }
    }

    public GuardedFluidList getGuardedFluids() {
        return guardedLiquids;
    }

    public String getPinnedFluidName() {
        return pinnedFluidName;
    }

    public void setPinnedFluidName(String pinnedFluidName) {
        this.pinnedFluidName = (pinnedFluidName != null && !pinnedFluidName.isEmpty()) ? pinnedFluidName : null;
        enforcePinnedFluid();
    }

    public void setAlloyGuardActive(boolean active) {
        guardedLiquids.setAlloyGuardActive(active);
    }

    public boolean isAlloyGuardActive() {
        return guardedLiquids.isAlloyGuardActive();
    }

    public void allowSingleAlloy(String resultFluidName, int maxSteps) {
        guardedLiquids.allowResultOnce(resultFluidName, maxSteps);
    }

    public void releaseControl() {
        this.pinnedFluidName = null;
        guardedLiquids.setAlloyGuardActive(false);
        guardedLiquids.clearSelectiveAllowances();
    }

    public void enforcePinnedFluid() {
        if (pinnedFluidName == null || guardedLiquids.size() <= 1) {
            return;
        }
        FluidStack first = guardedLiquids.get(0);
        if (first != null && first.getFluid() != null && pinnedFluidName.equals(first.getFluid().getName())) {
            return;
        }
        for (int i = 1; i < guardedLiquids.size(); i++) {
            FluidStack candidate = guardedLiquids.get(i);
            if (candidate != null && candidate.getFluid() != null
                    && pinnedFluidName.equals(candidate.getFluid().getName())) {
                super.moveFluidToBottom(i);
                return;
            }
        }
    }

    @Override
    public int fill(FluidStack resource, boolean doFill) {
        int filled = super.fill(resource, doFill);
        if (doFill && filled > 0) {
            enforcePinnedFluid();
        }
        return filled;
    }

    @Override
    public FluidStack drain(int maxDrain, boolean doDrain) {
        FluidStack drained = super.drain(maxDrain, doDrain);
        if (doDrain && drained != null && drained.amount > 0) {
            enforcePinnedFluid();
        }
        return drained;
    }

    @Override
    public FluidStack drain(FluidStack resource, boolean doDrain) {
        if (resource == null || resource.amount <= 0) {
            return null;
        }
        FluidStack drained;
        if (this.parent == null) {
            drained = drainDirect(resource, doDrain);
        } else {
            drained = super.drain(resource, doDrain);
        }
        if (doDrain && drained != null && drained.amount > 0) {
            enforcePinnedFluid();
        }
        return drained;
    }

    private FluidStack drainDirect(FluidStack resource, boolean doDrain) {
        java.util.ListIterator<FluidStack> it = this.liquids.listIterator();
        while (it.hasNext()) {
            FluidStack fluid = it.next();
            if (fluid != null && fluid.isFluidEqual(resource)) {
                int amount = Math.min(resource.amount, fluid.amount);
                if (amount <= 0) return null;
                if (doDrain) {
                    fluid.amount -= amount;
                    if (fluid.amount <= 0) {
                        it.remove();
                    }
                }
                FluidStack result = resource.copy();
                result.amount = amount;
                return result;
            }
        }
        return null;
    }

    @Override
    public void setFluids(List<FluidStack> fluids) {
        super.setFluids(fluids);
        enforcePinnedFluid();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        enforcePinnedFluid();
    }
}
