package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.EmbossLimitMod;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.library.modifiers.IModifier;
import slimeknights.tconstruct.library.utils.ToolHelper;

@SideOnly(Side.CLIENT)
public class GuiModifierRemovalBench extends GuiContainer {
    public static final ResourceLocation GUI_TEXTURE =
        new ResourceLocation(EmbossLimitMod.MOD_ID, "textures/gui/modifier_removal_bench.png");

    private static final int MODS_PER_PAGE = 5;
    private static final int LIST_X = 40;
    private static final int LIST_Y = 18;
    private static final int ROW_WIDTH = 126;
    private static final int ROW_HEIGHT = 13;
    private static final int ROW_STEP = 14;

    private static final int PREV_BTN_X = 144;
    private static final int NEXT_BTN_X = 158;
    private static final int PAGE_BTN_Y = 5;
    private static final int PAGE_BTN_W = 11;
    private static final int PAGE_BTN_H = 10;

    private final TileModifierRemovalBench tile;
    private final InventoryPlayer playerInv;
    private int page = 0;

    public GuiModifierRemovalBench(InventoryPlayer playerInv, TileModifierRemovalBench tile) {
        super(new ContainerModifierRemovalBench(playerInv, tile));
        this.playerInv = playerInv;
        this.tile = tile;
        this.xSize = 176;
        this.ySize = 184;
    }

    private List<String> getModifiers() {
        ItemStack tool = tile.getToolStack();
        if (!ModifierRemovalLogic.isEligibleTool(tool) || tool.getTagCompound() == null) {
            return Collections.emptyList();
        }
        return ModifierRemovalLogic.listRemovableModifiers(tool.getTagCompound());
    }

    public static String getModifierDisplayName(String id) {
        if (id == null || id.isEmpty()) return "";
        IModifier mod = TinkerRegistry.getModifier(id);
        if (mod != null) {
            String loc = mod.getLocalizedName();
            if (loc != null && !loc.isEmpty() && !loc.equals(id) && !loc.startsWith("modifier.")) {
                return loc;
            }
        }
        if (I18n.hasKey(id)) return I18n.format(id);
        if (I18n.hasKey("modifier." + id + ".name")) return I18n.format("modifier." + id + ".name");
        if (I18n.hasKey("modifier." + id)) return I18n.format("modifier." + id);

        String clean = id;
        if (clean.startsWith("modifier.")) {
            clean = clean.substring("modifier.".length());
        }
        if (clean.endsWith(".name")) {
            clean = clean.substring(0, clean.length() - ".name".length());
        }
        String[] parts = clean.split("[._]");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0)));
            if (p.length() > 1) sb.append(p.substring(1).toLowerCase());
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
        drawTexturedModalRect(left, top, 0, 0, this.xSize, this.ySize);

        List<String> modifiers = getModifiers();
        int maxPage = Math.max(0, (modifiers.size() - 1) / MODS_PER_PAGE);
        if (page > maxPage) page = maxPage;

        boolean hasStar = tile.hasNetherStar();
        int start = page * MODS_PER_PAGE;
        for (int i = 0; i < MODS_PER_PAGE && start + i < modifiers.size(); i++) {
            String id = modifiers.get(start + i);
            int rx = left + LIST_X;
            int ry = top + LIST_Y + i * ROW_STEP;
            boolean hovered = mouseX >= rx && mouseX < rx + ROW_WIDTH && mouseY >= ry && mouseY < ry + ROW_HEIGHT;

            int bgCol = hovered ? (hasStar ? 0xFF5D432D : 0xFF4D2A2A) : 0xFF2B2B30;
            int borderCol = hovered ? (hasStar ? 0xFF9E703A : 0xFF8A3A3A) : 0xFF3D3D45;

            Gui.drawRect(rx, ry, rx + ROW_WIDTH, ry + ROW_HEIGHT, borderCol);
            Gui.drawRect(rx + 1, ry + 1, rx + ROW_WIDTH - 1, ry + ROW_HEIGHT - 1, bgCol);

            String displayName = getModifierDisplayName(id);
            String trimmed = this.fontRenderer.trimStringToWidth(displayName, ROW_WIDTH - 8);
            int textColor = hovered ? (hasStar ? 0xFFFFF0A0 : 0xFFFF8080) : 0xFFE0E0E0;
            this.fontRenderer.drawStringWithShadow(trimmed, rx + 4, ry + 3, textColor);
        }

        if (modifiers.size() > MODS_PER_PAGE) {
            drawPageButton(left + PREV_BTN_X, top + PAGE_BTN_Y, "<", page > 0, mouseX, mouseY);
            drawPageButton(left + NEXT_BTN_X, top + PAGE_BTN_Y, ">", page < maxPage, mouseX, mouseY);
        }
    }

    private void drawPageButton(int x, int y, String label, boolean enabled, int mouseX, int mouseY) {
        boolean hovered = enabled && mouseX >= x && mouseX < x + PAGE_BTN_W && mouseY >= y && mouseY < y + PAGE_BTN_H;
        int bg = hovered ? 0xFF8A623A : (enabled ? 0xFF4A4A52 : 0xFF303035);
        int border = hovered ? 0xFFBF8A52 : (enabled ? 0xFF656570 : 0xFF222225);
        Gui.drawRect(x, y, x + PAGE_BTN_W, y + PAGE_BTN_H, border);
        Gui.drawRect(x + 1, y + 1, x + PAGE_BTN_W - 1, y + PAGE_BTN_H - 1, bg);
        int textColor = enabled ? (hovered ? 0xFFFFF0A0 : 0xFFE0E0E0) : 0xFF707070;
        this.fontRenderer.drawStringWithShadow(label, x + 3, y + 1, textColor);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format("gui.embosslimit.bench_title");
        this.fontRenderer.drawString(title, 8, 6, 0x404040);
        this.fontRenderer.drawString(this.playerInv.getDisplayName().getUnformattedText(), 8, 90, 0x404040);

        ItemStack tool = tile.getToolStack();
        if (ModifierRemovalLogic.isEligibleTool(tool)) {
            String slotsText = I18n.format("gui.embosslimit.bench_free_slots_short", ToolHelper.getFreeModifiers(tool));
            this.fontRenderer.drawString(slotsText, 6, 75, 0x007A8A);
        }

        List<String> modifiers = getModifiers();
        if (modifiers.isEmpty()) {
            String key = tool.isEmpty() ? "gui.embosslimit.bench_empty" : "gui.embosslimit.bench_no_mods";
            String emptyMsg = I18n.format(key);
            int textW = this.fontRenderer.getStringWidth(emptyMsg);
            int x = LIST_X + (ROW_WIDTH - textW) / 2;
            this.fontRenderer.drawString(emptyMsg, Math.max(LIST_X + 2, x), LIST_Y + 28, 0x888888);
        } else if (modifiers.size() > MODS_PER_PAGE) {
            int maxPage = Math.max(0, (modifiers.size() - 1) / MODS_PER_PAGE);
            String pageText = (page + 1) + "/" + (maxPage + 1);
            int tw = this.fontRenderer.getStringWidth(pageText);
            this.fontRenderer.drawString(pageText, PREV_BTN_X - tw - 3, PAGE_BTN_Y + 1, 0x555555);
        }
    }

    private void drawCustomTooltips(int mouseX, int mouseY) {
        int left = this.guiLeft;
        int top = this.guiTop;

        // Tooltip on Nether Star slot if empty
        if (tile.getStarStack().isEmpty() && mouseX >= left + 13 && mouseX < left + 31
                && mouseY >= top + 51 && mouseY < top + 69) {
            List<String> list = new ArrayList<String>();
            list.add(TextFormatting.YELLOW + I18n.format("gui.embosslimit.bench_star_slot_title"));
            list.add(TextFormatting.GRAY + I18n.format("gui.embosslimit.bench_star_slot_desc"));
            drawHoveringText(list, mouseX, mouseY);
            return;
        }

        List<String> modifiers = getModifiers();
        if (modifiers.isEmpty()) return;
        int maxPage = Math.max(0, (modifiers.size() - 1) / MODS_PER_PAGE);
        if (page > maxPage) page = maxPage;

        int start = page * MODS_PER_PAGE;
        boolean hasStar = tile.hasNetherStar();
        for (int i = 0; i < MODS_PER_PAGE && start + i < modifiers.size(); i++) {
            int rx = left + LIST_X;
            int ry = top + LIST_Y + i * ROW_STEP;
            if (mouseX >= rx && mouseX < rx + ROW_WIDTH && mouseY >= ry && mouseY < ry + ROW_HEIGHT) {
                String id = modifiers.get(start + i);
                List<String> list = new ArrayList<String>();
                list.add(TextFormatting.GOLD + TextFormatting.BOLD.toString() + getModifierDisplayName(id));
                list.add(TextFormatting.DARK_GRAY + "ID: " + id);
                if (hasStar) {
                    list.add(TextFormatting.GREEN + I18n.format("gui.embosslimit.bench_cost_ok"));
                    list.add(TextFormatting.YELLOW + I18n.format("gui.embosslimit.bench_click_remove"));
                } else {
                    list.add(TextFormatting.RED + I18n.format("gui.embosslimit.bench_cost_missing"));
                }
                drawHoveringText(list, mouseX, mouseY);
                return;
            }
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseButton != 0) return;
        int left = this.guiLeft;
        int top = this.guiTop;
        List<String> modifiers = getModifiers();
        int maxPage = Math.max(0, (modifiers.size() - 1) / MODS_PER_PAGE);
        if (page > maxPage) page = maxPage;

        int start = page * MODS_PER_PAGE;
        for (int i = 0; i < MODS_PER_PAGE && start + i < modifiers.size(); i++) {
            int rx = left + LIST_X;
            int ry = top + LIST_Y + i * ROW_STEP;
            if (mouseX >= rx && mouseX < rx + ROW_WIDTH && mouseY >= ry && mouseY < ry + ROW_HEIGHT) {
                if (tile.hasNetherStar()) {
                    ToggleTillingMessage.sendRemoveModifier(tile.getPos(), modifiers.get(start + i));
                }
                return;
            }
        }

        if (modifiers.size() > MODS_PER_PAGE) {
            int prevX = left + PREV_BTN_X;
            int nextX = left + NEXT_BTN_X;
            int btnY = top + PAGE_BTN_Y;
            if (page > 0 && mouseX >= prevX && mouseX < prevX + PAGE_BTN_W && mouseY >= btnY && mouseY < btnY + PAGE_BTN_H) {
                page--;
            } else if (page < maxPage && mouseX >= nextX && mouseX < nextX + PAGE_BTN_W && mouseY >= btnY && mouseY < btnY + PAGE_BTN_H) {
                page++;
            }
        }
    }
}
