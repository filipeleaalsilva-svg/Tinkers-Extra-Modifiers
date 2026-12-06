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
import net.minecraft.init.Items;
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

    private static final int GUI_W = 224;
    private static final int GUI_H = 222;

    private static final int TAB_PARTS = 0;
    private static final int TAB_MODS = 1;
    private static final int TAB_NAME = 2;

    // Tabs above right panel (44x16 each)
    private static final int TAB_Y = 5;
    private static final int TAB_W = 44;
    private static final int TAB_H = 16;
    private static final int TAB_PARTS_X = 84;
    private static final int TAB_MODS_X = 130;
    private static final int TAB_NAME_X = 176;

    // Preview box (blueprint grid) & Apply/Reset buttons (32x16)
    private static final int PREVIEW_X = 11;
    private static final int PREVIEW_Y = 41;
    private static final int APPLY_BTN_X = 10;
    private static final int APPLY_BTN_Y = 104;
    private static final int RESET_BTN_X = 44;
    private static final int RESET_BTN_Y = 104;
    private static final int ACTION_BTN_W = 32;
    private static final int ACTION_BTN_H = 16;

    // Right panel interior (x=84..219, y=21..121)
    private static final int PANEL_X = 84;
    private static final int PANEL_Y = 21;
    private static final int PANEL_W = 136;

    private static final int MATS_PER_PAGE = 4;
    private static final int MODS_PER_PAGE = 4;

    private static final int[] PALETTE_HEX = new int[] {
        0xFF1A1A1A, 0xFF0000AA, 0xFF00AA00, 0xFF00AAAA,
        0xFFAA0000, 0xFFAA00AA, 0xFFFFAA00, 0xFFAAAAAA,
        0xFF555555, 0xFF5555FF, 0xFF55FF55, 0xFF55FFFF,
        0xFFFF5555, 0xFFFF55FF, 0xFFFFFF55, 0xFFFFFFFF
    };

    private final TileToolCosmeticBench tile;
    private final InventoryPlayer playerInv;
    private final ItemStack placeholderPick = new ItemStack(Items.IRON_PICKAXE);
    private final ItemStack placeholderDiamond = new ItemStack(Items.DIAMOND);
    private final ItemStack placeholderTag = new ItemStack(Items.NAME_TAG);

    private int activeTab = TAB_PARTS;
    private int selectedPartIndex = 0;
    private int partPage = 0;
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
        this.xSize = GUI_W;
        this.ySize = GUI_H;
        loadMaterialsCatalog();
    }

    private void loadMaterialsCatalog() {
        allMaterials.clear();
        for (Material mat : TinkerRegistry.getAllMaterials()) {
            if (mat == null || mat == Material.UNKNOWN || mat.isHidden()) continue;
            String id = mat.getIdentifier();
            if (id == null || id.isEmpty() || id.startsWith("_")) continue;
            if (mat.getAllStats().isEmpty()) continue;
            allMaterials.add(mat);
        }
        Collections.sort(allMaterials, new Comparator<Material>() {
            @Override
            public int compare(Material a, Material b) {
                String na = formatMaterialDisplayName(a);
                String nb = formatMaterialDisplayName(b);
                return na.compareToIgnoreCase(nb);
            }
        });
    }

    @Override
    public void initGui() {
        super.initGui();
        Keyboard.enableRepeatEvents(true);
        searchField = new GuiTextField(0, this.fontRenderer, this.guiLeft + 99, this.guiTop + 49, 96, 12);
        searchField.setMaxStringLength(32);
        searchField.setEnableBackgroundDrawing(false);

        nameField = new GuiTextField(1, this.fontRenderer, this.guiLeft + 91, this.guiTop + 49, 122, 12);
        nameField.setMaxStringLength(ToolCosmeticLogic.MAX_NAME_LENGTH);
        nameField.setEnableBackgroundDrawing(false);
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
        partPage = 0;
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
            String loc = formatMaterialDisplayName(mat);
            String id = mat.getIdentifier();
            if (loc.toLowerCase(Locale.ROOT).contains(query)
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
        if (mat != null && mat != Material.UNKNOWN) {
            return formatMaterialDisplayName(mat);
        }
        return prettifyIdentifier(matId);
    }

    private static String formatMaterialDisplayName(Material mat) {
        if (mat == null) return "-";
        String loc = mat.getLocalizedName();
        String id = mat.getIdentifier();
        if (loc != null && !loc.isEmpty() && !loc.equals(id) && !loc.startsWith("material.")) {
            return loc;
        }
        return prettifyIdentifier(id);
    }

    private static String prettifyIdentifier(String id) {
        if (id == null || id.isEmpty()) return "-";
        String clean = id;
        if (clean.startsWith("material.")) clean = clean.substring("material.".length());
        if (clean.endsWith(".name")) clean = clean.substring(0, clean.length() - ".name".length());
        String[] parts = clean.split("[._]");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0)));
            if (p.length() > 1) sb.append(p.substring(1).toLowerCase(Locale.ROOT));
        }
        return sb.length() > 0 ? sb.toString() : id;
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

        // 1. Main panel (224x222)
        drawTexturedModalRect(left, top, 0, 0, GUI_W, GUI_H);

        // 2. Lapis Lazuli placeholder silhouette inside cost slot (47, 20) when empty
        if (tile.getPigmentStack().isEmpty()) {
            drawTexturedModalRect(left + 47, top + 20, 226, 140, 16, 16);
        }

        // 3. Tabs (44x16 at UV 0/46/92, 224/226/225)
        drawTab(left + TAB_PARTS_X, top + TAB_Y, I18n.format("gui.embosslimit.cosmetic_tab_parts"),
            activeTab == TAB_PARTS, placeholderPick, mouseX, mouseY);
        drawTab(left + TAB_MODS_X, top + TAB_Y, I18n.format("gui.embosslimit.cosmetic_tab_mods"),
            activeTab == TAB_MODS, placeholderDiamond, mouseX, mouseY);
        drawTab(left + TAB_NAME_X, top + TAB_Y, I18n.format("gui.embosslimit.cosmetic_tab_name"),
            activeTab == TAB_NAME, placeholderTag, mouseX, mouseY);

        ItemStack tool = tile.getToolStack();
        boolean hasTool = ToolCosmeticLogic.isEligibleTool(tool);
        boolean hasPigment = tile.hasPigment();
        boolean pendingChanges = hasTool && hasPendingChanges(tool);
        boolean canReset = hasTool && (ToolCosmeticLogic.hasAnyCustomization(tool) || pendingChanges);

        // 4. Apply & Reset buttons (32x16 at UV 138/172/206, 224)
        boolean canApply = hasTool && pendingChanges && hasPigment;
        drawActionButton(left + APPLY_BTN_X, top + APPLY_BTN_Y, I18n.format("gui.embosslimit.cosmetic_apply"),
            canApply, mouseX, mouseY);
        drawActionButton(left + RESET_BTN_X, top + RESET_BTN_Y, I18n.format("gui.embosslimit.cosmetic_reset"),
            canReset, mouseX, mouseY);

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
        GlStateManager.translate(left + PREVIEW_X + 7.0F, top + PREVIEW_Y + 5.0F, 50.0F);
        GlStateManager.scale(3.0F, 3.0F, 1.0F);
        this.itemRender.renderItemAndEffectIntoGUI(preview, 0, 0);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.popMatrix();
        GlStateManager.disableLighting();
    }

    private void drawPartsTab(int left, int top, ItemStack tool, int mouseX, int mouseY) {
        int partCount = getPartCount(tool);
        if (partCount <= 0) return;
        if (selectedPartIndex >= partCount) selectedPartIndex = 0;

        boolean paginatedParts = partCount > 3;
        int partsPerPage = paginatedParts ? 2 : 3;
        int maxPartPage = Math.max(0, (partCount - 1) / partsPerPage);
        if (partPage > maxPartPage) partPage = maxPartPage;
        int partStart = partPage * partsPerPage;

        // Part slots (22x22 at UV 226, 0/24/48)
        for (int slot = 0; slot < partsPerPage && partStart + slot < partCount; slot++) {
            int i = partStart + slot;
            int sx = left + 87 + slot * 24;
            int sy = top + 24;
            boolean selected = (i == selectedPartIndex);
            boolean hovered = isInside(mouseX, mouseY, sx, sy, 22, 22);
            int v = selected ? 24 : (hovered ? 48 : 0);
            this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            drawTexturedModalRect(sx, sy, 226, v, 22, 22);

            // Real tool part item icon inside slot
            ItemStack partIcon = getPartIconStack(tool, i);
            if (!partIcon.isEmpty()) {
                GlStateManager.pushMatrix();
                RenderHelper.enableGUIStandardItemLighting();
                this.itemRender.renderItemAndEffectIntoGUI(partIcon, sx + 3, sy + 3);
                RenderHelper.disableStandardItemLighting();
                GlStateManager.popMatrix();
                GlStateManager.disableLighting();
            }

            // Cyan + badge (5x5 at UV 206, 245) if overridden
            if (draftParts.containsKey(i)) {
                this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                drawTexturedModalRect(sx + 16, sy + 1, 206, 245, 5, 5);
            }
        }

        if (paginatedParts) {
            drawArrow(left + 136, top + 29, true, partPage > 0, mouseX, mouseY);
            drawArrow(left + 148, top + 29, false, partPage < maxPartPage, mouseX, mouseY);
        }

        // Orig & All compact buttons (26x22 at UV 226, 74/98)
        String activeMatForAll = draftParts.containsKey(selectedPartIndex)
            ? draftParts.get(selectedPartIndex) : getRealPartMaterialId(tool, selectedPartIndex);
        drawCompactButton(left + 163, top + 24, I18n.format("gui.embosslimit.cosmetic_orig"),
            146, draftParts.containsKey(selectedPartIndex), mouseX, mouseY);
        drawCompactButton(left + 191, top + 24, I18n.format("gui.embosslimit.cosmetic_all"),
            134, activeMatForAll != null && !activeMatForAll.isEmpty(), mouseX, mouseY);

        // Search box background + Magnifier (10x10 at UV 158, 243) + Arrows
        Gui.drawRect(left + 87, top + 48, left + 195, top + 60, 0xFF14161A);
        Gui.drawRect(left + 88, top + 49, left + 194, top + 59, 0xFF1D2026);
        this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        drawTexturedModalRect(left + 89, top + 49, 158, 243, 10, 10);
        if (searchField != null) {
            searchField.drawTextBox();
        }

        List<Material> filtered = getFilteredMaterials();
        int maxPage = Math.max(0, (filtered.size() - 1) / MATS_PER_PAGE);
        if (materialPage > maxPage) materialPage = maxPage;

        drawArrow(left + 197, top + 48, true, materialPage > 0, mouseX, mouseY);
        drawArrow(left + 208, top + 48, false, materialPage < maxPage, mouseX, mouseY);

        // Material list (4 rows at y=63..119) + Scrollbar track/thumb
        String currentOverride = draftParts.get(selectedPartIndex);
        String realMat = getRealPartMaterialId(tool, selectedPartIndex);
        int start = materialPage * MATS_PER_PAGE;
        for (int i = 0; i < MATS_PER_PAGE && start + i < filtered.size(); i++) {
            Material mat = filtered.get(start + i);
            int rx = left + 87;
            int ry = top + 63 + i * 14;
            int rw = 123;
            int rh = 13;
            boolean hovered = isInside(mouseX, mouseY, rx, ry, rw, rh);
            boolean isSelected = mat.getIdentifier().equals(currentOverride);
            boolean isReal = currentOverride == null && mat.getIdentifier().equals(realMat);

            int border = isSelected ? 0xFFD9A640 : (isReal ? 0xFF4CA8B8 : (hovered ? 0xFF6E8AA3 : 0xFF2D313A));
            int bg = isSelected ? 0xFF3E321C : (hovered ? 0xFF2F3846 : 0xFF22252D);
            drawBox(rx, ry, rw, rh, border, bg);

            int swatchColor = 0xFF000000 | (mat.materialTextColor & 0xFFFFFF);
            Gui.drawRect(rx + 2, ry + 2, rx + 10, ry + 11, swatchColor);

            String loc = formatMaterialDisplayName(mat);
            String trimmed = this.fontRenderer.trimStringToWidth(loc, rw - 16);
            this.fontRenderer.drawStringWithShadow(trimmed, rx + 13, ry + 2,
                isSelected ? 0xFFFFF0A0 : 0xFFEAECEF);
        }

        drawScrollbar(left + 212, top + 63, 55, materialPage, maxPage, mouseX, mouseY);
    }

    private void drawModifiersTab(int left, int top, ItemStack tool, int mouseX, int mouseY) {
        List<String> mods = ToolCosmeticLogic.listDisplayableModifiers(tool.getTagCompound());
        int maxPage = Math.max(0, (mods.size() - 1) / MODS_PER_PAGE);
        if (modifierPage > maxPage) modifierPage = maxPage;

        // Header "Modifier Overlays" + Show All / Hide All (26x22 at UV 226, 74/98)
        this.fontRenderer.drawStringWithShadow(
            this.fontRenderer.trimStringToWidth(I18n.format("gui.embosslimit.cosmetic_mod_overlays"), 72),
            left + 87, top + 30, 0xFFE8D8A0);

        drawCompactButton(left + 163, top + 24, I18n.format("gui.embosslimit.cosmetic_show_all"),
            170, !draftHiddenMods.isEmpty(), mouseX, mouseY);
        drawCompactButton(left + 191, top + 24, I18n.format("gui.embosslimit.cosmetic_hide_all"),
            182, !mods.isEmpty(), mouseX, mouseY);

        if (mods.isEmpty()) {
            String empty = I18n.format("gui.embosslimit.bench_no_mods");
            int tw = this.fontRenderer.getStringWidth(empty);
            this.fontRenderer.drawString(empty, left + PANEL_X + (PANEL_W - tw) / 2, top + 72, 0x888E99);
            return;
        }

        int start = modifierPage * MODS_PER_PAGE;
        for (int i = 0; i < MODS_PER_PAGE && start + i < mods.size(); i++) {
            String modId = mods.get(start + i);
            boolean hidden = draftHiddenMods.contains(modId);
            int rx = left + 87;
            int ry = top + 49 + i * 17;
            int rw = 123;
            int rh = 16;
            boolean hovered = isInside(mouseX, mouseY, rx, ry, rw, rh);

            int border = hovered ? 0xFF6E8AA3 : (hidden ? 0xFF3A3034 : 0xFF2D3832);
            int bg = hovered ? 0xFF2E3540 : (hidden ? 0xFF241E22 : 0xFF202624);
            drawBox(rx, ry, rw, rh, border, bg);

            // Right 14x14 square Eye toggle button (UV 0/16/32/48, 241)
            int eyeX = rx + rw - 15;
            int eyeY = ry + 1;
            boolean eyeHover = isInside(mouseX, mouseY, eyeX, eyeY, 14, 14);
            int btnU = hidden ? (eyeHover ? 16 : 0) : (eyeHover ? 48 : 48);
            this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            drawTexturedModalRect(eyeX, eyeY, btnU, 241, 14, 14);
            // Eye icon 10x10 (170 = green ON, 182 = gray OFF)
            drawTexturedModalRect(eyeX + 2, eyeY + 2, hidden ? 182 : 170, 243, 10, 10);

            String display = GuiModifierRemovalBench.getModifierDisplayName(modId);
            String trimmed = this.fontRenderer.trimStringToWidth(display, rw - 22);
            this.fontRenderer.drawStringWithShadow(trimmed, rx + 4, ry + 4, hidden ? 0xFF888C94 : 0xFFEAECEF);
        }

        drawScrollbar(left + 212, top + 49, 68, modifierPage, maxPage, mouseX, mouseY);
    }

    private void drawNameTab(int left, int top, int mouseX, int mouseY) {
        this.fontRenderer.drawStringWithShadow(I18n.format("gui.embosslimit.cosmetic_name_label"),
            left + 88, top + 24, 0xFFEAECEF);

        // Live formatted preview line right above input box (shows &9PICARETA &eULTRA &dPLUS in full color!)
        if (nameField != null) {
            String preview = ToolCosmeticLogic.formatCustomName(
                nameField.getText(), draftColorIndex, draftBold, draftItalic);
            if (!preview.isEmpty()) {
                String trimmedPrev = this.fontRenderer.trimStringToWidth(preview, 100);
                this.fontRenderer.drawStringWithShadow(trimmedPrev, left + 88, top + 35, 0xFFFFFF);
            }
        }

        // Clear compact button (26x22) in top-right
        drawCompactButton(left + 191, top + 23, I18n.format("gui.embosslimit.cosmetic_clear_name"),
            146, !draftName.isEmpty() || draftColorIndex != ToolCosmeticLogic.COLOR_NONE || draftBold || draftItalic,
            mouseX, mouseY);

        // Name input field box (shows raw editable text so cursor/backspace/&codes stay 100% synced)
        drawBox(left + 88, top + 47, 128, 14, 0xFF14161A, 0xFF1B1E24);
        if (nameField != null) {
            nameField.drawTextBox();
        }

        // B, I, and RGB (Multicolor) 14x14 square buttons (UV 0/16/32/48, 241)
        drawSquareStyleBtn(left + 88, top + 65, "B", draftBold, false, mouseX, mouseY);
        drawSquareStyleBtn(left + 104, top + 65, "I", draftItalic, false, mouseX, mouseY);
        drawSquareStyleBtn(left + 120, top + 65, "M", draftColorIndex == ToolCosmeticLogic.COLOR_MULTICOLOR, true, mouseX, mouseY);

        this.fontRenderer.drawStringWithShadow(
            this.fontRenderer.trimStringToWidth(I18n.format("gui.embosslimit.cosmetic_palette"), 78),
            left + 138, top + 68, 0xFFD0D4DC);

        // 8x2 Color Palette (12x12 swatch frames at UV 226/240, 124)
        for (int i = 0; i < PALETTE_HEX.length; i++) {
            int col = i % 8;
            int row = i / 8;
            int sx = left + 88 + col * 16;
            int sy = top + 84 + row * 15;
            boolean selected = (draftColorIndex == i) || (draftColorIndex == ToolCosmeticLogic.COLOR_MULTICOLOR);
            this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            drawTexturedModalRect(sx, sy, selected ? 240 : 226, 124, 12, 12);
            Gui.drawRect(sx + 2, sy + 2, sx + 10, sy + 10, PALETTE_HEX[i]);
        }
    }

    private void drawTab(int x, int y, String label, boolean active, ItemStack icon, int mouseX, int mouseY) {
        boolean hovered = !active && isInside(mouseX, mouseY, x, y, TAB_W, TAB_H);
        int v = active ? 224 : (hovered ? 225 : 226);
        int u = active ? 0 : (hovered ? 92 : 46);
        this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        drawTexturedModalRect(x, y, u, v, TAB_W, TAB_H);

        if (!icon.isEmpty()) {
            GlStateManager.pushMatrix();
            RenderHelper.enableGUIStandardItemLighting();
            GlStateManager.translate(x + 3.0F, y + 3.0F, 10.0F);
            GlStateManager.scale(0.625F, 0.625F, 1.0F);
            this.itemRender.renderItemAndEffectIntoGUI(icon, 0, 0);
            RenderHelper.disableStandardItemLighting();
            GlStateManager.popMatrix();
            GlStateManager.disableLighting();
        }

        String trimmed = this.fontRenderer.trimStringToWidth(label, TAB_W - 16);
        this.fontRenderer.drawStringWithShadow(trimmed, x + 14, y + 4, active ? 0xFFFFF0C0 : 0xFFD0D4DC);
    }

    private void drawActionButton(int x, int y, String label, boolean enabled, int mouseX, int mouseY) {
        boolean hovered = enabled && isInside(mouseX, mouseY, x, y, ACTION_BTN_W, ACTION_BTN_H);
        int u = !enabled ? 206 : (hovered ? 172 : 138);
        this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        drawTexturedModalRect(x, y, u, 224, ACTION_BTN_W, ACTION_BTN_H);

        String trimmed = this.fontRenderer.trimStringToWidth(label, ACTION_BTN_W - 4);
        int tw = this.fontRenderer.getStringWidth(trimmed);
        this.fontRenderer.drawStringWithShadow(trimmed, x + (ACTION_BTN_W - tw) / 2, y + 4,
            enabled ? (hovered ? 0xFFFFF0A0 : 0xFFEAECEF) : 0xFF686C74);
    }

    private void drawCompactButton(int x, int y, String label, int iconU, boolean enabled, int mouseX, int mouseY) {
        boolean hovered = enabled && isInside(mouseX, mouseY, x, y, 26, 22);
        this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        drawTexturedModalRect(x, y, 226, hovered ? 98 : 74, 26, 22);
        if (!enabled) {
            GlStateManager.color(0.55F, 0.55F, 0.55F, 1.0F);
        }
        drawTexturedModalRect(x + 8, y + 2, iconU, 243, 10, 10);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

        String trimmed = this.fontRenderer.trimStringToWidth(label, 24);
        int tw = this.fontRenderer.getStringWidth(trimmed);
        this.fontRenderer.drawStringWithShadow(trimmed, x + (26 - tw) / 2, y + 12,
            enabled ? 0xFFEAECEF : 0xFF70747D);
    }

    private void drawSquareStyleBtn(int x, int y, String text, boolean active, boolean rainbowLabel,
            int mouseX, int mouseY) {
        boolean hovered = isInside(mouseX, mouseY, x, y, 14, 14);
        int u = active ? 32 : (hovered ? 16 : 0);
        this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        drawTexturedModalRect(x, y, u, 241, 14, 14);

        if (rainbowLabel) {
            Gui.drawRect(x + 3, y + 3, x + 6, y + 7, 0xFFFF4444);
            Gui.drawRect(x + 6, y + 3, x + 9, y + 7, 0xFF44EE44);
            Gui.drawRect(x + 9, y + 3, x + 11, y + 7, 0xFF4488FF);
            Gui.drawRect(x + 3, y + 7, x + 6, y + 11, 0xFFFFCC33);
            Gui.drawRect(x + 6, y + 7, x + 11, y + 11, 0xFFCC44FF);
        } else {
            String formatted = ("B".equals(text) ? TextFormatting.BOLD : TextFormatting.ITALIC) + text;
            int tw = this.fontRenderer.getStringWidth(formatted);
            this.fontRenderer.drawStringWithShadow(formatted, x + (14 - tw) / 2, y + 3,
                active ? 0xFFFFF0A0 : 0xFFD0D4DC);
        }
    }

    private void drawArrow(int x, int y, boolean leftArrow, boolean enabled, int mouseX, int mouseY) {
        boolean hovered = enabled && isInside(mouseX, mouseY, x, y, 10, 12);
        int u = leftArrow ? (hovered ? 96 : 84) : (hovered ? 120 : 108);
        this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
        GlStateManager.color(enabled ? 1.0F : 0.45F, enabled ? 1.0F : 0.45F, enabled ? 1.0F : 0.45F, 1.0F);
        drawTexturedModalRect(x, y, u, 242, 10, 12);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void drawScrollbar(int x, int y, int trackH, int page, int maxPage, int mouseX, int mouseY) {
        Gui.drawRect(x, y, x + 6, y + trackH, 0xFF14161A);
        int thumbY = y;
        if (maxPage > 0) {
            thumbY = y + Math.round((trackH - 15) * (page / (float) maxPage));
        }
        boolean hovered = maxPage > 0 && isInside(mouseX, mouseY, x, thumbY, 6, 15);
        this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        drawTexturedModalRect(x, thumbY, hovered ? 74 : 66, 241, 6, 15);
    }

    private ItemStack getPartIconStack(ItemStack tool, int partIndex) {
        if (!ToolCosmeticLogic.isEligibleTool(tool)) return ItemStack.EMPTY;
        List<PartMaterialType> components = ((ToolCore) tool.getItem()).getRequiredComponents();
        if (partIndex < 0 || partIndex >= components.size()) return ItemStack.EMPTY;
        Set<IToolPart> parts = components.get(partIndex).getPossibleParts();
        if (parts == null || parts.isEmpty()) return ItemStack.EMPTY;
        IToolPart part = parts.iterator().next();
        if (!(part instanceof Item)) return ItemStack.EMPTY;
        String matId = draftParts.containsKey(partIndex) ? draftParts.get(partIndex) : getRealPartMaterialId(tool, partIndex);
        Material mat = TinkerRegistry.getMaterial(matId);
        if (mat != null && mat != Material.UNKNOWN) {
            return part.getItemstackWithMaterial(mat);
        }
        return new ItemStack((Item) part);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format("gui.embosslimit.cosmetic_title");
        this.fontRenderer.drawStringWithShadow(this.fontRenderer.trimStringToWidth(title, 70), 10, 7, 0xFFEAECEF);
        this.fontRenderer.drawStringWithShadow(this.playerInv.getDisplayName().getUnformattedText(), 31, 131, 0xFFD0D4DC);

        ItemStack tool = tile.getToolStack();
        if (!ToolCosmeticLogic.isEligibleTool(tool)) {
            String msg = I18n.format("gui.embosslimit.bench_empty");
            int tw = this.fontRenderer.getStringWidth(msg);
            this.fontRenderer.drawString(msg, PANEL_X + (PANEL_W - tw) / 2, PANEL_Y + 46, 0x9096A4);
        }
    }

    private void drawCustomTooltips(int mouseX, int mouseY) {
        int left = this.guiLeft;
        int top = this.guiTop;

        if (tile.getPigmentStack().isEmpty() && isInside(mouseX, mouseY, left + 46, top + 19, 18, 18)) {
            List<String> lines = new ArrayList<String>();
            lines.add(TextFormatting.BLUE + I18n.format("gui.embosslimit.cosmetic_pigment_title"));
            lines.add(TextFormatting.GRAY + I18n.format("gui.embosslimit.cosmetic_pigment_desc"));
            drawHoveringText(lines, mouseX, mouseY);
            return;
        }

        if (isInside(mouseX, mouseY, left + APPLY_BTN_X, top + APPLY_BTN_Y, ACTION_BTN_W, ACTION_BTN_H)) {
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

        if (isInside(mouseX, mouseY, left + RESET_BTN_X, top + RESET_BTN_Y, ACTION_BTN_W, ACTION_BTN_H)) {
            List<String> lines = new ArrayList<String>();
            lines.add(TextFormatting.YELLOW + I18n.format("gui.embosslimit.cosmetic_reset_tip"));
            lines.add(TextFormatting.GRAY + I18n.format("gui.embosslimit.cosmetic_reset_free"));
            drawHoveringText(lines, mouseX, mouseY);
            return;
        }

        ItemStack tool = tile.getToolStack();
        if (activeTab == TAB_PARTS && ToolCosmeticLogic.isEligibleTool(tool)) {
            int partCount = getPartCount(tool);
            boolean paginatedParts = partCount > 3;
            int partsPerPage = paginatedParts ? 2 : 3;
            int partStart = partPage * partsPerPage;
            for (int slot = 0; slot < partsPerPage && partStart + slot < partCount; slot++) {
                int i = partStart + slot;
                int sx = left + 87 + slot * 24;
                int sy = top + 24;
                if (isInside(mouseX, mouseY, sx, sy, 22, 22)) {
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

        if (activeTab == TAB_NAME && ToolCosmeticLogic.isEligibleTool(tool)
                && isInside(mouseX, mouseY, left + 120, top + 65, 14, 14)) {
            drawHoveringText(Collections.singletonList(
                TextFormatting.LIGHT_PURPLE + I18n.format("gui.embosslimit.cosmetic_multicolor")), mouseX, mouseY);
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

        if (isInside(mouseX, mouseY, left + TAB_PARTS_X, top + TAB_Y, TAB_W, TAB_H)) {
            activeTab = TAB_PARTS;
            return;
        }
        if (isInside(mouseX, mouseY, left + TAB_MODS_X, top + TAB_Y, TAB_W, TAB_H)) {
            activeTab = TAB_MODS;
            return;
        }
        if (isInside(mouseX, mouseY, left + TAB_NAME_X, top + TAB_Y, TAB_W, TAB_H)) {
            activeTab = TAB_NAME;
            return;
        }

        ItemStack tool = tile.getToolStack();
        if (!ToolCosmeticLogic.isEligibleTool(tool)) return;

        if (isInside(mouseX, mouseY, left + APPLY_BTN_X, top + APPLY_BTN_Y, ACTION_BTN_W, ACTION_BTN_H)) {
            if (tile.hasPigment() && hasPendingChanges(tool)) {
                ToggleTillingMessage.sendApplyCosmetic(
                    tile.getPos(), false, draftParts, draftHiddenMods,
                    nameDirty, draftName, draftColorIndex, draftBold, draftItalic);
            }
            return;
        }

        if (isInside(mouseX, mouseY, left + RESET_BTN_X, top + RESET_BTN_Y, ACTION_BTN_W, ACTION_BTN_H)) {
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

        boolean paginatedParts = partCount > 3;
        int partsPerPage = paginatedParts ? 2 : 3;
        int maxPartPage = Math.max(0, (partCount - 1) / partsPerPage);
        int partStart = partPage * partsPerPage;

        for (int slot = 0; slot < partsPerPage && partStart + slot < partCount; slot++) {
            int i = partStart + slot;
            int sx = left + 87 + slot * 24;
            int sy = top + 24;
            if (isInside(mouseX, mouseY, sx, sy, 22, 22)) {
                selectedPartIndex = i;
                return;
            }
        }

        if (paginatedParts) {
            if (partPage > 0 && isInside(mouseX, mouseY, left + 136, top + 29, 10, 12)) {
                partPage--;
                return;
            }
            if (partPage < maxPartPage && isInside(mouseX, mouseY, left + 148, top + 29, 10, 12)) {
                partPage++;
                return;
            }
        }

        if (isInside(mouseX, mouseY, left + 163, top + 24, 26, 22)) {
            draftParts.remove(selectedPartIndex);
            return;
        }

        if (isInside(mouseX, mouseY, left + 191, top + 24, 26, 22)) {
            String mat = draftParts.containsKey(selectedPartIndex)
                ? draftParts.get(selectedPartIndex) : getRealPartMaterialId(tool, selectedPartIndex);
            if (mat != null && !mat.isEmpty()) {
                for (int i = 0; i < partCount; i++) {
                    if (mat.equals(getRealPartMaterialId(tool, i))) {
                        draftParts.remove(i);
                    } else {
                        draftParts.put(i, mat);
                    }
                }
            }
            return;
        }

        List<Material> filtered = getFilteredMaterials();
        int maxPage = Math.max(0, (filtered.size() - 1) / MATS_PER_PAGE);
        if (materialPage > 0 && isInside(mouseX, mouseY, left + 197, top + 48, 10, 12)) {
            materialPage--;
            return;
        }
        if (materialPage < maxPage && isInside(mouseX, mouseY, left + 208, top + 48, 10, 12)) {
            materialPage++;
            return;
        }

        int start = materialPage * MATS_PER_PAGE;
        for (int i = 0; i < MATS_PER_PAGE && start + i < filtered.size(); i++) {
            int rx = left + 87;
            int ry = top + 63 + i * 14;
            if (isInside(mouseX, mouseY, rx, ry, 123, 13)) {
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

        if (!draftHiddenMods.isEmpty() && isInside(mouseX, mouseY, left + 163, top + 24, 26, 22)) {
            draftHiddenMods.clear();
            return;
        }
        if (!mods.isEmpty() && isInside(mouseX, mouseY, left + 191, top + 24, 26, 22)) {
            draftHiddenMods.addAll(mods);
            return;
        }

        int start = modifierPage * MODS_PER_PAGE;
        for (int i = 0; i < MODS_PER_PAGE && start + i < mods.size(); i++) {
            int rx = left + 87;
            int ry = top + 49 + i * 17;
            if (isInside(mouseX, mouseY, rx, ry, 123, 16)) {
                String modId = mods.get(start + i);
                if (!draftHiddenMods.remove(modId)) {
                    draftHiddenMods.add(modId);
                }
                return;
            }
        }
    }

    private void handleNameClick(int left, int top, int mouseX, int mouseY) {
        if (isInside(mouseX, mouseY, left + 191, top + 24, 26, 22)) {
            draftName = "";
            draftColorIndex = ToolCosmeticLogic.COLOR_NONE;
            draftBold = false;
            draftItalic = false;
            nameDirty = true;
            if (nameField != null) nameField.setText("");
            return;
        }
        if (isInside(mouseX, mouseY, left + 88, top + 65, 14, 14)) {
            draftBold = !draftBold;
            nameDirty = true;
            return;
        }
        if (isInside(mouseX, mouseY, left + 104, top + 65, 14, 14)) {
            draftItalic = !draftItalic;
            nameDirty = true;
            return;
        }
        if (isInside(mouseX, mouseY, left + 120, top + 65, 14, 14)) {
            draftColorIndex = (draftColorIndex == ToolCosmeticLogic.COLOR_MULTICOLOR)
                ? ToolCosmeticLogic.COLOR_NONE : ToolCosmeticLogic.COLOR_MULTICOLOR;
            nameDirty = true;
            return;
        }
        for (int i = 0; i < PALETTE_HEX.length; i++) {
            int col = i % 8;
            int row = i / 8;
            int sx = left + 88 + col * 16;
            int sy = top + 84 + row * 15;
            if (isInside(mouseX, mouseY, sx, sy, 12, 12)) {
                if (draftColorIndex == ToolCosmeticLogic.COLOR_MULTICOLOR && nameField != null) {
                    String code = ToolCosmeticLogic.getColorCodeChar(i);
                    if (!code.isEmpty()) {
                        nameField.writeText("&" + code);
                        draftName = nameField.getText();
                        nameDirty = true;
                    }
                } else {
                    draftColorIndex = (draftColorIndex == i) ? ToolCosmeticLogic.COLOR_NONE : i;
                    nameDirty = true;
                }
                return;
            }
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
