package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.EmbossLimitMod;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import slimeknights.tconstruct.library.smeltery.SmelteryTank;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.smeltery.tileentity.TileSmeltery;

@SideOnly(Side.CLIENT)
public class GuiSearedMonitorController extends GuiContainer {
    public static final ResourceLocation GUI_TEXTURE =
        new ResourceLocation(EmbossLimitMod.MOD_ID, "textures/gui/seared_monitor_controller.png");

    private static final int GUI_W = 246;
    private static final int GUI_H = 186;

    // Top-left tank/lava bar & pagination
    private static final int BAR_X = 9;
    private static final int BAR_Y = 22;
    private static final int BAR_W = 60;
    private static final int BAR_H = 14;

    private static final int PAGE_PREV_X = 72;
    private static final int PAGE_NEXT_X = 106;
    private static final int PAGE_BTN_Y = 22;
    private static final int PAGE_BTN_W = 12;
    private static final int PAGE_BTN_H = 14;

    // Vertical visual Smeltery tank interior
    private static final int TANK_X = 25;
    private static final int TANK_Y = 43;
    private static final int TANK_W = 66;
    private static final int TANK_H = 98;
    private static final int FLUIDS_PER_PAGE = 8;

    // Right station cards (Casting Table & Casting Basin)
    private static final int TABLE_CARD_X = 124;
    private static final int BASIN_CARD_X = 183;
    private static final int CARD_Y = 22;
    private static final int CARD_W = 54;
    private static final int CARD_H = 54;

    // Selected fluid slot
    private static final int OUT_SLOT_X = 124;
    private static final int OUT_SLOT_Y = 84;

    // 4 square action buttons
    private static final int BTN_Y = 114;
    private static final int BTN_SIZE = 26;
    private static final int BTN_1X_X = 124;
    private static final int BTN_4X_X = 153;
    private static final int BTN_MAX_X = 182;
    private static final int BTN_AUTO_X = 211;

    // Bottom Alloy Guard bar
    private static final int SHIELD_X = 9;
    private static final int SHIELD_Y = 150;
    private static final int SHIELD_SIZE = 28;
    private static final int ALLOY_PANEL_X = 40;
    private static final int ALLOY_PANEL_Y = 150;
    private static final int ALLOY_PANEL_W = 197;
    private static final int ALLOY_PANEL_H = 28;

    private final TileSearedMonitorController tile;
    private final ContainerSearedMonitorController container;
    private final ItemStack tableStack;
    private final ItemStack basinStack;

    private int fluidPage = 0;
    private int selectedAlloyIndex = 0;

    public GuiSearedMonitorController(TileSearedMonitorController tile) {
        super(new ContainerSearedMonitorController(tile));
        this.tile = tile;
        this.container = (ContainerSearedMonitorController) this.inventorySlots;
        this.xSize = GUI_W;
        this.ySize = GUI_H;
        this.tableStack = TinkerSmeltery.castingBlock != null
            ? new ItemStack(TinkerSmeltery.castingBlock, 1, 0) : ItemStack.EMPTY;
        this.basinStack = TinkerSmeltery.castingBlock != null
            ? new ItemStack(TinkerSmeltery.castingBlock, 1, 1) : ItemStack.EMPTY;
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
        this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
        int left = this.guiLeft;
        int top = this.guiTop;
        drawTexturedModalRect(left, top, 0, 0, GUI_W, GUI_H);

        TileSmeltery smeltery = tile.getMasterSmeltery();
        boolean isConnected = container.connected == 1 && smeltery != null && smeltery.isActive();
        SmelteryTank tank = isConnected ? smeltery.getTank() : null;
        int usedMb = tank != null ? tank.getFluidAmount() : 0;
        int capMb = tank != null ? tank.getCapacity() : 0;
        List<FluidStack> fluids = getFluids(smeltery);
        int maxPage = Math.max(0, (fluids.size() - 1) / FLUIDS_PER_PAGE);
        if (fluidPage > maxPage) fluidPage = maxPage;

        // 1. Top-left fill/lava progress bar
        if (capMb > 0 && usedMb > 0) {
            int fillW = Math.min(BAR_W - 2, Math.max(1, Math.round(((BAR_W - 2) * Math.min(usedMb, capMb)) / (float) capMb)));
            drawFluidSpriteRect(FluidRegistry.LAVA, null, left + BAR_X + 1, top + BAR_Y + 1, fillW, BAR_H - 2, 0xFFFF6E1A);
            this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        }

        // 2. Pagination arrow buttons (< 1/1 >)
        drawArrowButton(left + PAGE_PREV_X, top + PAGE_BTN_Y, true, fluidPage > 0, mouseX, mouseY);
        drawArrowButton(left + PAGE_NEXT_X, top + PAGE_BTN_Y, false, fluidPage < maxPage, mouseX, mouseY);

        // 3. Vertical Smeltery fluid tank layers
        List<FluidBand> bands = computeFluidBands(fluids, capMb, left, top);
        String pinned = tile.getPinnedFluidName();
        for (FluidBand band : bands) {
            int fallbackCol = getOpaqueFluidColor(band.fluid);
            drawFluidSpriteRect(band.fluid.getFluid(), band.fluid, band.x, band.y, band.w, band.h, fallbackCol);
            boolean isPinned = pinned != null && pinned.equals(band.fluid.getFluid().getName());
            boolean hovered = isInRect(mouseX, mouseY, band.x, band.y, band.w, band.h);
            if (isPinned) {
                drawOutlineRect(band.x, band.y, band.w, band.h, 0xFFFFE066);
            } else if (hovered) {
                drawOutlineRect(band.x, band.y, band.w, band.h, 0xAAFFFFFF);
            }
        }
        this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

        // 4. Right station filter cards (Casting Tables & Casting Basins)
        SmelteryCastCoordinator.TargetFilter filter = tile.getTargetFilter();
        boolean tablesActive = filter == SmelteryCastCoordinator.TargetFilter.BOTH
            || filter == SmelteryCastCoordinator.TargetFilter.TABLES_ONLY;
        boolean basinsActive = filter == SmelteryCastCoordinator.TargetFilter.BOTH
            || filter == SmelteryCastCoordinator.TargetFilter.BASINS_ONLY;

        drawStationCard(left + TABLE_CARD_X, top + CARD_Y, tableStack, tablesActive, mouseX, mouseY);
        drawStationCard(left + BASIN_CARD_X, top + CARD_Y, basinStack, basinsActive, mouseX, mouseY);

        // 5. Selected / Output fluid ingot icon inside slot (124, 84)
        FluidStack outputFluid = resolveOutputFluid(fluids);
        this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
        if (outputFluid != null) {
            setGlColorFromArgb(getOpaqueFluidColor(outputFluid));
        } else {
            GlStateManager.color(0.55F, 0.55F, 0.55F, 1.0F);
        }
        drawTexturedModalRect(left + OUT_SLOT_X + 4, top + OUT_SLOT_Y + 4, 0, 220, 16, 16);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

        // 6. Four 26x26 action buttons: [1x] [4x] [Max/Stop] [Auto]
        drawSquareButton(left + BTN_1X_X, top + BTN_Y, isConnected, false, false, mouseX, mouseY);
        drawTexturedModalRect(left + BTN_1X_X + 5, top + BTN_Y + 3, 0, 220, 16, 16);

        drawSquareButton(left + BTN_4X_X, top + BTN_Y, isConnected, false, false, mouseX, mouseY);
        drawTexturedModalRect(left + BTN_4X_X + 5, top + BTN_Y + 3, 0, 220, 16, 16);

        boolean hasPending = container.pendingCasts > 0;
        drawSquareButton(left + BTN_MAX_X, top + BTN_Y, isConnected || hasPending, false, hasPending, mouseX, mouseY);
        drawTexturedModalRect(left + BTN_MAX_X + 5, top + BTN_Y + 2, 20, 220, 16, 16);

        boolean autoOn = tile.isAutoPour();
        drawSquareButton(left + BTN_AUTO_X, top + BTN_Y, isConnected, false, false, mouseX, mouseY);
        drawTexturedModalRect(left + BTN_AUTO_X + 4, top + BTN_Y + 5, 40, 220, 16, 16);
        // LED in top-right corner of Auto button
        int autoLedU = !isConnected ? 116 : (autoOn ? 100 : 108);
        drawTexturedModalRect(left + BTN_AUTO_X + 19, top + BTN_Y + 3, autoLedU, 220, 5, 5);

        // 7. Bottom Alloy Guard shield button (28x28)
        boolean guardOn = tile.isAlloyGuardActive();
        boolean shieldHover = isInRect(mouseX, mouseY, left + SHIELD_X, top + SHIELD_Y, SHIELD_SIZE, SHIELD_SIZE);
        int sBorder = shieldHover ? 0xFF1D2D3D : 0xFF121316;
        int sHi = shieldHover ? 0xFFA8C6E0 : 0xFF755C4E;
        int sLo = shieldHover ? 0xFF3B5978 : 0xFF5A473D;
        int sFill = shieldHover ? 0xFF4F677D : 0xFF32353B;
        drawBevelBox(left + SHIELD_X, top + SHIELD_Y, SHIELD_SIZE, SHIELD_SIZE, sBorder, sHi, sLo, sFill);
        this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        drawTexturedModalRect(left + SHIELD_X + 6, top + SHIELD_Y + 6, guardOn ? 60 : 80, 220, 16, 16);

        // Alloy cycle & allow mini controls inside bottom bar (leaving hazard stripes visible at x=223..234)
        List<SmelteryAlloyDetector.DetectedAlloy> alloys = getDetectedAlloys(smeltery);
        SmelteryAlloyDetector.DetectedAlloy selectedAlloy = getSelectedAlloy(alloys);
        if (alloys.size() > 1) {
            drawMiniInlineButton(left + 148, top + ALLOY_PANEL_Y + 2, 11, 11, "<", true, false, mouseX, mouseY);
            drawMiniInlineButton(left + 160, top + ALLOY_PANEL_Y + 2, 11, 11, ">", true, false, mouseX, mouseY);
        }
        if (guardOn && selectedAlloy != null && selectedAlloy.readyInTank) {
            drawMiniInlineButton(left + 174, top + ALLOY_PANEL_Y + 2, 46, 11,
                I18n.format("gui.embosslimit.monitor_allow_short"), true, true, mouseX, mouseY);
        }

        // 8. Header status LED (Connected green / Disconnected red)
        this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        String statusWord = I18n.format(isConnected
            ? "gui.embosslimit.monitor_connected"
            : "gui.embosslimit.monitor_disconnected");
        int sw = this.fontRenderer.getStringWidth(statusWord);
        int ledX = left + GUI_W - 10 - sw - 8;
        drawTexturedModalRect(ledX, top + 9, isConnected ? 100 : 108, 220, 5, 5);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        // Header title
        String title = I18n.format("gui.embosslimit.monitor_title");
        this.fontRenderer.drawStringWithShadow(title, 9, 8, 0xFFEAECEF);

        TileSmeltery smeltery = tile.getMasterSmeltery();
        boolean isConnected = container.connected == 1 && smeltery != null && smeltery.isActive();

        // Header Connected / Disconnected text
        String statusWord = I18n.format(isConnected
            ? "gui.embosslimit.monitor_connected"
            : "gui.embosslimit.monitor_disconnected");
        int sw = this.fontRenderer.getStringWidth(statusWord);
        this.fontRenderer.drawStringWithShadow(statusWord, GUI_W - 10 - sw, 8, isConnected ? 0xFF66EE72 : 0xFFFF6B6B);

        // Tank fill percent centered in top-left bar
        SmelteryTank tank = isConnected ? smeltery.getTank() : null;
        int usedMb = tank != null ? tank.getFluidAmount() : 0;
        int capMb = tank != null ? tank.getCapacity() : 0;
        int pct = capMb > 0 ? SmelteryFluidFormatter.computeFillPercent(usedMb, capMb) : 0;
        String pctStr = pct + "%";
        int pctW = this.fontRenderer.getStringWidth(pctStr);
        this.fontRenderer.drawStringWithShadow(pctStr, BAR_X + (BAR_W - pctW) / 2, BAR_Y + 3, 0xFFFFFF);

        // Page counter (1/1)
        List<FluidStack> fluids = getFluids(smeltery);
        int maxPage = Math.max(0, (fluids.size() - 1) / FLUIDS_PER_PAGE);
        if (fluidPage > maxPage) fluidPage = maxPage;
        String pageStr = (fluidPage + 1) + "/" + (maxPage + 1);
        int pw = this.fontRenderer.getStringWidth(pageStr);
        this.fontRenderer.drawStringWithShadow(pageStr, 85 + (20 - pw) / 2, PAGE_BTN_Y + 3, 0xFFD4D8E0);

        // Empty / disconnected tank message
        if (!isConnected) {
            String msg = this.fontRenderer.trimStringToWidth(I18n.format("gui.embosslimit.monitor_disconnected"), TANK_W - 4);
            int mw = this.fontRenderer.getStringWidth(msg);
            this.fontRenderer.drawString(msg, TANK_X + (TANK_W - mw) / 2, TANK_Y + 45, 0x90949E);
        } else if (fluids.isEmpty()) {
            String msg = this.fontRenderer.trimStringToWidth(I18n.format("gui.embosslimit.monitor_empty_tank"), TANK_W - 4);
            int mw = this.fontRenderer.getStringWidth(msg);
            this.fontRenderer.drawString(msg, TANK_X + (TANK_W - mw) / 2, TANK_Y + 45, 0x90949E);
        }

        // Station card counts (4/4, 2/2)
        String tablesCount = container.readyTables + "/" + container.totalTables;
        int tw = this.fontRenderer.getStringWidth(tablesCount);
        this.fontRenderer.drawStringWithShadow(tablesCount, TABLE_CARD_X + (CARD_W - tw) / 2, CARD_Y + CARD_H - 12, 0xFFEAECEF);

        String basinsCount = container.readyBasins + "/" + container.totalBasins;
        int bw = this.fontRenderer.getStringWidth(basinsCount);
        this.fontRenderer.drawStringWithShadow(basinsCount, BASIN_CARD_X + (CARD_W - bw) / 2, CARD_Y + CARD_H - 12, 0xFFEAECEF);

        // Selected fluid name next to ingot slot
        FluidStack outFluid = resolveOutputFluid(fluids);
        String outName = outFluid != null
            ? outFluid.getLocalizedName()
            : I18n.format("gui.embosslimit.monitor_none");
        String trimmedOut = this.fontRenderer.trimStringToWidth(outName, 82);
        int outY = container.pendingCasts > 0 ? OUT_SLOT_Y + 4 : OUT_SLOT_Y + 8;
        this.fontRenderer.drawStringWithShadow(trimmedOut, OUT_SLOT_X + 29, outY, outFluid != null ? 0xFFF0F2F6 : 0xFF8C929C);
        if (container.pendingCasts > 0) {
            String pending = I18n.format("gui.embosslimit.monitor_pending", container.pendingCasts);
            this.fontRenderer.drawStringWithShadow(this.fontRenderer.trimStringToWidth(pending, 82),
                OUT_SLOT_X + 29, OUT_SLOT_Y + 14, 0xFFFFD266);
        }

        // Button captions: 1x, 4x, Max / Stop
        this.fontRenderer.drawStringWithShadow("1x", BTN_1X_X + 12, BTN_Y + 16, isConnected ? 0xFFFFFF : 0x90949E);
        this.fontRenderer.drawStringWithShadow("4x", BTN_4X_X + 12, BTN_Y + 16, isConnected ? 0xFFFFFF : 0x90949E);

        String maxLabel = container.pendingCasts > 0
            ? I18n.format("gui.embosslimit.monitor_stop_short")
            : I18n.format("gui.embosslimit.monitor_max");
        int mlw = this.fontRenderer.getStringWidth(maxLabel);
        this.fontRenderer.drawStringWithShadow(maxLabel, BTN_MAX_X + (BTN_SIZE - mlw) / 2, BTN_Y + 16,
            (isConnected || container.pendingCasts > 0) ? 0xFFFFFF : 0x90949E);

        // Bottom Alloy Guard text
        boolean guardOn = tile.isAlloyGuardActive();
        String guardLabel = I18n.format(guardOn ? "gui.embosslimit.monitor_guard_on" : "gui.embosslimit.monitor_guard_off");
        this.fontRenderer.drawStringWithShadow(guardLabel, ALLOY_PANEL_X + 5, ALLOY_PANEL_Y + 4, guardOn ? 0xFF72F07A : 0xFFB0B6C0);

        List<SmelteryAlloyDetector.DetectedAlloy> alloys = getDetectedAlloys(smeltery);
        SmelteryAlloyDetector.DetectedAlloy selected = getSelectedAlloy(alloys);
        if (selected == null) {
            this.fontRenderer.drawString(
                this.fontRenderer.trimStringToWidth(I18n.format("gui.embosslimit.monitor_no_alloys"), ALLOY_PANEL_W - 22),
                ALLOY_PANEL_X + 5, ALLOY_PANEL_Y + 16, 0x9EA6B2);
        } else {
            String warnKey = guardOn && selected.readyInTank
                ? "gui.embosslimit.monitor_alloy_held"
                : "gui.embosslimit.monitor_alloy_warn";
            String prefix = alloys.size() > 1 ? "[" + (selectedAlloyIndex + 1) + "/" + alloys.size() + "] " : "";
            String msg = prefix + I18n.format(warnKey, selected.ingredientsSummary, selected.resultLocalizedName);
            int msgCol = guardOn ? 0xFFFFD066 : 0xFFFF7070;
            this.fontRenderer.drawStringWithShadow(this.fontRenderer.trimStringToWidth(msg, ALLOY_PANEL_W - 22),
                ALLOY_PANEL_X + 5, ALLOY_PANEL_Y + 16, msgCol);
        }
    }

    private void drawTooltips(int mouseX, int mouseY) {
        int left = this.guiLeft;
        int top = this.guiTop;
        TileSmeltery smeltery = tile.getMasterSmeltery();
        boolean isConnected = container.connected == 1 && smeltery != null && smeltery.isActive();
        SmelteryTank tank = isConnected ? smeltery.getTank() : null;

        // Top-left capacity / thermal tooltip
        if (isInRect(mouseX, mouseY, left + BAR_X, top + BAR_Y, BAR_W, BAR_H)) {
            List<String> lines = new ArrayList<String>();
            if (tank != null) {
                int usedMb = tank.getFluidAmount();
                int capMb = tank.getCapacity();
                int pct = SmelteryFluidFormatter.computeFillPercent(usedMb, capMb);
                lines.add(TextFormatting.AQUA + I18n.format("gui.embosslimit.monitor_tank_tip", usedMb, capMb, pct));
                lines.add(TextFormatting.GOLD + I18n.format("gui.embosslimit.monitor_thermal",
                    container.temperature, container.fuel > 0 ? "OK" : "0"));
            } else {
                lines.add(TextFormatting.RED + I18n.format("gui.embosslimit.monitor_no_smeltery"));
            }
            drawHoveringText(lines, mouseX, mouseY);
            return;
        }

        // Hovered fluid band in vertical tank
        List<FluidStack> fluids = getFluids(smeltery);
        int capMb = tank != null ? tank.getCapacity() : 0;
        FluidBand hoveredBand = findFluidBandAt(computeFluidBands(fluids, capMb, left, top), mouseX, mouseY);
        if (hoveredBand != null) {
            FluidStack fs = hoveredBand.fluid;
            SmelteryFluidFormatter.Breakdown b = SmelteryFluidFormatter.analyze(
                fs.amount, SmelteryFluidFormatter.detectUnitKind(fs));
            List<String> tip = new ArrayList<String>();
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

        // Station filter cards tooltip
        if (isInRect(mouseX, mouseY, left + TABLE_CARD_X, top + CARD_Y, CARD_W, CARD_H)
                || isInRect(mouseX, mouseY, left + BASIN_CARD_X, top + CARD_Y, CARD_W, CARD_H)) {
            List<String> tip = new ArrayList<String>();
            tip.add(TextFormatting.GOLD + filterLabel(tile.getTargetFilter()));
            tip.add(TextFormatting.GRAY + I18n.format("gui.embosslimit.monitor_stations",
                container.readyTables, container.totalTables, container.readyBasins, container.totalBasins));
            tip.add(TextFormatting.YELLOW + I18n.format("gui.embosslimit.monitor_filter_hint"));
            drawHoveringText(tip, mouseX, mouseY);
            return;
        }

        // Auto Pour button tooltip
        if (isInRect(mouseX, mouseY, left + BTN_AUTO_X, top + BTN_Y, BTN_SIZE, BTN_SIZE)) {
            String autoText = I18n.format(tile.isAutoPour()
                ? "gui.embosslimit.monitor_auto_on" : "gui.embosslimit.monitor_auto_off");
            drawHoveringText(Collections.singletonList((tile.isAutoPour() ? TextFormatting.GREEN : TextFormatting.GRAY) + autoText),
                mouseX, mouseY);
            return;
        }

        // Max / Stop button tooltip
        if (isInRect(mouseX, mouseY, left + BTN_MAX_X, top + BTN_Y, BTN_SIZE, BTN_SIZE)) {
            String txt = container.pendingCasts > 0
                ? TextFormatting.RED + I18n.format("gui.embosslimit.monitor_stop_batch")
                : TextFormatting.AQUA + I18n.format("gui.embosslimit.monitor_max");
            drawHoveringText(Collections.singletonList(txt), mouseX, mouseY);
            return;
        }

        // Alloy bar hover tooltip
        SmelteryAlloyDetector.DetectedAlloy selected = getSelectedAlloy(getDetectedAlloys(smeltery));
        if (selected != null && isInRect(mouseX, mouseY,
                left + ALLOY_PANEL_X, top + ALLOY_PANEL_Y, ALLOY_PANEL_W, ALLOY_PANEL_H)) {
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
        boolean isConnected = container.connected == 1 && smeltery != null && smeltery.isActive();
        SmelteryTank tank = isConnected ? smeltery.getTank() : null;
        int capMb = tank != null ? tank.getCapacity() : 0;
        List<FluidStack> fluids = getFluids(smeltery);
        int maxPage = Math.max(0, (fluids.size() - 1) / FLUIDS_PER_PAGE);
        List<FluidBand> bands = computeFluidBands(fluids, capMb, left, top);

        // Shift + Right-Click on a fluid band purges broken remainder
        if (mouseButton == 1 && isShiftKeyDown()) {
            FluidBand clicked = findFluidBandAt(bands, mouseX, mouseY);
            if (clicked != null && SmelteryFluidFormatter.computePurgeableRemainder(clicked.fluid) > 0) {
                ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                    ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_PURGE_REMAINDER,
                    0, clicked.fluid.getFluid().getName());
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

        // Click on vertical tank fluid band (pin / unpin)
        FluidBand clicked = findFluidBandAt(bands, mouseX, mouseY);
        if (clicked != null) {
            String name = clicked.fluid.getFluid().getName();
            String nextPin = name.equals(tile.getPinnedFluidName()) ? "" : name;
            ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_SET_PIN, 0, nextPin);
            return;
        }

        // Station cards cycle target filter
        if (isInRect(mouseX, mouseY, left + TABLE_CARD_X, top + CARD_Y, CARD_W, CARD_H)
                || isInRect(mouseX, mouseY, left + BASIN_CARD_X, top + CARD_Y, CARD_W, CARD_H)) {
            ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_CYCLE_FILTER, 0, "");
            return;
        }

        // 4 Square action buttons
        if (isConnected) {
            if (isInRect(mouseX, mouseY, left + BTN_1X_X, top + BTN_Y, BTN_SIZE, BTN_SIZE)) {
                ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                    ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_BATCH_POUR, 1, "");
                return;
            }
            if (isInRect(mouseX, mouseY, left + BTN_4X_X, top + BTN_Y, BTN_SIZE, BTN_SIZE)) {
                ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                    ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_BATCH_POUR, 4, "");
                return;
            }
            if (isInRect(mouseX, mouseY, left + BTN_AUTO_X, top + BTN_Y, BTN_SIZE, BTN_SIZE)) {
                ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                    ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_TOGGLE_AUTO, 0, "");
                return;
            }
        }
        if (isInRect(mouseX, mouseY, left + BTN_MAX_X, top + BTN_Y, BTN_SIZE, BTN_SIZE)) {
            if (container.pendingCasts > 0) {
                ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                    ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_CANCEL_BATCH, 0, "");
            } else if (isConnected) {
                ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                    ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_BATCH_POUR, -1, "");
            }
            return;
        }

        // Alloy Guard shield toggle
        if (isInRect(mouseX, mouseY, left + SHIELD_X, top + SHIELD_Y, SHIELD_SIZE, SHIELD_SIZE)) {
            ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_TOGGLE_GUARD, 0, "");
            return;
        }

        // Alloy cycle & selective allow
        List<SmelteryAlloyDetector.DetectedAlloy> alloys = getDetectedAlloys(smeltery);
        if (alloys.size() > 1) {
            if (isInRect(mouseX, mouseY, left + 148, top + ALLOY_PANEL_Y + 2, 11, 11)) {
                selectedAlloyIndex = (selectedAlloyIndex - 1 + alloys.size()) % alloys.size();
                return;
            }
            if (isInRect(mouseX, mouseY, left + 160, top + ALLOY_PANEL_Y + 2, 11, 11)) {
                selectedAlloyIndex = (selectedAlloyIndex + 1) % alloys.size();
                return;
            }
        }
        SmelteryAlloyDetector.DetectedAlloy selected = getSelectedAlloy(alloys);
        if (selected != null && tile.isAlloyGuardActive() && selected.readyInTank
                && isInRect(mouseX, mouseY, left + 174, top + ALLOY_PANEL_Y + 2, 46, 11)) {
            ToggleTillingMessage.sendMonitorAction(tile.getPos(),
                ToggleTillingMessage.SmelteryMonitorActionMessage.ACTION_ALLOW_ALLOY, 0, selected.resultFluidName);
        }
    }

    private void drawStationCard(int x, int y, ItemStack iconStack, boolean active, int mouseX, int mouseY) {
        boolean hovered = isInRect(mouseX, mouseY, x, y, CARD_W, CARD_H);
        int border = active ? 0xFF36B844 : (hovered ? 0xFF6E8AA3 : 0xFF141518);
        int hi = active ? 0xFF62DE6E : (hovered ? 0xFFA8C6E0 : 0xFF565B64);
        int lo = active ? 0xFF1F6626 : 0xFF1B1D21;
        int fill = hovered ? 0xFF3B434E : 0xFF2B2E34;
        drawBevelBox(x, y, CARD_W, CARD_H, border, hi, lo, fill);

        if (!iconStack.isEmpty()) {
            GlStateManager.pushMatrix();
            RenderHelper.enableGUIStandardItemLighting();
            GlStateManager.enableDepth();
            GlStateManager.translate(x + 11.0F, y + 6.0F, 50.0F);
            GlStateManager.scale(2.0F, 2.0F, 1.0F);
            this.itemRender.renderItemAndEffectIntoGUI(iconStack, 0, 0);
            RenderHelper.disableStandardItemLighting();
            GlStateManager.popMatrix();
            GlStateManager.disableLighting();
        }
    }

    private void drawSquareButton(int x, int y, boolean enabled, boolean activeGreen, boolean dangerRed,
            int mouseX, int mouseY) {
        this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        boolean hovered = enabled && isInRect(mouseX, mouseY, x, y, BTN_SIZE, BTN_SIZE);
        int u;
        if (!enabled) {
            u = 84;
        } else if (dangerRed) {
            u = 112;
        } else if (activeGreen) {
            u = 56;
        } else if (hovered) {
            u = 28;
        } else {
            u = 0;
        }
        drawTexturedModalRect(x, y, u, 190, BTN_SIZE, BTN_SIZE);
    }

    private void drawArrowButton(int x, int y, boolean leftArrow, boolean enabled, int mouseX, int mouseY) {
        this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        boolean hovered = enabled && isInRect(mouseX, mouseY, x, y, PAGE_BTN_W, PAGE_BTN_H);
        int u;
        if (!enabled) {
            u = 196;
        } else if (leftArrow) {
            u = hovered ? 154 : 140;
        } else {
            u = hovered ? 182 : 168;
        }
        drawTexturedModalRect(x, y, u, 190, PAGE_BTN_W, PAGE_BTN_H);
    }

    private void drawMiniInlineButton(int x, int y, int w, int h, String label, boolean enabled, boolean accentGreen,
            int mouseX, int mouseY) {
        boolean hovered = enabled && isInRect(mouseX, mouseY, x, y, w, h);
        int border = accentGreen ? 0xFF1F5C24 : (hovered ? 0xFF3B5978 : 0xFF3A3A3A);
        int fill = accentGreen ? (hovered ? 0xFF47A64F : 0xFF36853D) : (hovered ? 0xFFB4CBE0 : 0xFF8C8C8C);
        Gui.drawRect(x, y, x + w, y + h, border);
        Gui.drawRect(x + 1, y + 1, x + w - 1, y + h - 1, fill);
        String trimmed = this.fontRenderer.trimStringToWidth(label, w - 2);
        int tw = this.fontRenderer.getStringWidth(trimmed);
        this.fontRenderer.drawStringWithShadow(trimmed, x + (w - tw) / 2, y + 2, 0xFFFFFF);
    }

    private static void drawBevelBox(int x, int y, int w, int h, int outer, int hi, int lo, int fill) {
        Gui.drawRect(x, y, x + w, y + h, outer);
        Gui.drawRect(x + 1, y + 1, x + w - 1, y + h - 1, fill);
        Gui.drawRect(x + 1, y + 1, x + w - 2, y + 2, hi);
        Gui.drawRect(x + 1, y + 1, x + 2, y + h - 2, hi);
        Gui.drawRect(x + 2, y + h - 2, x + w - 1, y + h - 1, lo);
        Gui.drawRect(x + w - 2, y + 2, x + w - 1, y + h - 1, lo);
    }

    private static void drawOutlineRect(int x, int y, int w, int h, int color) {
        Gui.drawRect(x, y, x + w, y + 1, color);
        Gui.drawRect(x, y + h - 1, x + w, y + h, color);
        Gui.drawRect(x, y, x + 1, y + h, color);
        Gui.drawRect(x + w - 1, y, x + w, y + h, color);
    }

    private void drawFluidSpriteRect(Fluid fluid, FluidStack stack, int x, int y, int w, int h, int fallbackColor) {
        if (w <= 0 || h <= 0) return;
        TextureAtlasSprite sprite = null;
        if (fluid != null) {
            ResourceLocation still = stack != null ? fluid.getStill(stack) : fluid.getStill();
            if (still != null) {
                sprite = Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(still.toString());
            }
        }
        if (sprite == null) {
            Gui.drawRect(x, y, x + w, y + h, fallbackColor);
            return;
        }
        this.mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        int color = (fluid != null && stack != null) ? fluid.getColor(stack)
            : (fluid != null ? fluid.getColor() : 0xFFFFFFFF);
        if ((color & 0xFF000000) == 0) {
            color |= 0xFF000000;
        }
        setGlColorFromArgb(color);

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        float minU = sprite.getMinU();
        float maxU = sprite.getMaxU();
        float minV = sprite.getMinV();
        float maxV = sprite.getMaxV();

        for (int ty = 0; ty < h; ty += 16) {
            int drawH = Math.min(16, h - ty);
            float v2 = minV + (maxV - minV) * (drawH / 16.0F);
            for (int tx = 0; tx < w; tx += 16) {
                int drawW = Math.min(16, w - tx);
                float u2 = minU + (maxU - minU) * (drawW / 16.0F);
                int dx = x + tx;
                int dy = y + ty;
                buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
                buf.pos(dx, dy + drawH, this.zLevel).tex(minU, v2).endVertex();
                buf.pos(dx + drawW, dy + drawH, this.zLevel).tex(u2, v2).endVertex();
                buf.pos(dx + drawW, dy, this.zLevel).tex(u2, minV).endVertex();
                buf.pos(dx, dy, this.zLevel).tex(minU, minV).endVertex();
                tess.draw();
            }
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private List<FluidBand> computeFluidBands(List<FluidStack> allFluids, int tankCapacity, int left, int top) {
        if (allFluids == null || allFluids.isEmpty()) return Collections.emptyList();
        int start = fluidPage * FLUIDS_PER_PAGE;
        int end = Math.min(allFluids.size(), start + FLUIDS_PER_PAGE);
        if (start >= end) return Collections.emptyList();

        List<FluidStack> visible = new ArrayList<FluidStack>(end - start);
        int visibleTotalMb = 0;
        for (int i = start; i < end; i++) {
            FluidStack fs = allFluids.get(i);
            if (fs != null && fs.getFluid() != null && fs.amount > 0) {
                visible.add(fs);
                visibleTotalMb += fs.amount;
            }
        }
        if (visible.isEmpty()) return Collections.emptyList();

        int refMb = Math.max(tankCapacity, Math.max(1, visibleTotalMb));
        int[] heights = new int[visible.size()];
        int sumH = 0;
        for (int i = 0; i < visible.size(); i++) {
            int h = Math.round((TANK_H * visible.get(i).amount) / (float) refMb);
            if (h < 7) h = 7;
            heights[i] = h;
            sumH += h;
        }
        // Clamp total stack height to TANK_H if min-height clamping overflowed
        while (sumH > TANK_H) {
            int maxIdx = -1;
            int maxVal = 0;
            for (int i = 0; i < heights.length; i++) {
                if (heights[i] > maxVal) {
                    maxVal = heights[i];
                    maxIdx = i;
                }
            }
            if (maxIdx < 0 || heights[maxIdx] <= 1) break;
            heights[maxIdx]--;
            sumH--;
        }

        List<FluidBand> bands = new ArrayList<FluidBand>(visible.size());
        int cursorBottom = top + TANK_Y + TANK_H;
        for (int i = 0; i < visible.size(); i++) {
            int h = heights[i];
            int y = cursorBottom - h;
            bands.add(new FluidBand(visible.get(i), left + TANK_X, y, TANK_W, h));
            cursorBottom = y;
        }
        return bands;
    }

    private static FluidBand findFluidBandAt(List<FluidBand> bands, int mouseX, int mouseY) {
        for (FluidBand band : bands) {
            if (isInRect(mouseX, mouseY, band.x, band.y, band.w, band.h)) {
                return band;
            }
        }
        return null;
    }

    private FluidStack resolveOutputFluid(List<FluidStack> fluids) {
        if (fluids == null || fluids.isEmpty()) return null;
        String pinned = tile.getPinnedFluidName();
        if (pinned != null && !pinned.isEmpty()) {
            for (FluidStack fs : fluids) {
                if (fs != null && fs.getFluid() != null && pinned.equals(fs.getFluid().getName())) {
                    return fs;
                }
            }
        }
        return fluids.get(0);
    }

    private SmelteryAlloyDetector.DetectedAlloy getSelectedAlloy(List<SmelteryAlloyDetector.DetectedAlloy> alloys) {
        if (alloys.isEmpty()) {
            selectedAlloyIndex = 0;
            return null;
        }
        if (selectedAlloyIndex >= alloys.size()) {
            selectedAlloyIndex = alloys.size() - 1;
        }
        return alloys.get(selectedAlloyIndex);
    }

    private static int getOpaqueFluidColor(FluidStack fs) {
        if (fs == null || fs.getFluid() == null) return 0xFFFFFFFF;
        int col = fs.getFluid().getColor(fs);
        if ((col & 0xFF000000) == 0) col |= 0xFF000000;
        return col;
    }

    private static void setGlColorFromArgb(int argb) {
        float a = ((argb >>> 24) & 0xFF) / 255.0F;
        float r = ((argb >>> 16) & 0xFF) / 255.0F;
        float g = ((argb >>> 8) & 0xFF) / 255.0F;
        float b = (argb & 0xFF) / 255.0F;
        GlStateManager.color(r, g, b, a <= 0.0F ? 1.0F : a);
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

    private static final class FluidBand {
        final FluidStack fluid;
        final int x;
        final int y;
        final int w;
        final int h;

        FluidBand(FluidStack fluid, int x, int y, int w, int h) {
            this.fluid = fluid;
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
        }
    }
}
