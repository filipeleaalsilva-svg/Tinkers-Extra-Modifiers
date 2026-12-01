package br.filipe.embosslimit.tconstruct;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import slimeknights.tconstruct.library.materials.Material;

/**
 * Pure formatting and unit conversion helpers for Smeltery fluid volumes.
 */
public final class SmelteryFluidFormatter {
    public static final int INGOT_MB = Material.VALUE_Ingot; // 144 mB
    public static final int NUGGET_MB = Material.VALUE_Nugget; // 16 mB
    public static final int BLOCK_MB = Material.VALUE_Block; // 1296 mB
    public static final int GEM_MB = Material.VALUE_Gem; // 666 mB
    public static final int GEM_BLOCK_MB = GEM_MB * 9; // 5994 mB
    public static final int BUCKET_MB = Fluid.BUCKET_VOLUME; // 1000 mB

    public enum UnitKind {
        METAL,
        GEM,
        BUCKET
    }

    public static final class Breakdown {
        public final UnitKind kind;
        public final int blocks;
        public final int ingotsOrGems;
        public final int nuggets;
        public final int remainderMb;
        public final int totalMb;

        public Breakdown(UnitKind kind, int blocks, int ingotsOrGems, int nuggets, int remainderMb, int totalMb) {
            this.kind = kind;
            this.blocks = blocks;
            this.ingotsOrGems = ingotsOrGems;
            this.nuggets = nuggets;
            this.remainderMb = remainderMb;
            this.totalMb = totalMb;
        }

        public boolean hasBrokenRemainder() {
            return kind != UnitKind.BUCKET && remainderMb > 0;
        }
    }

    private SmelteryFluidFormatter() { }

    public static int computePurgeableRemainder(FluidStack stack) {
        if (stack == null || stack.amount <= 0) {
            return 0;
        }
        Breakdown b = analyze(stack.amount, detectUnitKind(stack));
        return b.hasBrokenRemainder() ? b.remainderMb : 0;
    }

    public static int computeFillPercent(int usedMb, int capacityMb) {
        if (capacityMb <= 0) {
            return 0;
        }
        return Math.max(0, Math.min(999, Math.round((usedMb * 100.0F) / capacityMb)));
    }

    public static String formatTankSummary(int usedMb, int capacityMb) {
        return String.format(java.util.Locale.ROOT, "%d%% (%.1f/%.1fB)",
            computeFillPercent(usedMb, capacityMb), usedMb / 1000.0F, capacityMb / 1000.0F);
    }

    public static UnitKind detectUnitKind(FluidStack stack) {
        if (stack == null || stack.getFluid() == null) {
            return UnitKind.BUCKET;
        }
        return detectUnitKind(stack.getFluid().getName());
    }

    public static UnitKind detectUnitKind(String fluidName) {
        if (fluidName == null || fluidName.isEmpty()) {
            return UnitKind.BUCKET;
        }
        String lower = fluidName.toLowerCase();
        if ("emerald".equals(lower) || "diamond".equals(lower) || lower.contains("gem")) {
            return UnitKind.GEM;
        }
        if ("water".equals(lower) || "lava".equals(lower) || "milk".equals(lower)
                || "glass".equals(lower) || "obsidian".equals(lower) || "clay".equals(lower)
                || "blood".equals(lower) || "blueslime".equals(lower) || "purpleslime".equals(lower)
                || "searedstone".equals(lower) || "stone".equals(lower) || "dirt".equals(lower)) {
            return UnitKind.BUCKET;
        }
        return UnitKind.METAL;
    }

    public static Breakdown analyze(int amountMb, UnitKind kind) {
        if (amountMb <= 0) {
            return new Breakdown(kind, 0, 0, 0, 0, 0);
        }
        if (kind == UnitKind.METAL) {
            int rem = amountMb;
            int blocks = rem / BLOCK_MB;
            rem %= BLOCK_MB;
            int ingots = rem / INGOT_MB;
            rem %= INGOT_MB;
            int nuggets = rem / NUGGET_MB;
            rem %= NUGGET_MB;
            return new Breakdown(kind, blocks, ingots, nuggets, rem, amountMb);
        }
        if (kind == UnitKind.GEM) {
            int rem = amountMb;
            int blocks = rem / GEM_BLOCK_MB;
            rem %= GEM_BLOCK_MB;
            int gems = rem / GEM_MB;
            rem %= GEM_MB;
            return new Breakdown(kind, blocks, gems, 0, rem, amountMb);
        }
        int blocks = amountMb / BUCKET_MB;
        int rem = amountMb % BUCKET_MB;
        return new Breakdown(kind, blocks, 0, 0, rem, amountMb);
    }

    public static String formatCompact(Breakdown b) {
        StringBuilder sb = new StringBuilder();
        if (b.kind == UnitKind.METAL) {
            appendPart(sb, b.blocks, "B");
            appendPart(sb, b.ingotsOrGems, "I");
            appendPart(sb, b.nuggets, "N");
            if (b.remainderMb > 0 || sb.length() == 0) {
                if (sb.length() > 0) sb.append(' ');
                sb.append('+').append(b.remainderMb).append("mB");
            }
            return sb.toString();
        }
        if (b.kind == UnitKind.GEM) {
            appendPart(sb, b.blocks, "B");
            appendPart(sb, b.ingotsOrGems, "G");
            if (b.remainderMb > 0 || sb.length() == 0) {
                if (sb.length() > 0) sb.append(' ');
                sb.append('+').append(b.remainderMb).append("mB");
            }
            return sb.toString();
        }
        appendPart(sb, b.blocks, "Bk");
        if (b.remainderMb > 0 || sb.length() == 0) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(b.remainderMb).append("mB");
        }
        return sb.toString();
    }

    private static void appendPart(StringBuilder sb, int value, String suffix) {
        if (value <= 0) return;
        if (sb.length() > 0) sb.append(' ');
        sb.append(value).append(suffix);
    }
}
