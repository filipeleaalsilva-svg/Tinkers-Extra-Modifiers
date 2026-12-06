package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.EmbossLimitMod;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.library.materials.Material;
import slimeknights.tconstruct.library.tinkering.PartMaterialType;
import slimeknights.tconstruct.library.tools.IToolPart;
import slimeknights.tconstruct.library.tools.ToolCore;
import slimeknights.tconstruct.library.utils.TagUtil;

@SideOnly(Side.CLIENT)
public class GuiToolCosmeticBench extends GuiContainer {
    public static final ResourceLocation GUI_TEXTURE =
        new ResourceLocation(EmbossLimitMod.MOD_ID, "textures/gui/tool_cosmetic_bench.png");

    private static final int TAB_PARTS = 0;
    private static final int TAB_MODS = 1;
    private static final int TAB_NAME = 2;

    private static final int PREVIEW_X = 8;
    private static final int PREVIEW_Y = 46;
    private static final int PREVIEW_W = 64;
    private static final int PREVIEW_H = 52;

    private static final int APPLY_BTN_X = 7;
    private static final int APPLY_BTN_Y = 102;
    private static final int APPLY_BTN_W = 36;
    private static final int APPLY_BTN_H = 14;

    private static final int RESET_BTN_X = 44;
    private static final int RESET_BTN_Y = 102;
    private static final int RESET_BTN_W = 29;
    private static final int RESET_BTN_H = 14;

    private static final int PANEL_X = 78;
    private static final int PANEL_Y = 20;
    private static final int PANEL_W = 162;
    private static final int PANEL_H = 96;

    private static final int MATS_PER_PAGE = 4;
    private static final int MODS_PER_PAGE = 5;

    private static final int[] PALETTE_HEX = new int[] {
        0xFF1A1A1A, 0xFF0000AA, 0xFF00AA00, 0xFF00AAAA,
        0xFFAA0000, 0xFFAA00AA, 0xFFFFAA00, 0xFFAAAAAA,
        0xFF555555, 0xFF5555FF, 0xFF55FF55, 0xFF55FFFF,
        0xFFFF5555, 0xFFFF55FF, 0xFFFFFF55, 0xFFFFFFFF
    };

    private final TileToolCosmeticBench tile;
    private final InventoryPlayer playerInv;

    private int activeTab = TAB_PARTS;
    private int selectedPartIndex = 0;
    private int materialPage = 0;
    private int modifierPage = 0;

    private GuiTextField searchField;
    private GuiTextField nameField;

    private final List<Material> allMaterials = new ArrayList<Material>();
    private final Map<Integer, String> draftParts = new LinkedHashMap<Integer, String>();
    private final Set<String> draftHiddenMods = new LinkedHashSet<String>();
    private String draftName = "";
    private int draftColorIndex = ToolCosmeticLogic.COLOR_NONE;
    private boolean draftBold = false;
    private boolean draftItalic = false;
    private boolean nameDirty = false;

    private String lastToolSignature = "";

    public GuiToolCosmeticBench(InventoryPlayer playerInv, TileToolCosmeticBench tile) {
        super(new ContainerToolCosmeticBench(playerInv, tile));
        this.playerInv = playerInv;
        this.tile = tile;
        this.xSize = 248;
        this.ySize = 210;
        loadMaterialsCatalog();
    }

    private void loadMaterialsCatalog() {
        allMaterials.clear();
        for (Material mat : TinkerRegistry.getAllMaterials()) {
            if (mat == null || mat == Material.UNKNOWN || mat.isHidden()) continue;
            allMaterials.add(mat);
        }
        Collections.sort(allMaterials, new Comparator<Material>() {
            @Override
            public int compare(Material a, Material b) {
                String na = a.getLocalizedName();
                String nb = b.getLocalizedName();
                if (na == null) na = a.getIdentifier();
                if (nb == null) nb = b.getIdentifier();
                return na.compareToIgnoreCase(nb);
            }
        });
    }

    @Override
    public void initGui() {
        super.initGui();
        Keyboard.enableRepeatEvents(true);
        searchField = new GuiTextField(0, this.fontRenderer, this.guiLeft + 81, this.guiTop + 51, 130, 11);
        searchField.setMaxStringLength(32);
        searchField.setEnableBackgroundDrawing(true);

        nameField = new GuiTextField(1, this.fontRenderer, this.guiLeft + 81, this.guiTop + 34, 156, 13);
        nameField.setMaxStringLength(ToolCosmeticLogic.MAX_NAME_LENGTH);
        nameField.setEnableBackgroundDrawing(true);
        nameField.setText(draftName);

        syncDraftIfToolChanged();
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        syncDraftIfToolChanged();
        if (searchField != null) searchField.updateCursorCounter();
        if (nameField != null) nameField.updateCursorCounter();
    }

    private void syncDraftIfToolChanged() {
        ItemStack tool = tile.getToolStack();
        String sig = buildToolSignature(tool);
        if (sig.equals(lastToolSignature)) {
            return;
        }
        lastToolSignature = sig;
        draftParts.clear();
        draftHiddenMods.clear();
        selectedPartIndex = 0;
        materialPage = 0;
        modifierPage = 0;
        nameDirty = false;

        if (!ToolCosmeticLogic.isEligibleTool(tool)) {
            draftName = "";
            draftColorIndex = ToolCosmeticLogic.COLOR_NONE;
            draftBold = false;
            draftItalic = false;
            if (nameField != null) nameField.setText("");
            return;
        }

        NBTTagCompound root = tool.getTagCompound();
        draftParts.putAll(ToolCosmeticLogic.getPartOverrides(root));
        draftHiddenMods.addAll(ToolCosmeticLogic.getHiddenModifiers(root));

        if (tool.hasDisplayName()) {
            ToolCosmeticLogic.ParsedName parsed = ToolCosmeticLogic.parseFormattedName(tool.getDisplayName());
            draftName = parsed.plainText;
            draftColorIndex = parsed.colorIndex;
            draftBold = parsed.bold;
            draftItalic = parsed.italic;
        } else {
            draftName = "";
            draftColorIndex = ToolCosmeticLogic.COLOR_NONE;
            draftBold = false;
            draftItalic = false;
        }
        if (nameField != null) {
            nameField.setText(draftName);
        }
    }

    private static String buildToolSignature(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return "";
        String itemName = stack.getItem().getRegistryName() != null
            ? stack.getItem().getRegistryName().toString() : stack.getItem().getClass().getName();
        String tagStr = stack.getTagCompound() != null ? stack.getTagCompound().toString() : "";
        return itemName + "|" + stack.getMetadata() + "|" + tagStr;
    }

    private List<Material> getFilteredMaterials() {
        String query = searchField != null ? searchField.getText().trim().toLowerCase(Locale.ROOT) : "";
        if (query.isEmpty()) {
            return allMaterials;
        }
        List<Material> filtered = new ArrayList<Material>();
        for (Material mat : allMaterials) {
            String loc = mat.getLocalizedName();
            String id = mat.getIdentifier();
            if ((loc != null && loc.toLowerCase(Locale.ROOT).contains(query))
                    || (id != null && id.toLowerCase(Locale.ROOT).contains(query))) {
                filtered.add(mat);
            }
        }
        return filtered;
    }

    private ItemStack buildPreviewStack() {
        ItemStack tool = tile.getToolStack();
        if (!ToolCosmeticLogic.isEligibleTool(tool)) return ItemStack.EMPTY;
        ItemStack preview = tool.copy();
        NBTTagCompound root = preview.getTagCompound();
        if (root == null) {
            root = new NBTTagCompound();
            preview.setTagCompound(root);
        }
        ToolCosmeticLogic.applyVisualOverrides(root, draftParts, draftHiddenMods);
        if (nameDirty) {
            ToolCosmeticLogic.applyFormattedName(preview, draftName, draftColorIndex, draftBold, draftItalic);
        }
        return preview;
    }

    private int getPartCount(ItemStack tool) {
        if (!ToolCosmeticLogic.isEligibleTool(tool)) return 0;
        return ((ToolCore) tool.getItem()).getRequiredComponents().size();
    }

    private String getPartLabel(ItemStack tool, int index) {
        if (ToolCosmeticLogic.isEligibleTool(tool)) {
            List<PartMaterialType> components = ((ToolCore) tool.getItem()).getRequiredComponents();
            if (index >= 0 && index < components.size()) {
                Set<IToolPart> parts = components.get(index).getPossibleParts();
                if (parts != null && !parts.isEmpty()) {
                    IToolPart first = parts.iterator().next();
                    if (first instanceof Item) {
                        String name = ((Item) first).getItemStackDisplayName(new ItemStack((Item) first));
                        if (name != null && !name.isEmpty()) {
                            return name;
                        }
                    }
                }
            }
        }
        return I18n.format("gui.embosslimit.cosmetic_part_fallback", index + 1);
    }

    private String getRealPartMaterialId(ItemStack tool, int index) {
        if (tool == null || tool.isEmpty() || tool.getTagCompound() == null) return "";
        NBTTagList mats = TagUtil.getBaseMaterialsTagList(tool.getTagCompound());
        if (index < 0 || index >= mats.tagCount()) return "";
        return mats.getStringTagAt(index);
    }

    private static String getMaterialDisplayName(String matId) {
        if (matId == null || matId.isEmpty()) return "-";
        Material mat = TinkerRegistry.getMaterial(matId);
        if (mat != null && mat != Material.UNKNOWN && mat.getLocalizedName() != null) {
            return mat.getLocalizedName();
        }
        return matId;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);
        this.drawCustomTooltips(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
        int left = this.guiLeft;
        int top = this.guiTop;
        drawTexturedModalRect(left, top, 0, 0, this.xSize, this.ySize);

        // Tabs bar
        drawTab(left + 78, top + 4, 52, 14, I18n.format("gui.embosslimit.cosmetic_tab_parts"), activeTab == TAB_PARTS, mouseX, mouseY);
        drawTab(left + 133, top + 4, 58, 14, I18n.format("gui.embosslimit.cosmetic_tab_mods"), activeTab == TAB_MODS, mouseX, mouseY);
        drawTab(left + 194, top + 4, 46, 14, I18n.format("gui.embosslimit.cosmetic_tab_name"), activeTab == TAB_NAME, mouseX, mouseY);

        // Preview frame
        drawBox(left + PREVIEW_X, top + PREVIEW_Y, PREVIEW_W, PREVIEW_H, 0xFF3E4452, 0xFF1A1D24);

        // Right panel frame
        drawBox(left + PANEL_X, top + PANEL_Y, PANEL_W, PANEL_H, 0xFF3E4452, 0xFF1E2129);

        ItemStack tool = tile.getToolStack();
        boolean hasTool = ToolCosmeticLogic.isEligibleTool(tool);
        boolean hasPigment = tile.hasPigment();
        boolean pendingChanges = hasTool && hasPendingChanges(tool);
        boolean canReset = hasTool && (ToolCosmeticLogic.hasAnyCustomization(tool) || pendingChanges);

        // Apply and Reset buttons
        boolean canApply = hasTool && pendingChanges && hasPigment;
        drawActionButton(left + APPLY_BTN_X, top + APPLY_BTN_Y, APPLY_BTN_W, APPLY_BTN_H,
            I18n.format("gui.embosslimit.cosmetic_apply"), canApply, hasTool && pendingChanges && !hasPigment, mouseX, mouseY);
        drawActionButton(left + RESET_BTN_X, top + RESET_BTN_Y, RESET_BTN_W, RESET_BTN_H,
            I18n.format("gui.embosslimit.cosmetic_reset"), canReset, false, mouseX, mouseY);

        if (hasTool) {
            renderPreviewTool(left, top);
            if (activeTab == TAB_PARTS) {
                drawPartsTab(left, top, tool, mouseX, mouseY);
            } else if (activeTab == TAB_MODS) {
                drawModifiersTab(left, top, tool, mouseX, mouseY);
            } else if (activeTab == TAB_NAME) {
                drawNameTab(left, top, mouseX, mouseY);
            }
        }
    }

    private void renderPreviewTool(int left, int top) {
        ItemStack preview = buildPreviewStack();
        if (preview.isEmpty()) return;
        GlStateManager.pushMatrix();
        RenderHelper.enableGUIStandardItemLighting();
        GlStateManager.enableDepth();
        GlStateManager.translate(left + PREVIEW_X + 8.0F, top + PREVIEW_Y + 2.0F, 50.0F);
        GlStateManager.scale(3.0F, 3.0F, 1.0F);
        this.itemRender.renderItemAndEffectIntoGUI(preview, 0, 0);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.popMatrix();
    }

    private void drawPartsTab(int left, int top, ItemStack tool, int mouseX, int mouseY) {
        int partCount = getPartCount(tool);
        if (partCount <= 0) return;
        if (selectedPartIndex >= partCount) selectedPartIndex = 0;

        // Part chips row (y = 22..35)
        int chipGap = 2;
        int availW = PANEL_W - 6;
        int chipW = Math.max(24, (availW - chipGap * (partCount - 1)) / partCount);
        for (int i = 0; i < partCount; i++) {
            int cx = left + PANEL_X + 3 + i * (chipW + chipGap);
            int cy = top + 22;
            boolean selected = (i == selectedPartIndex);
            boolean overridden = draftParts.containsKey(i);
            boolean hovered = isInside(mouseX, mouseY, cx, cy, chipW, 13);
            int border = selected ? 0xFFE0B45A : (overridden ? 0xFF4CA8B8 : 0xFF454B59);
            int bg = selected ? 0xFF4A3D28 : (hovered ? 0xFF333845 : 0xFF262A34);
            drawBox(cx, cy, chipW, 13, border, bg);
            String label = "P" + (i + 1) + (overridden ? "*" : "");
            int tw = this.fontRenderer.getStringWidth(label);
            this.fontRenderer.drawStringWithShadow(label, cx + (chipW - tw) / 2, cy + 3,
                selected ? 0xFFFFF0A0 : (overridden ? 0xFF88E8F8 : 0xFFD0D4DC));
        }

        // Selected part label + quick actions (y = 37..48)
        String partName = getPartLabel(tool, selectedPartIndex);
        String trimmedPart = this.fontRenderer.trimStringToWidth(partName, 84);
        this.fontRenderer.drawStringWithShadow(trimmedPart, left + 81, top + 39, 0xFFE6E6E6);

        drawMiniButton(left + 167, top + 37, 34, 11, I18n.format("gui.embosslimit.cosmetic_orig"),
            draftParts.containsKey(selectedPartIndex), mouseX, mouseY);
        drawMiniButton(left + 203, top + 37, 34, 11, I18n.format("gui.embosslimit.cosmetic_all"),
            draftParts.containsKey(selectedPartIndex), mouseX, mouseY);

        // Search box + pagination
        if (searchField != null) {
            searchField.drawTextBox();
        }
        List<Material> filtered = getFilteredMaterials();
        int maxPage = Math.max(0, (filtered.size() - 1) / MATS_PER_PAGE);
        if (materialPage > maxPage) materialPage = maxPage;

        drawMiniButton(left + 214, top + 51, 11, 11, "<", materialPage > 0, mouseX, mouseY);
        drawMiniButton(left + 226, top + 51, 11, 11, ">", materialPage < maxPage, mouseX, mouseY);

        // Material list (4 rows at y = 65..115)
        String currentOverride = draftParts.get(selectedPartIndex);
        String realMat = getRealPartMaterialId(tool, selectedPartIndex);
        int start = materialPage * MATS_PER_PAGE;
        for (int i = 0; i < MATS_PER_PAGE && start + i < filtered.size(); i++) {
            Material mat = filtered.get(start + i);
            int rx = left + 81;
            int ry = top + 65 + i * 12;
            int rw = 156;
            int rh = 11;
            boolean hovered = isInside(mouseX, mouseY, rx, ry, rw, rh);
            boolean isSelected = mat.getIdentifier().equals(currentOverride);
            boolean isReal = currentOverride == null && mat.getIdentifier().equals(realMat);

            int border = isSelected ? 0xFFE0B45A : (isReal ? 0xFF4CA8B8 : (hovered ? 0xFF70788A : 0xFF333844));
            int bg = isSelected ? 0xFF4B3D24 : (hovered ? 0xFF323744 : 0xFF252932);
            drawBox(rx, ry, rw, rh, border, bg);

            // Swatch
            int swatchColor = 0xFF000000 | (mat.materialTextColor & 0xFFFFFF);
            Gui.drawRect(rx + 2, ry + 2, rx + 9, ry + 9, swatchColor);

            String loc = mat.getLocalizedName() != null ? mat.getLocalizedName() : mat.getIdentifier();
            String trimmed = this.fontRenderer.trimStringToWidth(loc, rw - 16);
            this.fontRenderer.drawStringWithShadow(trimmed, rx + 12, ry + 2,
                isSelected ? 0xFFFFF0A0 : 0xFFE4E4E4);
        }
    }

    private void drawModifiersTab(int left, int top, ItemStack tool, int mouseX, int mouseY) {
        List<String> mods = ToolCosmeticLogic.listDisplayableModifiers(tool.getTagCompound());
        int maxPage = Math.max(0, (mods.size() - 1) / MODS_PER_PAGE);
        if (modifierPage > maxPage) modifierPage = maxPage;

        drawMiniButton(left + 81, top + 23, 64, 12, I18n.format("gui.embosslimit.cosmetic_hide_all"),
            !mods.isEmpty(), mouseX, mouseY);
        drawMiniButton(left + 147, top + 23, 64, 12, I18n.format("gui.embosslimit.cosmetic_show_all"),
            !draftHiddenMods.isEmpty(), mouseX, mouseY);
        drawMiniButton(left + 214, top + 23, 11, 12, "<", modifierPage > 0, mouseX, mouseY);
        drawMiniButton(left + 226, top + 23, 11, 12, ">", modifierPage < maxPage, mouseX, mouseY);

        if (mods.isEmpty()) {
            String empty = I18n.format("gui.embosslimit.bench_no_mods");
            int tw = this.fontRenderer.getStringWidth(empty);
            this.fontRenderer.drawString(empty, left + PANEL_X + (PANEL_W - tw) / 2, top + 66, 0x888888);
            return;
        }

        int start = modifierPage * MODS_PER_PAGE;
        for (int i = 0; i < MODS_PER_PAGE && start + i < mods.size(); i++) {
            String modId = mods.get(start + i);
            boolean hidden = draftHiddenMods.contains(modId);
            int rx = left + 81;
            int ry = top + 39 + i * 15;
            int rw = 156;
            int rh = 13;
            boolean hovered = isInside(mouseX, mouseY, rx, ry, rw, rh);

            int border = hovered ? 0xFF9098AA : (hidden ? 0xFF7A3838 : 0xFF3A6A4A);
            int bg = hovered ? 0xFF343946 : (hidden ? 0xFF2E2226 : 0xFF222E27);
            drawBox(rx, ry, rw, rh, border, bg);

            String badge = hidden ? "[OFF]" : "[ON]";
            int badgeCol = hidden ? 0xFFFF7070 : 0xFF70FF90;
            this.fontRenderer.drawStringWithShadow(badge, rx + 3, ry + 3, badgeCol);

            String display = GuiModifierRemovalBench.getModifierDisplayName(modId);
            String trimmed = this.fontRenderer.trimStringToWidth(display, rw - 38);
            this.fontRenderer.drawStringWithShadow(trimmed, rx + 34, ry + 3, hidden ? 0xFFA0A0A0 : 0xFFEAEAEA);
        }
    }

    private void drawNameTab(int left, int top, int mouseX, int mouseY) {
        this.fontRenderer.drawString(I18n.format("gui.embosslimit.cosmetic_name_label"), left + 81, top + 23, 0xC8CCD4);
        if (nameField != null) {
            nameField.drawTextBox();
        }

        // Live formatted name preview
        String previewName = ToolCosmeticLogic.formatCustomName(draftName, draftColorIndex, draftBold, draftItalic);
        if (previewName.isEmpty()) {
            previewName = TextFormatting.DARK_GRAY + I18n.format("gui.embosslimit.cosmetic_name_default");
        }
        String trimmedPreview = this.fontRenderer.trimStringToWidth(previewName, 154);
        this.fontRenderer.drawStringWithShadow(trimmedPreview, left + 82, top + 51, 0xFFFFFF);

        // 16 color swatches (2 rows x 8) + default color button
        for (int i = 0; i < PALETTE_HEX.length; i++) {
            int col = i % 8;
            int row = i / 8;
            int sx = left + 81 + col * 17;
            int sy = top + 64 + row * 14;
            boolean selected = (draftColorIndex == i);
            boolean hovered = isInside(mouseX, mouseY, sx, sy, 14, 11);
            int border = selected ? 0xFFFFFFFF : (hovered ? 0xFFB0B8C8 : 0xFF3A404D);
            drawBox(sx, sy, 14, 11, border, PALETTE_HEX[i]);
        }
        // Reset color swatch ("X")
        drawMiniButton(left + 219, top + 64, 18, 25, "X", draftColorIndex != ToolCosmeticLogic.COLOR_NONE, mouseX, mouseY);

        // Style buttons
        drawToggleButton(left + 81, top + 96, 48, 14, I18n.format("gui.embosslimit.cosmetic_bold"), draftBold, mouseX, mouseY);
        drawToggleButton(left + 132, top + 96, 48, 14, I18n.format("gui.embosslimit.cosmetic_italic"), draftItalic, mouseX, mouseY);
        drawMiniButton(left + 184, top + 96, 53, 14, I18n.format("gui.embosslimit.cosmetic_clear_name"),
            !draftName.isEmpty() || draftColorIndex != ToolCosmeticLogic.COLOR_NONE || draftBold || draftItalic, mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format("gui.embosslimit.cosmetic_title");
        this.fontRenderer.drawString(this.fontRenderer.trimStringToWidth(title, 68), 8, 7, 0x404040);
        this.fontRenderer.drawString(this.playerInv.getDisplayName().getUnformattedText(), 44, 118, 0x404040);

        ItemStack tool = tile.getToolStack();
        if (!ToolCosmeticLogic.isEligibleTool(tool)) {
            String msg = I18n.format("gui.embosslimit.bench_empty");
            int tw = this.fontRenderer.getStringWidth(msg);
            this.fontRenderer.drawString(msg, PANEL_X + (PANEL_W - tw) / 2, PANEL_Y + 42, 0x9096A4);
        }
    }

    private void drawCustomTooltips(int mouseX, int mouseY) {
        int left = this.guiLeft;
        int top = this.guiTop;

        // Pigment slot empty tooltip
        if (tile.getPigmentStack().isEmpty() && isInside(mouseX, mouseY, left + 43, top + 23, 18, 18)) {
            List<String> lines = new ArrayList<String>();
            lines.add(TextFormatting.AQUA + I18n.format("gui.embosslimit.cosmetic_pigment_title"));
            lines.add(TextFormatting.GRAY + I18n.format("gui.embosslimit.cosmetic_pigment_desc"));
            drawHoveringText(lines, mouseX, mouseY);
            return;
        }

        // Apply button tooltip
        if (isInside(mouseX, mouseY, left + APPLY_BTN_X, top + APPLY_BTN_Y, APPLY_BTN_W, APPLY_BTN_H)) {
            List<String> lines = new ArrayList<String>();
            ItemStack currentTool = tile.getToolStack();
            if (!ToolCosmeticLogic.isEligibleTool(currentTool)) {
                lines.add(TextFormatting.GRAY + I18n.format("gui.embosslimit.bench_empty"));
            } else if (!hasPendingChanges(currentTool)) {
                lines.add(TextFormatting.GRAY + I18n.format("gui.embosslimit.cosmetic_no_changes"));
            } else if (tile.hasPigment()) {
                lines.add(TextFormatting.GREEN + I18n.format("gui.embosslimit.cosmetic_cost_ok"));
            } else {
                lines.add(TextFormatting.RED + I18n.format("gui.embosslimit.cosmetic_cost_missing"));
            }
            drawHoveringText(lines, mouseX, mouseY);
            return;
        }

        // Reset button tooltip
        if (isInside(mouseX, mouseY, left + RESET_BTN_X, top + RESET_BTN_Y, RESET_BTN_W, RESET_BTN_H)) {
            List<String> lines = new ArrayList<String>();
            lines.add(TextFormatting.YELLOW + I18n.format("gui.embosslimit.cosmetic_reset_tip"));
            lines.add(TextFormatting.GRAY + I18n.format("gui.embosslimit.cosmetic_reset_free"));
            drawHoveringText(lines, mouseX, mouseY);
            return;
        }

        // Part chip tooltips on Parts tab
        ItemStack tool = tile.getToolStack();
        if (activeTab == TAB_PARTS && ToolCosmeticLogic.isEligibleTool(tool)) {
            int partCount = getPartCount(tool);
            if (partCount > 0) {
                int chipGap = 2;
                int availW = PANEL_W - 6;
                int chipW = Math.max(24, (availW - chipGap * (partCount - 1)) / partCount);
                for (int i = 0; i < partCount; i++) {
                    int cx = left + PANEL_X + 3 + i * (chipW + chipGap);
                    int cy = top + 22;
                    if (isInside(mouseX, mouseY, cx, cy, chipW, 13)) {
                        List<String> lines = new ArrayList<String>();
                        lines.add(TextFormatting.GOLD + getPartLabel(tool, i));
                        String realMat = getRealPartMaterialId(tool, i);
                        lines.add(TextFormatting.GRAY + I18n.format("gui.embosslimit.cosmetic_real_mat",
                            getMaterialDisplayName(realMat)));
                        String ov = draftParts.get(i);
                        if (ov != null) {
                            lines.add(TextFormatting.AQUA + I18n.format("gui.embosslimit.cosmetic_visual_mat",
                                getMaterialDisplayName(ov)));
                        }
                        drawHoveringText(lines, mouseX, mouseY);
                        return;
                    }
                }
            }
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        int left = this.guiLeft;
        int top = this.guiTop;

        if (activeTab == TAB_PARTS && searchField != null) {
            searchField.mouseClicked(mouseX, mouseY, mouseButton);
        } else if (searchField != null) {
            searchField.setFocused(false);
        }
        if (activeTab == TAB_NAME && nameField != null) {
            nameField.mouseClicked(mouseX, mouseY, mouseButton);
        } else if (nameField != null) {
            nameField.setFocused(false);
        }

        if (mouseButton != 0) return;

        // Tabs
        if (isInside(mouseX, mouseY, left + 78, top + 4, 52, 14)) {
            activeTab = TAB_PARTS;
            return;
        }
        if (isInside(mouseX, mouseY, left + 133, top + 4, 58, 14)) {
            activeTab = TAB_MODS;
            return;
        }
        if (isInside(mouseX, mouseY, left + 194, top + 4, 46, 14)) {
            activeTab = TAB_NAME;
            return;
        }

        ItemStack tool = tile.getToolStack();
        if (!ToolCosmeticLogic.isEligibleTool(tool)) return;

        // Apply button
        if (isInside(mouseX, mouseY, left + APPLY_BTN_X, top + APPLY_BTN_Y, APPLY_BTN_W, APPLY_BTN_H)) {
            if (tile.hasPigment() && hasPendingChanges(tool)) {
                ToggleTillingMessage.sendApplyCosmetic(
                    tile.getPos(), false, draftParts, draftHiddenMods,
                    nameDirty, draftName, draftColorIndex, draftBold, draftItalic);
            }
            return;
        }

        // Reset button (free)
        if (isInside(mouseX, mouseY, left + RESET_BTN_X, top + RESET_BTN_Y, RESET_BTN_W, RESET_BTN_H)) {
            boolean hadSaved = ToolCosmeticLogic.hasAnyCustomization(tool);
            draftParts.clear();
            draftHiddenMods.clear();
            draftName = "";
            draftColorIndex = ToolCosmeticLogic.COLOR_NONE;
            draftBold = false;
            draftItalic = false;
            nameDirty = false;
            if (nameField != null) nameField.setText("");
            if (hadSaved) {
                ToggleTillingMessage.sendApplyCosmetic(
                    tile.getPos(), true, Collections.<Integer, String>emptyMap(), Collections.<String>emptyList(),
                    false, "", ToolCosmeticLogic.COLOR_NONE, false, false);
            }
            return;
        }

        if (activeTab == TAB_PARTS) {
            handlePartsClick(left, top, tool, mouseX, mouseY);
        } else if (activeTab == TAB_MODS) {
            handleModifiersClick(left, top, tool, mouseX, mouseY);
        } else if (activeTab == TAB_NAME) {
            handleNameClick(left, top, mouseX, mouseY);
        }
    }

    private void handlePartsClick(int left, int top, ItemStack tool, int mouseX, int mouseY) {
        int partCount = getPartCount(tool);
        if (partCount <= 0) return;

        // Part chips
        int chipGap = 2;
        int availW = PANEL_W - 6;
        int chipW = Math.max(24, (availW - chipGap * (partCount - 1)) / partCount);
        for (int i = 0; i < partCount; i++) {
            int cx = left + PANEL_X + 3 + i * (chipW + chipGap);
            int cy = top + 22;
            if (isInside(mouseX, mouseY, cx, cy, chipW, 13)) {
                selectedPartIndex = i;
                return;
            }
        }

        // Orig button
        if (isInside(mouseX, mouseY, left + 167, top + 37, 34, 11)) {
            draftParts.remove(selectedPartIndex);
            return;
        }

        // Apply to All button
        if (isInside(mouseX, mouseY, left + 203, top + 37, 34, 11)) {
            String mat = draftParts.get(selectedPartIndex);
            if (mat != null) {
                for (int i = 0; i < partCount; i++) {
                    draftParts.put(i, mat);
                }
            }
            return;
        }

        // Pagination
        List<Material> filtered = getFilteredMaterials();
        int maxPage = Math.max(0, (filtered.size() - 1) / MATS_PER_PAGE);
        if (materialPage > 0 && isInside(mouseX, mouseY, left + 214, top + 51, 11, 11)) {
            materialPage--;
            return;
        }
        if (materialPage < maxPage && isInside(mouseX, mouseY, left + 226, top + 51, 11, 11)) {
            materialPage++;
            return;
        }

        // Material rows
        int start = materialPage * MATS_PER_PAGE;
        for (int i = 0; i < MATS_PER_PAGE && start + i < filtered.size(); i++) {
            int rx = left + 81;
            int ry = top + 65 + i * 12;
            if (isInside(mouseX, mouseY, rx, ry, 156, 11)) {
                Material mat = filtered.get(start + i);
                String realMat = getRealPartMaterialId(tool, selectedPartIndex);
                if (mat.getIdentifier().equals(realMat)) {
                    draftParts.remove(selectedPartIndex);
                } else {
                    draftParts.put(selectedPartIndex, mat.getIdentifier());
                }
                return;
            }
        }
    }

    private void handleModifiersClick(int left, int top, ItemStack tool, int mouseX, int mouseY) {
        List<String> mods = ToolCosmeticLogic.listDisplayableModifiers(tool.getTagCompound());
        int maxPage = Math.max(0, (mods.size() - 1) / MODS_PER_PAGE);

        if (!mods.isEmpty() && isInside(mouseX, mouseY, left + 81, top + 23, 64, 12)) {
            draftHiddenMods.addAll(mods);
            return;
        }
        if (!draftHiddenMods.isEmpty() && isInside(mouseX, mouseY, left + 147, top + 23, 64, 12)) {
            draftHiddenMods.clear();
            return;
        }
        if (modifierPage > 0 && isInside(mouseX, mouseY, left + 214, top + 23, 11, 12)) {
            modifierPage--;
            return;
        }
        if (modifierPage < maxPage && isInside(mouseX, mouseY, left + 226, top + 23, 11, 12)) {
            modifierPage++;
            return;
        }

        int start = modifierPage * MODS_PER_PAGE;
        for (int i = 0; i < MODS_PER_PAGE && start + i < mods.size(); i++) {
            int rx = left + 81;
            int ry = top + 39 + i * 15;
            if (isInside(mouseX, mouseY, rx, ry, 156, 13)) {
                String modId = mods.get(start + i);
                if (!draftHiddenMods.remove(modId)) {
                    draftHiddenMods.add(modId);
                }
                return;
            }
        }
    }

    private void handleNameClick(int left, int top, int mouseX, int mouseY) {
        for (int i = 0; i < PALETTE_HEX.length; i++) {
            int col = i % 8;
            int row = i / 8;
            int sx = left + 81 + col * 17;
            int sy = top + 64 + row * 14;
            if (isInside(mouseX, mouseY, sx, sy, 14, 11)) {
                draftColorIndex = (draftColorIndex == i) ? ToolCosmeticLogic.COLOR_NONE : i;
                nameDirty = true;
                return;
            }
        }
        if (isInside(mouseX, mouseY, left + 219, top + 64, 18, 25)) {
            draftColorIndex = ToolCosmeticLogic.COLOR_NONE;
            nameDirty = true;
            return;
        }
        if (isInside(mouseX, mouseY, left + 81, top + 96, 48, 14)) {
            draftBold = !draftBold;
            nameDirty = true;
            return;
        }
        if (isInside(mouseX, mouseY, left + 132, top + 96, 48, 14)) {
            draftItalic = !draftItalic;
            nameDirty = true;
            return;
        }
        if (isInside(mouseX, mouseY, left + 184, top + 96, 53, 14)) {
            draftName = "";
            draftColorIndex = ToolCosmeticLogic.COLOR_NONE;
            draftBold = false;
            draftItalic = false;
            nameDirty = true;
            if (nameField != null) nameField.setText("");
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            super.keyTyped(typedChar, keyCode);
            return;
        }
        if (activeTab == TAB_PARTS && searchField != null && searchField.isFocused()) {
            if (searchField.textboxKeyTyped(typedChar, keyCode)) {
                materialPage = 0;
                return;
            }
        }
        if (activeTab == TAB_NAME && nameField != null && nameField.isFocused()) {
            if (nameField.textboxKeyTyped(typedChar, keyCode)) {
                draftName = nameField.getText();
                nameDirty = true;
                return;
            }
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) return;
        ItemStack tool = tile.getToolStack();
        if (!ToolCosmeticLogic.isEligibleTool(tool)) return;
        if (activeTab == TAB_PARTS) {
            int maxPage = Math.max(0, (getFilteredMaterials().size() - 1) / MATS_PER_PAGE);
            if (wheel < 0 && materialPage < maxPage) materialPage++;
            else if (wheel > 0 && materialPage > 0) materialPage--;
        } else if (activeTab == TAB_MODS) {
            int maxPage = Math.max(0, (ToolCosmeticLogic.listDisplayableModifiers(tool.getTagCompound()).size() - 1) / MODS_PER_PAGE);
            if (wheel < 0 && modifierPage < maxPage) modifierPage++;
            else if (wheel > 0 && modifierPage > 0) modifierPage--;
        }
    }

    private void drawTab(int x, int y, int w, int h, String label, boolean active, int mouseX, int mouseY) {
        boolean hovered = isInside(mouseX, mouseY, x, y, w, h);
        int border = active ? 0xFFE0B45A : (hovered ? 0xFF70788A : 0xFF3E4452);
        int bg = active ? 0xFF3A3528 : (hovered ? 0xFF2D323E : 0xFF222630);
        drawBox(x, y, w, h, border, bg);
        String trimmed = this.fontRenderer.trimStringToWidth(label, w - 4);
        int tw = this.fontRenderer.getStringWidth(trimmed);
        this.fontRenderer.drawStringWithShadow(trimmed, x + (w - tw) / 2, y + 3, active ? 0xFFFFF0A0 : 0xFFD0D4DC);
    }

    private void drawActionButton(int x, int y, int w, int h, String label, boolean enabled, boolean warnMissing,
            int mouseX, int mouseY) {
        boolean hovered = enabled && isInside(mouseX, mouseY, x, y, w, h);
        int border = hovered ? 0xFFE0B45A : (warnMissing ? 0xFF8A3A3A : (enabled ? 0xFF4CA8B8 : 0xFF353944));
        int bg = hovered ? 0xFF5D482A : (warnMissing ? 0xFF442225 : (enabled ? 0xFF26404A : 0xFF23262E));
        drawBox(x, y, w, h, border, bg);
        String trimmed = this.fontRenderer.trimStringToWidth(label, w - 4);
        int tw = this.fontRenderer.getStringWidth(trimmed);
        int textCol = enabled ? (hovered ? 0xFFFFF0A0 : 0xFFE8F4F8) : (warnMissing ? 0xFFFF9090 : 0xFF707580);
        this.fontRenderer.drawStringWithShadow(trimmed, x + (w - tw) / 2, y + 3, textCol);
    }

    private void drawMiniButton(int x, int y, int w, int h, String label, boolean enabled, int mouseX, int mouseY) {
        boolean hovered = enabled && isInside(mouseX, mouseY, x, y, w, h);
        int border = hovered ? 0xFFBF8A52 : (enabled ? 0xFF5A6070 : 0xFF2B2E36);
        int bg = hovered ? 0xFF6A4E30 : (enabled ? 0xFF343946 : 0xFF22252C);
        drawBox(x, y, w, h, border, bg);
        String trimmed = this.fontRenderer.trimStringToWidth(label, w - 2);
        int tw = this.fontRenderer.getStringWidth(trimmed);
        int textCol = enabled ? (hovered ? 0xFFFFF0A0 : 0xFFE0E4EC) : 0xFF666A74;
        this.fontRenderer.drawStringWithShadow(trimmed, x + (w - tw) / 2, y + (h - 8) / 2, textCol);
    }

    private void drawToggleButton(int x, int y, int w, int h, String label, boolean active, int mouseX, int mouseY) {
        boolean hovered = isInside(mouseX, mouseY, x, y, w, h);
        int border = active ? 0xFF66CC88 : (hovered ? 0xFF80889A : 0xFF464C5A);
        int bg = active ? 0xFF264A34 : (hovered ? 0xFF363C4A : 0xFF262A34);
        drawBox(x, y, w, h, border, bg);
        String trimmed = this.fontRenderer.trimStringToWidth(label, w - 4);
        int tw = this.fontRenderer.getStringWidth(trimmed);
        this.fontRenderer.drawStringWithShadow(trimmed, x + (w - tw) / 2, y + 3, active ? 0xFF98FFB8 : 0xFFD0D4DC);
    }

    private static void drawBox(int x, int y, int w, int h, int borderColor, int bgColor) {
        Gui.drawRect(x, y, x + w, y + h, borderColor);
        Gui.drawRect(x + 1, y + 1, x + w - 1, y + h - 1, bgColor);
    }

    private boolean hasPendingChanges(ItemStack tool) {
        return ToolCosmeticLogic.hasPendingChanges(tool, draftParts, draftHiddenMods,
            nameDirty, draftName, draftColorIndex, draftBold, draftItalic);
    }

    private static boolean isInside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
