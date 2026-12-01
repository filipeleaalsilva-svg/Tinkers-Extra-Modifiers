package br.filipe.embosslimit.tconstruct;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Mouse;
import slimeknights.tconstruct.library.smeltery.SmelteryTank;
import slimeknights.tconstruct.smeltery.tileentity.TileSmeltery;

@SideOnly(Side.CLIENT)
public class GuiSearedMonitorController extends GuiContainer {
    private static final int GUI_W = 256;
    private static final int GUI_H = 206;

    private static final int TANK_BAR_X = 8;
    private static final int TANK_BAR_Y = 23;
    private static final int TANK_BAR_W = 96;
    private static final int TANK_BAR_H = 12;

    private static final int PAGE_PREV_X = 106;
    private static final int PAGE_NEXT_X = 134;
    private static final int PAGE_BTN_Y = 23;
    private static final int PAGE_BTN_W = 12;
    private static final int PAGE_BTN_H = 12;

    private static final int FLUID_LIST_X = 8;
    private static final int FLUID_LIST_Y = 38;
    private static final int FLUID_ROW_W = 138;
    private static final int FLUID_ROW_H = 20;
    private static final int FLUID_ROW_STEP = 21;
    private static final int FLUIDS_PER_PAGE = 5;

    private static final int CTRL_X = 152;
    private static final int CTRL_W = 96;

    private static final int ALLOY_BAR_X = 8;
    private static final int ALLOY_BAR_Y = 150;
    private static final int ALLOY_BAR_W = 240;
    private static final int ALLOY_BAR_H = 48;

    private final TileSearedMonitorController tile;
    private final ContainerSearedMonitorController container;
    private int fluidPage = 0;
    private int selectedAlloyIndex = 0;

    public GuiSearedMonitorController(TileSearedMonitorController tile) {
        super(new ContainerSearedMonitorController(tile));
        this.tile = tile;
        this.container = (ContainerSearedMonitorController) this.inventorySlots;
        this.xSize = GUI_W;
        this.ySize = GUI_H;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        drawTooltips(mouseX, mouseY);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            List<FluidStack> fluids = getFluids(tile.getMasterSmeltery());
            int maxPage = Math.max(0, (fluids.size() - 1) / FLUIDS_PER_PAGE);
            if (maxPage > 0) {
                if (wheel < 0 && fluidPage < maxPage) {
                    fluidPage++;
                } else if (wheel > 0 && fluidPage > 0) {
                    fluidPage--;
                }
            }
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        int left = this.guiLeft;
        int top = this.guiTop;

        // Main dark seared panel
        Gui.drawRect(left, top, left + GUI_W, top + GUI_H, 0xFF1B1B1F);
        Gui.drawRect(left + 1, top + 1, left + GUI_W - 1, top + GUI_H - 1, 0xFF2B2B31);
        Gui.drawRect(left + 3, top + 3, left + GUI_W - 3, top + GUI_H - 3, 0xFF212126);

        // Header bar
        Gui.drawRect(left + 4, top + 4, left + GUI_W - 4, top + 20, 0xFF16161A);

        // Left panel (Fluid List)
        Gui.drawRect(left + FLUID_LIST_X - 1, top + FLUID_LIST_Y - 1,
            left + FLUID_LIST_X + FLUID_ROW_W + 1, top + FLUID_LIST_Y + FLUIDS_PER_PAGE * FLUID_ROW_STEP + 1, 0xFF141418);

        // Right panel (Cast Control)
        Gui.drawRect(left + CTRL_X - 1, top + TANK_BAR_Y - 1,
            left + CTRL_X + CTRL_W + 1, top + 144, 0xFF141418);

        // Bottom Alloy Guard bar
        Gui.drawRect(left + ALLOY_BAR_X, top + ALLOY_BAR_Y,
            left + ALLOY_BAR_X + ALLOY_BAR_W, top + ALLOY_BAR_Y + ALLOY_BAR_H, 0xFF141418);

        TileSmeltery smeltery = tile.getMasterSmeltery();
        SmelteryTank tank = (smeltery != null && smeltery.isActive()) ? smeltery.getTank() : null;
        int usedMb = tank != null ? tank.getFluidAmount() : 0;
        int capMb = tank != null ? tank.getCapacity() : 0;

        // Tank capacity bar
        Gui.drawRect(left + TANK_BAR_X, top + TANK_BAR_Y,
            left + TANK_BAR_X + TANK_BAR_W, top + TANK_BAR_Y + TANK_BAR_H, 0xFF3A3A44);
        Gui.drawRect(left + TANK_BAR_X + 1, top + TANK_BAR_Y + 1,
            left + TANK_BAR_X + TANK_BAR_W - 1, top + TANK_BAR_Y + TANK_BAR_H - 1, 0xFF121216);
        if (capMb > 0 && usedMb > 0) {
            int pct = SmelteryFluidFormatter.computeFillPercent(usedMb, capMb);
            int fillW = Math.min(TANK_BAR_W - 2, Math.round(((TANK_BAR_W - 2) * Math.min(usedMb, capMb)) / (float) capMb));
            int fillColor = pct > 95 ? 0xFF8F3232 : (pct > 75 ? 0xFF8A6D1F : 0xFF2E6B40);
            Gui.drawRect(left + TANK_BAR_X + 1, top + TANK_BAR_Y + 1,
                left + TANK_BAR_X + 1 + fillW, top + TANK_BAR_Y + TANK_BAR_H - 1, fillColor);
        }

        List<FluidStack> fluids = getFluids(smeltery);
        int maxPage = Math.max(0, (fluids.size() - 1) / FLUIDS_PER_PAGE);
        if (fluidPage > maxPage) fluidPage = maxPage;

        // Pagination buttons
        drawButton(left + PAGE_PREV_X, top + PAGE_BTN_Y, PAGE_BTN_W, PAGE_BTN_H, "<", fluidPage > 0, false, mouseX, mouseY);
        drawButton(left + PAGE_NEXT_X, top + PAGE_BTN_Y, PAGE_BTN_W, PAGE_BTN_H, ">", fluidPage < maxPage, false, mouseX, mouseY);

        String pinned = tile.getPinnedFluidName();
        int totalRefMb = Math.max(capMb, Math.max(1, usedMb));
        int start = fluidPage * FLUIDS_PER_PAGE;
        for (int i = 0; i < FLUIDS_PER_PAGE && start + i < fluids.size(); i++) {
            FluidStack fs = fluids.get(start + i);
            if (fs == null || fs.getFluid() == null) continue;
            int rx = left + FLUID_LIST_X + 1;
            int ry = top + FLUID_LIST_Y + 1 + i * FLUID_ROW_STEP;
            boolean isPinned = pinned != null && pinned.equals(fs.getFluid().getName());
            boolean hovered = isInRect(mouseX, mouseY, rx, ry, FLUID_ROW_W - 2, FLUID_ROW_H);

            int border = isPinned ? 0xFFD4A024 : (hovered ? 0xFF6B6B7A : 0xFF34343D);
            int bg = isPinned ? 0xFF3A3018 : (hovered ? 0xFF33333B : 0xFF25252B);
            Gui.drawRect(rx, ry, rx + FLUID_ROW_W - 2, ry + FLUID_ROW_H, border);
            Gui.drawRect(rx + 1, ry + 1, rx + FLUID_ROW_W - 3, ry + FLUID_ROW_H - 1, bg);

            int fluidColor = fs.getFluid().getColor(fs);
            if ((fluidColor & 0xFF000000) == 0) {
                fluidColor |= 0xFF000000;
            }

            // Proportional fluid bar behind text
            int maxBarW = FLUID_ROW_W - 11;
            int propW = Math.max(2, Math.min(maxBarW, Math.round((maxBarW * fs.amount) / (float) totalRefMb)));
            int barTint = blendRgb(bg, fluidColor, 0.25F);
            Gui.drawRect(rx + 8, ry + 1, rx + 8 + propW, ry + FLUID_ROW_H - 1, barTint);

            // Color swatch
            Gui.drawRect(rx + 3, ry + 3, rx + 7, ry + FLUID_ROW_H - 3, fluidColor);
        }

        // Control buttons
        drawButton(left + CTRL_X + 4, top + 52, CTRL_W - 8, 14,
            filterLabel(tile.getTargetFilter()), true, false, mouseX, mouseY);

        drawButton(left + CTRL_X + 4, top + 70, 26, 15, "1x", container.connected == 1, false, mouseX, mouseY);
        drawButton(left + CTRL_X + 34, top + 70, 26, 15, "4x", container.connected == 1, false, mouseX, mouseY);
        drawButton(left + CTRL_X + 64, top + 70, 28, 15,
            I18n.format("gui.embosslimit.monitor_max"), container.connected == 1, false, mouseX, mouseY);

        boolean autoOn = tile.isAutoPour();
        String autoText = I18n.format(autoOn ? "gui.embosslimit.monitor_auto_on" : "gui.embosslimit.monitor_auto_off");
        drawButton(left + CTRL_X + 4, top + 89, CTRL_W - 8, 15, autoText, container.connected == 1, autoOn, mouseX, mouseY);

        if (container.pendingCasts > 0) {
            drawButton(left + CTRL_X + 4, top + 120, CTRL_W - 8, 14,
                I18n.format("gui.embosslimit.monitor_stop_batch"), true, false, mouseX, mouseY);
        }

        // Alloy Guard toggle button
        boolean guardOn = tile.isAlloyGuardActive();
        String guardLabel = I18n.format(guardOn ? "gui.embosslimit.monitor_guard_on" : "gui.embosslimit.monitor_guard_off");
        drawButton(left + ALLOY_BAR_X + 4, top + ALLOY_BAR_Y + 4, 98, 14, guardLabel, true, guardOn, mouseX, mouseY);

        List<SmelteryAlloyDetector.DetectedAlloy> alloys = getDetectedAlloys(smeltery);
        if (selectedAlloyIndex >= alloys.size()) {
            selectedAlloyIndex = Math.max(0, alloys.size() - 1);
        }
        if (alloys.size() > 1) {
            drawButton(left + ALLOY_BAR_X + 106, top + ALLOY_BAR_Y + 4, 12, 14, "<", true, false, mouseX, mouseY);
            drawButton(left + ALLOY_BAR_X + 120, top + ALLOY_BAR_Y + 4, 12, 14, ">", true, false, mouseX, mouseY);
        }

        SmelteryAlloyDetector.DetectedAlloy selectedAlloy = alloys.isEmpty() ? null : alloys.get(selectedAlloyIndex);
        if (guardOn && selectedAlloy != null && selectedAlloy.readyInTank) {
            drawButton(left + ALLOY_BAR_X + 136, top + ALLOY_BAR_Y + 4, 100, 14,
                I18n.format("gui.embosslimit.monitor_allow_one", selectedAlloy.resultLocalizedName),
                true, false, mouseX, mouseY);
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format("gui.embosslimit.monitor_title");
        this.fontRenderer.drawStringWithShadow(title, 8, 8, 0xFFE6C875);

        TileSmeltery smeltery = tile.getMasterSmeltery();
        boolean isConnected = container.connected == 1 && smeltery != null;

        String statusRight = isConnected
            ? I18n.format("gui.embosslimit.monitor_thermal", container.temperature, container.fuel > 0 ? "OK" : "0")
            : I18n.format("gui.embosslimit.monitor_disconnected");
        int statusColor = isConnected ? 0xFF77DD77 : 0xFFFF6B6B;
        int rw = this.fontRenderer.getStringWidth(statusRight);
        this.fontRenderer.drawStringWithShadow(statusRight, GUI_W - 8 - rw, 8, statusColor);

        // Tank capacity text
        SmelteryTank tank = isConnected ? smeltery.getTank() : null;
        int usedMb = tank != null ? tank.getFluidAmount() : 0;
        int capMb = tank != null ? tank.getCapacity() : 0;
        String tankText = this.fontRenderer.trimStringToWidth(
            SmelteryFluidFormatter.formatTankSummary(usedMb, capMb), TANK_BAR_W - 4);
        int ttw = this.fontRenderer.getStringWidth(tankText);
        this.fontRenderer.drawStringWithShadow(tankText,
            TANK_BAR_X + (TANK_BAR_W - ttw) / 2, TANK_BAR_Y + 2, 0xFFEAEAEA);

        List<FluidStack> fluids = getFluids(smeltery);
        int maxPage = Math.max(0, (fluids.size() - 1) / FLUIDS_PER_PAGE);
        if (fluidPage > maxPage) fluidPage = maxPage;
        String pageLabel = (fluidPage + 1) + "/" + (maxPage + 1);
        int pw = this.fontRenderer.getStringWidth(pageLabel);
        this.fontRenderer.drawString(pageLabel, 118 + (16 - pw) / 2, PAGE_BTN_Y + 2, 0xFFB8C0CC);

        // Fluids list text
        if (!isConnected) {
            this.fontRenderer.drawString(I18n.format("gui.embosslimit.monitor_no_smeltery"),
                FLUID_LIST_X + 6, FLUID_LIST_Y + 40, 0xFF888888);
        } else if (fluids.isEmpty()) {
            this.fontRenderer.drawString(I18n.format("gui.embosslimit.monitor_empty_tank"),
                FLUID_LIST_X + 6, FLUID_LIST_Y + 40, 0xFF888888);
        } else {
            String pinned = tile.getPinnedFluidName();
            int start = fluidPage * FLUIDS_PER_PAGE;
            for (int i = 0; i < FLUIDS_PER_PAGE && start + i < fluids.size(); i++) {
                FluidStack fs = fluids.get(start + i);
                if (fs == null || fs.getFluid() == null) continue;
                int ry = FLUID_LIST_Y + 1 + i * FLUID_ROW_STEP;
                boolean isPinned = pinned != null && pinned.equals(fs.getFluid().getName());
                String namePrefix = isPinned ? "* " : "";
                String fluidTitle = this.fontRenderer.trimStringToWidth(namePrefix + fs.getLocalizedName(), FLUID_ROW_W - 14);
                this.fontRenderer.drawStringWithShadow(fluidTitle, FLUID_LIST_X + 10, ry + 2,
                    isPinned ? 0xFFFFD866 : 0xFFEAEAEA);

                SmelteryFluidFormatter.Breakdown b = SmelteryFluidFormatter.analyze(
                    fs.amount, SmelteryFluidFormatter.detectUnitKind(fs));
                String sub = SmelteryFluidFormatter.formatCompact(b);
                int subColor = b.hasBrokenRemainder() ? 0xFFFFAA55 : 0xFF9FB3C8;
                this.fontRenderer.drawString(sub, FLUID_LIST_X + 10, ry + 11, subColor);
            }
        }

        // Control panel text
        String pinnedDisplay = I18n.format("gui.embosslimit.monitor_none");
        if (tile.getPinnedFluidName() != null && !fluids.isEmpty()) {
            for (FluidStack fs : fluids) {
                if (fs != null && fs.getFluid() != null && tile.getPinnedFluidName().equals(fs.getFluid().getName())) {
                    pinnedDisplay = fs.getLocalizedName();
                    break;
                }
            }
        } else if (!fluids.isEmpty() && fluids.get(0) != null) {
            pinnedDisplay = fluids.get(0).getLocalizedName();
        }
        String pinLine = this.fontRenderer.trimStringToWidth(
            I18n.format("gui.embosslimit.monitor_out", pinnedDisplay), CTRL_W - 6);
        this.fontRenderer.drawString(pinLine, CTRL_X + 4, 27, 0xFFD8D8E0);

        String stationsLine = I18n.format("gui.embosslimit.monitor_stations",
            container.readyTables, container.totalTables, container.readyBasins, container.totalBasins);
        this.fontRenderer.drawString(stationsLine, CTRL_X + 4, 39, 0xFF9FB3C8);

        if (container.pendingCasts > 0) {
            String pendingLine = I18n.format("gui.embosslimit.monitor_pending", container.pendingCasts);
            this.fontRenderer.drawString(pendingLine, CTRL_X + 4, 108, 0xFFFFD866);
        }

        // Bottom alloy info line
        List<SmelteryAlloyDetector.DetectedAlloy> alloys = getDetectedAlloys(smeltery);
        if (alloys.isEmpty()) {
            this.fontRenderer.drawString(I18n.format("gui.embosslimit.monitor_no_alloys"),
                ALLOY_BAR_X + 6, ALLOY_BAR_Y + 25, 0xFF889999);
        } else {
            if (selectedAlloyIndex >= alloys.size()) {
                selectedAlloyIndex = Math.max(0, alloys.size() - 1);
            }
            SmelteryAlloyDetector.DetectedAlloy selected = alloys.get(selectedAlloyIndex);
            String warnKey = tile.isAlloyGuardActive() && selected.readyInTank
                ? "gui.embosslimit.monitor_alloy_held"
                : "gui.embosslimit.monitor_alloy_warn";
            String prefix = alloys.size() > 1 ? "[" + (selectedAlloyIndex + 1) + "/" + alloys.size() + "] " : "";
            String msg = prefix + I18n.format(warnKey, selected.ingredientsSummary, selected.resultLocalizedName);
            String trimmed = this.fontRenderer.trimStringToWidth(msg, ALLOY_BAR_W - 12);
            int color = tile.isAlloyGuardActive() ? 0xFFFFCC66 : 0xFFFF6B6B;
            this.fontRenderer.drawString(trimmed, ALLOY_BAR_X + 6, ALLOY_BAR_Y + 25, color);
        }
    }

    private void drawTooltips(int mouseX, int mouseY) {
        TileSmeltery smeltery = tile.getMasterSmeltery();
        SmelteryTank tank = (smeltery != null && smeltery.isActive()) ? smeltery.getTank() : null;
        if (tank != null && isInRect(mouseX, mouseY,
                this.guiLeft + TANK_BAR_X, this.guiTop + TANK_BAR_Y, TANK_BAR_W, TANK_BAR_H)) {
            int usedMb = tank.getFluidAmount();
            int capMb = tank.getCapacity();
            int pct = SmelteryFluidFormatter.computeFillPercent(usedMb, capMb);
            drawHoveringText(Collections.singletonList(
                TextFormatting.AQUA + I18n.format("gui.embosslimit.monitor_tank_tip", usedMb, capMb, pct)),
                mouseX, mouseY);
            return;
        }

        List<FluidStack> fluids = getFluids(smeltery);
        int start = fluidPage * FLUIDS_PER_PAGE;
        for (int i = 0; i < FLUIDS_PER_PAGE && start + i < fluids.size(); i++) {
            FluidStack fs = fluids.get(start + i);
            if (fs == null || fs.getFluid() == null) continue;
            int rx = this.guiLeft + FLUID_LIST_X + 1;
            int ry = this.guiTop + FLUID_LIST_Y + 1 + i * FLUID_ROW_STEP;
            if (isInRect(mouseX, mouseY, rx, ry, FLUID_ROW_W - 2, FLUID_ROW_H)) {
                SmelteryFluidFormatter.Breakdown b = SmelteryFluidFormatter.analyze(
                    fs.amount, SmelteryFluidFormatter.detectUnitKind(fs));
                List<String> tip = new ArrayList<>();
                tip.add(TextFormatting.GOLD + fs.getLocalizedName() + TextFormatting.GRAY + " (" + fs.amount + " mB)");
                tip.add(TextFormatting.AQUA + SmelteryFluidFormatter.formatCompact(b));
                if (b.hasBrokenRemainder()) {
                    tip.add(TextFormatting.YELLOW + I18n.format("gui.embosslimit.monitor_remainder_tip", b.remainderMb));
                    tip.add(TextFormatting.GOLD + I18n.format("gui.embosslimit.monitor_purge_hint", b.remainderMb));
                }
                tip.add(TextFormatting.GREEN + I18n.format("gui.embosslimit.monitor_click_pin"));
                drawHoveringText(tip, mouseX, mouseY);
                return;
            }
        }

        List<SmelteryAlloyDetector.DetectedAlloy> alloys = getDetectedAlloys(smeltery);
        if (!alloys.isEmpty() && isInRect(mouseX, mouseY,
                this.guiLeft + ALLOY_BAR_X + 4, this.guiTop + ALLOY_BAR_Y + 22, ALLOY_BAR_W - 8, 22)) {
            if (selectedAlloyIndex >= alloys.size()) {
                selectedAlloyIndex = Math.max(0, alloys.size() - 1);
            }
            SmelteryAlloyDetector.DetectedAlloy selected = alloys.get(selectedAlloyIndex);
            String warnKey = tile.isAlloyGuardActive() && selected.readyInTank
                ? "gui.embosslimit.monitor_alloy_held"
                : "gui.embosslimit.monitor_alloy_warn";
            drawHoveringText(Collections.singletonList(
                TextFormatting.YELLOW + I18n.format(warnKey, selected.ingredientsSummary, selected.resultLocalizedName)),
                mouseX, mouseY);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);

        int left = this.guiLeft;
        int top = this.guiTop;
        TileSmeltery smeltery = tile.getMasterSmeltery();
        List<FluidStack> fluids = getFluids(smeltery);
        int maxPage = Math.max(0, (fluids.size() - 1) / FLUIDS_PER_PAGE);

        // Shift + Right-Click on a fluid row purges broken remainder
        if (mouseButton == 1 && isShiftKeyDown()) {
            int start = fluidPage * FLUIDS_PER_PAGE;
            for (int i = 0; i < FLUIDS_PER_PAGE && start + i < fluids.size(); i++) {
                FluidStack fs = fluids.get(start + i);
                if (fs == null || fs.getFluid() == null) continue;
                int rx = left + FLUID_LIST_X + 1;
                int ry = top + FLUID_LIST_Y + 1 + i * FLUID_ROW_STEP;
                if (isInRect(mouseX, mouseY, rx, ry, FLUID_ROW_W - 2, FLUID_ROW_H)) {
                    if (SmelteryFluidFormatter.computePurgeableRemainder(fs) > 0) {
                        ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                            ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_PURGE_REMAINDER,
                            0, fs.getFluid().getName());
                    }
                    return;
                }
            }
            return;
        }

        if (mouseButton != 0) return;

        // Pagination buttons
        if (fluidPage > 0 && isInRect(mouseX, mouseY, left + PAGE_PREV_X, top + PAGE_BTN_Y, PAGE_BTN_W, PAGE_BTN_H)) {
            fluidPage--;
            return;
        }
        if (fluidPage < maxPage && isInRect(mouseX, mouseY, left + PAGE_NEXT_X, top + PAGE_BTN_Y, PAGE_BTN_W, PAGE_BTN_H)) {
            fluidPage++;
            return;
        }

        // Fluid rows (pin/unpin)
        int start = fluidPage * FLUIDS_PER_PAGE;
        for (int i = 0; i < FLUIDS_PER_PAGE && start + i < fluids.size(); i++) {
            FluidStack fs = fluids.get(start + i);
            if (fs == null || fs.getFluid() == null) continue;
            int rx = left + FLUID_LIST_X + 1;
            int ry = top + FLUID_LIST_Y + 1 + i * FLUID_ROW_STEP;
            if (isInRect(mouseX, mouseY, rx, ry, FLUID_ROW_W - 2, FLUID_ROW_H)) {
                String name = fs.getFluid().getName();
                String nextPin = name.equals(tile.getPinnedFluidName()) ? "" : name;
                ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                    ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_SET_PIN, 0, nextPin);
                return;
            }
        }

        // Filter button
        if (isInRect(mouseX, mouseY, left + CTRL_X + 4, top + 52, CTRL_W - 8, 14)) {
            ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_CYCLE_FILTER, 0, "");
            return;
        }
        // Batch buttons & Auto Pour
        if (container.connected == 1) {
            if (isInRect(mouseX, mouseY, left + CTRL_X + 4, top + 70, 26, 15)) {
                ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                    ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_BATCH_POUR, 1, "");
                return;
            }
            if (isInRect(mouseX, mouseY, left + CTRL_X + 34, top + 70, 26, 15)) {
                ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                    ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_BATCH_POUR, 4, "");
                return;
            }
            if (isInRect(mouseX, mouseY, left + CTRL_X + 64, top + 70, 28, 15)) {
                ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                    ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_BATCH_POUR, -1, "");
                return;
            }
            if (isInRect(mouseX, mouseY, left + CTRL_X + 4, top + 89, CTRL_W - 8, 15)) {
                ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                    ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_TOGGLE_AUTO, 0, "");
                return;
            }
        }

        // Stop Batch button
        if (container.pendingCasts > 0 && isInRect(mouseX, mouseY, left + CTRL_X + 4, top + 120, CTRL_W - 8, 14)) {
            ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_CANCEL_BATCH, 0, "");
            return;
        }

        // Alloy Guard toggle
        if (isInRect(mouseX, mouseY, left + ALLOY_BAR_X + 4, top + ALLOY_BAR_Y + 4, 98, 14)) {
            ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_TOGGLE_GUARD, 0, "");
            return;
        }

        // Alloy cycle buttons & selective alloy release
        List<SmelteryAlloyDetector.DetectedAlloy> alloys = getDetectedAlloys(smeltery);
        if (alloys.size() > 1) {
            if (isInRect(mouseX, mouseY, left + ALLOY_BAR_X + 106, top + ALLOY_BAR_Y + 4, 12, 14)) {
                selectedAlloyIndex = (selectedAlloyIndex - 1 + alloys.size()) % alloys.size();
                return;
            }
            if (isInRect(mouseX, mouseY, left + ALLOY_BAR_X + 120, top + ALLOY_BAR_Y + 4, 12, 14)) {
                selectedAlloyIndex = (selectedAlloyIndex + 1) % alloys.size();
                return;
            }
        }

        if (!alloys.isEmpty()) {
            if (selectedAlloyIndex >= alloys.size()) {
                selectedAlloyIndex = Math.max(0, alloys.size() - 1);
            }
            SmelteryAlloyDetector.DetectedAlloy selected = alloys.get(selectedAlloyIndex);
            if (tile.isAlloyGuardActive() && selected.readyInTank
                    && isInRect(mouseX, mouseY, left + ALLOY_BAR_X + 136, top + ALLOY_BAR_Y + 4, 100, 14)) {
                ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                    ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_ALLOW_ALLOY, 0, selected.resultFluidName);
            }
        }
    }

    private void drawButton(int x, int y, int w, int h, String label, boolean enabled, boolean active,
            int mouseX, int mouseY) {
        boolean hovered = enabled && isInRect(mouseX, mouseY, x, y, w, h);
        int border = active ? 0xFF4FA85A : (hovered ? 0xFF8C8C9E : 0xFF444450);
        int bg = active ? 0xFF234D29 : (hovered ? 0xFF3B3B46 : (enabled ? 0xFF2C2C34 : 0xFF1F1F24));
        Gui.drawRect(x, y, x + w, y + h, border);
        Gui.drawRect(x + 1, y + 1, x + w - 1, y + h - 1, bg);
        String trimmed = this.fontRenderer.trimStringToWidth(label, Math.max(4, w - 4));
        int tw = this.fontRenderer.getStringWidth(trimmed);
        int textColor = enabled ? (active ? 0xFFB8FFB8 : 0xFFEAEAEA) : 0xFF666670;
        this.fontRenderer.drawStringWithShadow(trimmed, x + (w - tw) / 2, y + (h - 8) / 2, textColor);
    }

    private static int blendRgb(int baseArgb, int tintArgb, float ratio) {
        float inv = 1.0F - ratio;
        int r = Math.round(((baseArgb >> 16) & 0xFF) * inv + ((tintArgb >> 16) & 0xFF) * ratio);
        int g = Math.round(((baseArgb >> 8) & 0xFF) * inv + ((tintArgb >> 8) & 0xFF) * ratio);
        int b = Math.round((baseArgb & 0xFF) * inv + (tintArgb & 0xFF) * ratio);
        return 0xFF000000 | (Math.min(255, r) << 16) | (Math.min(255, g) << 8) | Math.min(255, b);
    }

    private String filterLabel(SmelteryCastCoordinator.TargetFilter filter) {
        switch (filter) {
            case TABLES_ONLY: return I18n.format("gui.embosslimit.monitor_filter_tables");
            case BASINS_ONLY: return I18n.format("gui.embosslimit.monitor_filter_basins");
            default: return I18n.format("gui.embosslimit.monitor_filter_both");
        }
    }

    private static List<FluidStack> getFluids(TileSmeltery smeltery) {
        if (smeltery == null || !smeltery.isActive()) return Collections.emptyList();
        SmelteryTank tank = smeltery.getTank();
        return tank != null ? tank.getFluids() : Collections.emptyList();
    }

    private static List<SmelteryAlloyDetector.DetectedAlloy> getDetectedAlloys(TileSmeltery smeltery) {
        if (smeltery == null || !smeltery.isActive()) return Collections.emptyList();
        return SmelteryAlloyDetector.detect(smeltery);
    }

    private static boolean isInRect(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
