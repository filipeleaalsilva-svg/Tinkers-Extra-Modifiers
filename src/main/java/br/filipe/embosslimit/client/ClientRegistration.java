package br.filipe.embosslimit.client;

import br.filipe.embosslimit.EmbossLimitMod;
import br.filipe.embosslimit.item.EmbossLimitItems;
import br.filipe.embosslimit.tconstruct.AetherullynMaterial;
import br.filipe.embosslimit.tconstruct.EmbossmentCapacity;
import br.filipe.embosslimit.tconstruct.EnderTraveler;
import br.filipe.embosslimit.tconstruct.ExcavationGear;
import br.filipe.embosslimit.tconstruct.PickaxeTilling;
import br.filipe.embosslimit.tconstruct.ReachGear;
import br.filipe.embosslimit.tconstruct.SilkFortuneHarmony;
import br.filipe.embosslimit.tconstruct.ToggleTillingMessage;
import br.filipe.embosslimit.tconstruct.ToolCosmeticLogic;
import br.filipe.embosslimit.tconstruct.ToolMagnet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.IRegistry;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;
import slimeknights.mantle.client.book.repository.FileRepository;
import slimeknights.tconstruct.common.ModelRegisterUtil;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.library.book.TinkerBook;
import slimeknights.tconstruct.library.client.MaterialRenderInfo;
import slimeknights.tconstruct.library.client.model.BakedToolModel;
import slimeknights.tconstruct.library.modifiers.IModifier;

@Mod.EventBusSubscriber(modid = EmbossLimitMod.MOD_ID, value = Side.CLIENT)
public final class ClientRegistration {
    public static final KeyBinding TOGGLE_TILLER_KEY = new KeyBinding(
        "key.embosslimit.toggle_tiller", Keyboard.KEY_V, "key.categories.embosslimit");
    public static final KeyBinding TOGGLE_MAGNET_KEY = new KeyBinding(
        "key.embosslimit.toggle_magnet", Keyboard.KEY_M, "key.categories.embosslimit");
    public static final KeyBinding TOGGLE_SILK_FORTUNE_KEY = new KeyBinding(
        "key.embosslimit.toggle_silk_fortune", Keyboard.KEY_G, "key.categories.embosslimit");
    public static final KeyBinding TOGGLE_EXCAVATION_KEY = new KeyBinding(
        "key.embosslimit.toggle_excavation", Keyboard.KEY_H, "key.categories.embosslimit");

    private static boolean modifierModelsRegistered = false;

    private ClientRegistration() { }

    public static void initMaterialRender() {
        if (AetherullynMaterial.MATERIAL_AETHERULLYN != null) {
            AetherullynMaterial.MATERIAL_AETHERULLYN.setRenderInfo(
                new MaterialRenderInfo.Metal(AetherullynMaterial.COLOR, 0.35F, 0.35F, 0.10F));
        }
    }

    public static void init() {
        TinkerBook.INSTANCE.addRepository(new FileRepository("embosslimit:book"));
        ClientRegistry.registerKeyBinding(TOGGLE_TILLER_KEY);
        ClientRegistry.registerKeyBinding(TOGGLE_MAGNET_KEY);
        ClientRegistry.registerKeyBinding(TOGGLE_SILK_FORTUNE_KEY);
        ClientRegistry.registerKeyBinding(TOGGLE_EXCAVATION_KEY);
        registerModifierModels();
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!EmbossmentCapacity.isEligible(stack)) return;
        int used = EmbossmentCapacity.count(stack.getTagCompound());
        int capacity = EmbossmentCapacity.capacity(stack.getTagCompound());
        TextFormatting color = used >= capacity ? TextFormatting.GOLD : TextFormatting.GRAY;
        event.getToolTip().add(color + I18n.format("tooltip.embosslimit.capacity", used, capacity)
            + TextFormatting.RESET);
        if (PickaxeTilling.isEligiblePickaxe(stack) && PickaxeTilling.hasModifier(stack.getTagCompound())) {
            boolean active = PickaxeTilling.isActive(stack.getTagCompound());
            TextFormatting tillerColor = active ? TextFormatting.GREEN : TextFormatting.RED;
            String state = I18n.format(active ? "tooltip.embosslimit.tiller_on" : "tooltip.embosslimit.tiller_off");
            event.getToolTip().add(tillerColor + I18n.format("tooltip.embosslimit.tiller_status",
                state, TOGGLE_TILLER_KEY.getDisplayName()) + TextFormatting.RESET);
        }
        if (ToolMagnet.isEligibleTool(stack) && ToolMagnet.hasModifier(stack.getTagCompound())) {
            boolean active = ToolMagnet.isActive(stack.getTagCompound());
            TextFormatting magnetColor = active ? TextFormatting.GREEN : TextFormatting.RED;
            String state = I18n.format(active ? "tooltip.embosslimit.magnet_on" : "tooltip.embosslimit.magnet_off");
            event.getToolTip().add(magnetColor + I18n.format("tooltip.embosslimit.magnet_status",
                state, TOGGLE_MAGNET_KEY.getDisplayName()) + TextFormatting.RESET);
        }
        if (EnderTraveler.isEligibleTool(stack) && EnderTraveler.hasModifier(stack.getTagCompound())) {
            event.getToolTip().add(TextFormatting.DARK_AQUA
                + I18n.format("tooltip.embosslimit.traveler_hint") + TextFormatting.RESET);
        }
        if (SilkFortuneHarmony.isEligibleTool(stack) && SilkFortuneHarmony.hasModifier(stack.getTagCompound())) {
            boolean hasFortune = SilkFortuneHarmony.hasFortune(stack.getTagCompound());
            boolean hasSilk = SilkFortuneHarmony.hasSilkTouch(stack.getTagCompound());
            if (hasFortune && hasSilk) {
                int mode = SilkFortuneHarmony.getMode(stack.getTagCompound());
                boolean isSilk = mode == SilkFortuneHarmony.MODE_SILK_TOUCH;
                TextFormatting modeColor = isSilk ? TextFormatting.GREEN : TextFormatting.GOLD;
                String modeName = I18n.format(isSilk ? "tooltip.embosslimit.mode_silktouch" : "tooltip.embosslimit.mode_fortune");
                event.getToolTip().add(modeColor + I18n.format("tooltip.embosslimit.silk_fortune_status",
                    modeName, TOGGLE_SILK_FORTUNE_KEY.getDisplayName()) + TextFormatting.RESET);
            } else {
                event.getToolTip().add(TextFormatting.YELLOW + I18n.format("tooltip.embosslimit.harmony_incomplete") + TextFormatting.RESET);
            }
        }
        if (ReachGear.isEligibleTool(stack) && ReachGear.getTier(stack.getTagCompound()) > 0) {
            event.getToolTip().add(TextFormatting.AQUA + I18n.format("tooltip.embosslimit.reach_status",
                (int) ReachGear.getBonusReach(stack.getTagCompound())) + TextFormatting.RESET);
        }
        if (ExcavationGear.isEligibleTool(stack) && ExcavationGear.getMaxTier(stack.getTagCompound()) > 0) {
            int mode = ExcavationGear.getActiveMode(stack.getTagCompound());
            TextFormatting modeColor = mode == ExcavationGear.MODE_AREA ? TextFormatting.GOLD
                : (mode == ExcavationGear.MODE_LINE ? TextFormatting.AQUA : TextFormatting.RED);
            String modeKey = mode == ExcavationGear.MODE_AREA ? "tooltip.embosslimit.excavation_area"
                : (mode == ExcavationGear.MODE_LINE ? "tooltip.embosslimit.excavation_line" : "tooltip.embosslimit.excavation_off");
            event.getToolTip().add(modeColor + I18n.format("tooltip.embosslimit.excavation_status",
                I18n.format(modeKey), TOGGLE_EXCAVATION_KEY.getDisplayName()) + TextFormatting.RESET);
        }
        if (ToolCosmeticLogic.isEligibleTool(stack) && ToolCosmeticLogic.hasVisualOverrides(stack.getTagCompound())) {
            int partsCount = ToolCosmeticLogic.getPartOverrides(stack.getTagCompound()).size();
            int hiddenCount = ToolCosmeticLogic.getHiddenModifiers(stack.getTagCompound()).size();
            if (GuiScreen.isShiftKeyDown()) {
                event.getToolTip().add(TextFormatting.LIGHT_PURPLE
                    + I18n.format("tooltip.embosslimit.cosmetic_detail", partsCount, hiddenCount)
                    + TextFormatting.RESET);
            } else {
                event.getToolTip().add(TextFormatting.LIGHT_PURPLE
                    + I18n.format("tooltip.embosslimit.cosmetic_active")
                    + TextFormatting.RESET);
            }
        }
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) return;
        if (TOGGLE_TILLER_KEY.isPressed() && !PickaxeTilling.findTillerPickaxe(mc.player).isEmpty()) {
            ToggleTillingMessage.CHANNEL.sendToServer(new ToggleTillingMessage());
        }
        if (TOGGLE_MAGNET_KEY.isPressed() && !ToolMagnet.findMagnetTool(mc.player).isEmpty()) {
            ToggleTillingMessage.CHANNEL.sendToServer(new ToggleTillingMessage.ToggleMagnetMessage());
        }
        if (TOGGLE_SILK_FORTUNE_KEY.isPressed() && !SilkFortuneHarmony.findHarmonyTool(mc.player).isEmpty()) {
            ToggleTillingMessage.CHANNEL.sendToServer(new ToggleTillingMessage.ToggleSilkFortuneMessage());
        }
        if (TOGGLE_EXCAVATION_KEY.isPressed() && !ExcavationGear.findExcavationTool(mc.player).isEmpty()) {
            ToggleTillingMessage.CHANNEL.sendToServer(new ToggleTillingMessage.ToggleExcavationMessage());
        }
    }

    private static boolean isSneaking(Minecraft mc, EntityPlayer player) {
        return player != null && (player.isSneaking() || (mc.gameSettings != null && mc.gameSettings.keyBindSneak.isKeyDown()));
    }

    @SubscribeEvent
    public static void renderTravelAnchors(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.player;
        if (player == null || mc.world == null || !isSneaking(mc, player) || EnderTraveler.findTravelerTool(player).isEmpty()) {
            return;
        }
        List<BlockPos> anchors = EnderTraveler.findNearbyAnchors(player, mc.world);
        if (anchors.isEmpty()) return;
        BlockPos targeted = EnderTraveler.findTargetedAnchor(player, mc.world);

        double px = player.lastTickPosX + (player.posX - player.lastTickPosX) * event.getPartialTicks();
        double py = player.lastTickPosY + (player.posY - player.lastTickPosY) * event.getPartialTicks();
        double pz = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * event.getPartialTicks();

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GlStateManager.disableTexture2D();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);

        for (BlockPos pos : anchors) {
            boolean isTarget = pos.equals(targeted);
            GlStateManager.glLineWidth(isTarget ? 3.5F : 2.0F);
            AxisAlignedBB box = new AxisAlignedBB(pos).grow(isTarget ? 0.06D : 0.02D).offset(-px, -py, -pz);
            float r = isTarget ? 0.35F : 0.15F;
            float g = isTarget ? 1.0F : 0.85F;
            float b = isTarget ? 0.65F : 0.85F;
            RenderGlobal.drawSelectionBoundingBox(box, r, g, b, isTarget ? 0.95F : 0.65F);
        }

        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    @SubscribeEvent
    public static void renderAnchorLabelOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || !isSneaking(mc, mc.player) || EnderTraveler.findTravelerTool(mc.player).isEmpty()) {
            return;
        }
        BlockPos targeted = EnderTraveler.findTargetedAnchor(mc.player, mc.world);
        if (targeted == null) return;
        String label = EnderTraveler.getAnchorLabel(mc.world, targeted);
        if (label == null || label.isEmpty()) return;
        ScaledResolution res = event.getResolution();
        int x = (res.getScaledWidth() - mc.fontRenderer.getStringWidth(label)) / 2;
        int y = res.getScaledHeight() / 2 + 12;
        mc.fontRenderer.drawStringWithShadow(label, x, y, 0xFF55FFAA);
    }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        register(EmbossLimitItems.EXPANDER_TIER_1);
        register(EmbossLimitItems.EXPANDER_TIER_2);
        register(EmbossLimitItems.PICKAXE_TILLER);
        register(EmbossLimitItems.ENDER_TRAVELER);
        register(EmbossLimitItems.MAGNET_CORE);
        register(EmbossLimitItems.SILK_FORTUNE_HARMONY);
        register(EmbossLimitItems.REACH_GEAR_1);
        register(EmbossLimitItems.REACH_GEAR_2);
        register(EmbossLimitItems.EXCAVATION_GEAR_1);
        register(EmbossLimitItems.EXCAVATION_GEAR_2);
        register(EmbossLimitItems.AETHERULLYN_INGOT);
        register(EmbossLimitItems.AETHERULLYN_BLOCK_ITEM);
        if (AetherullynMaterial.INTEGRATION != null) {
            AetherullynMaterial.INTEGRATION.registerFluidModel();
        }
        register(EmbossLimitItems.MODIFIER_REMOVAL_BENCH_ITEM);
        register(EmbossLimitItems.SEARED_REDSTONE_CONTROLLER_ITEM);
        register(EmbossLimitItems.SEARED_MONITOR_CONTROLLER_ITEM);
        register(EmbossLimitItems.TOOL_COSMETIC_BENCH_ITEM);
        registerModifierModels();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onModelBake(ModelBakeEvent event) {
        IRegistry<ModelResourceLocation, IBakedModel> registry = event.getModelRegistry();
        List<ModelResourceLocation> keys = new ArrayList<ModelResourceLocation>(registry.getKeys());
        for (ModelResourceLocation location : keys) {
            IBakedModel model = registry.getObject(location);
            if (model instanceof BakedToolModel && !(model instanceof VisualBakedToolModel)) {
                registry.putObject(location, new VisualBakedToolModel((BakedToolModel) model));
            }
        }
    }

    public static void registerModifierModels() {
        if (modifierModelsRegistered) return;
        registerModifierModel(PickaxeTilling.MODIFIER_ID, "pickaxe_tiller");
        registerModifierModel(EnderTraveler.MODIFIER_ID, "ender_traveler");
        registerModifierModel(ToolMagnet.MODIFIER_ID, "magnet");
        registerModifierModel(SilkFortuneHarmony.MODIFIER_ID, "silk_fortune_harmony");
        modifierModelsRegistered = true;
    }

    private static void registerModifierModel(String modifierId, String modelName) {
        IModifier modifier = TinkerRegistry.getModifier(modifierId);
        if (modifier != null) {
            ModelRegisterUtil.registerModifierModel(modifier,
                new ResourceLocation(EmbossLimitMod.MOD_ID, "models/item/modifiers/" + modelName));
        }
    }

    @SubscribeEvent
    public static void onTextureStitch(TextureStitchEvent.Pre event) {
        registerSprite(event, "items/modifiers/pickaxe_tiller");
        registerSprite(event, "items/modifiers/pickaxe/pickaxe_tiller");

        registerToolSprites(event, "ender_traveler");
        registerToolSprites(event, "magnet");
        registerToolSprites(event, "silk_fortune_harmony");
    }

    private static void registerToolSprites(TextureStitchEvent.Pre event, String mod) {
        registerSprite(event, "items/modifiers/" + mod);
        registerSprite(event, "items/modifiers/pickaxe/" + mod);
        registerSprite(event, "items/modifiers/broadsword/" + mod);
        registerSprite(event, "items/modifiers/shovel/" + mod);
        registerSprite(event, "items/modifiers/hatchet/" + mod);
    }

    private static void registerSprite(TextureStitchEvent.Pre event, String path) {
        event.getMap().registerSprite(new ResourceLocation(EmbossLimitMod.MOD_ID, path));
    }

    private static void register(Item item) {
        ModelLoader.setCustomModelResourceLocation(item, 0,
            new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }
}
