package br.filipe.embosslimit;

import br.filipe.embosslimit.item.EmbossLimitItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ScreenShotHelper;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.apache.logging.log4j.LogManager;

/** Client-only automated rendering check in the separate optional test artifact. */
@Mod.EventBusSubscriber(modid = "embosslimit_tests", value = Side.CLIENT)
public final class ClientChecks {
    private static int frames;
    private static boolean finished;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (!Boolean.getBoolean("embosslimit.clientTests") || finished || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen instanceof GuiMainMenu) {
            slimeknights.mantle.client.book.data.BookData book = slimeknights.tconstruct.library.book.TinkerBook.INSTANCE;
            book.load();
            slimeknights.mantle.client.book.data.SectionData section = book.findSection("embosslimit");
            if (section == null || section.pages.size() != 3) {
                throw new AssertionError("EmbossLimit book section missing or incomplete");
            }
            for (slimeknights.mantle.client.book.data.PageData page : section.pages) {
                if (page.content == null) throw new AssertionError("Book page failed to load: " + page.name);
            }
            ItemStack tool = new ItemStack(net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS
                .getValue(new net.minecraft.util.ResourceLocation("tconstruct:pickaxe")));
            java.util.List<String> tooltip = new java.util.ArrayList<>();
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.player.ItemTooltipEvent(
                tool, null, tooltip, net.minecraft.client.util.ITooltipFlag.TooltipFlags.NORMAL));
            if (tooltip.stream().noneMatch(line -> line.contains("0/1"))) {
                throw new AssertionError("Missing embossment tooltip: " + tooltip);
            }
            net.minecraft.nbt.NBTTagCompound root = new net.minecraft.nbt.NBTTagCompound();
            net.minecraft.nbt.NBTTagList modifiers = new net.minecraft.nbt.NBTTagList();
            net.minecraft.nbt.NBTTagCompound embossment = new net.minecraft.nbt.NBTTagCompound();
            embossment.setString("identifier", "extratrait_test");
            modifiers.appendTag(embossment);
            root.setTag("Modifiers", modifiers);
            tool.setTagCompound(root);
            tooltip.clear();
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.player.ItemTooltipEvent(
                tool, null, tooltip, net.minecraft.client.util.ITooltipFlag.TooltipFlags.NORMAL));
            if (tooltip.stream().noneMatch(line -> line.startsWith(net.minecraft.util.text.TextFormatting.GOLD.toString())
                && line.contains("1/1"))) throw new AssertionError("Full tooltip not highlighted: " + tooltip);
            LogManager.getLogger("embosslimit_tests").info("CLIENT: book pages loaded; tooltips show capacity and highlight full tools");
            for (int tier = 1; tier <= 2; tier++) {
                ItemStack stack = new ItemStack(tier == 1 ? EmbossLimitItems.EXPANDER_TIER_1 : EmbossLimitItems.EXPANDER_TIER_2);
                String name = stack.getDisplayName();
                if (name.startsWith("item.") || name.endsWith(".name")) {
                    throw new AssertionError("Untranslated item name: " + name);
                }
                LogManager.getLogger("embosslimit_tests").info("CLIENT translated name: {}", name);
                String texture = mc.getRenderItem().getItemModelWithOverrides(stack, null, null).getParticleTexture().getIconName();
                if (!texture.equals("embosslimit:items/embossment_expander_" + tier)) {
                    throw new AssertionError("Incorrect item texture for tier " + tier + ": " + texture);
                }
            }
            LogManager.getLogger("embosslimit_tests").info("CLIENT: reached main menu; both item models use the expected textures");
            mc.displayGuiScreen(new Preview());
        } else if (mc.currentScreen instanceof Preview && ++frames >= 15) {
            finished = true;
            ScreenShotHelper.saveScreenshot(mc.gameDir, "embosslimit-items.png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
            LogManager.getLogger("embosslimit_tests").info("EMBOSSLIMIT_CLIENT_TESTS_PASSED");
            mc.shutdown();
        }
    }

    private static final class Preview extends GuiScreen {
        @Override
        public void drawScreen(int mouseX, int mouseY, float partialTicks) {
            drawRect(0, 0, width, height, 0xFF171A20);
            drawCenteredString(fontRenderer, "EmbossLimit - novas texturas e receitas", width / 2, 24, 0xFFFFFF);
            drawCenteredString(fontRenderer, "Expansor I", width / 4, height / 2 - 76, 0x79E6EB);
            drawCenteredString(fontRenderer, "Expansor II", width * 3 / 4, height / 2 - 76, 0xE4A1FF);
            RenderHelper.enableGUIStandardItemLighting();
            recipe(1, width / 4 - 90, height / 2 - 54);
            recipe(2, width * 3 / 4 - 90, height / 2 - 54);
            RenderHelper.disableStandardItemLighting();
            drawCenteredString(fontRenderer, "I: 2 ouro, 1 cobalto, 2 ardite, 1 diamante, 3 manyullyn", width / 2, height - 49, 0xD0D0D0);
            drawCenteredString(fontRenderer, "II: 4 manyullyn, 2 diamante, 2 ouro + Estrela do Nether", width / 2, height - 36, 0xD0D0D0);
            drawCenteredString(fontRenderer, "Todos os metais e diamantes em BLOCOS", width / 2, height - 20, 0xFFFFFF);
        }

        private void recipe(int tier, int x, int y) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y, 0);
            GlStateManager.scale(2, 2, 1);
            for (int row = 0; row < 3; row++) {
                for (int column = 0; column < 3; column++) {
                    drawRect(column * 18, row * 18, column * 18 + 18, row * 18 + 18, 0xFF383D47);
                    drawRect(column * 18 + 1, row * 18 + 1, column * 18 + 17, row * 18 + 17, 0xFF777D88);
                }
            }
            ItemStack[] ingredients = CraftingInputs.grid(tier);
            for (int i = 0; i < 9; i++) {
                itemRender.renderItemAndEffectIntoGUI(ingredients[i], i % 3 * 18 + 1, i / 3 * 18 + 1);
            }
            fontRenderer.drawString(">", 64, 23, 0xFFFFFF);
            itemRender.renderItemAndEffectIntoGUI(new ItemStack(tier == 1 ? EmbossLimitItems.EXPANDER_TIER_1 : EmbossLimitItems.EXPANDER_TIER_2), 80, 19);
            GlStateManager.popMatrix();
        }
    }
}
