package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.EmbossLimitMod;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = EmbossLimitMod.MOD_ID)
public final class ToggleTillingMessage implements IMessage {
    public static final SimpleNetworkWrapper CHANNEL =
        NetworkRegistry.INSTANCE.newSimpleChannel(EmbossLimitMod.MOD_ID);

    public static void init() {
        CHANNEL.registerMessage(Handler.class, ToggleTillingMessage.class, 0, Side.SERVER);
        CHANNEL.registerMessage(MagnetHandler.class, ToggleMagnetMessage.class, 1, Side.SERVER);
        CHANNEL.registerMessage(TravelHandler.class, TravelTeleportMessage.class, 2, Side.SERVER);
        CHANNEL.registerMessage(RemoveModifierHandler.class, RemoveModifierMessage.class, 3, Side.SERVER);
        CHANNEL.registerMessage(SilkFortuneHandler.class, ToggleSilkFortuneMessage.class, 4, Side.SERVER);
        CHANNEL.registerMessage(SmelteryMonitorActionHandler.class, SmelteryMonitorActionMessage.class, 5, Side.SERVER);
        CHANNEL.registerMessage(ExcavationHandler.class, ToggleExcavationMessage.class, 6, Side.SERVER);
    }

    public static void sendMonitorAction(BlockPos pos, int action, int argInt, String argString) {
        if (pos != null) {
            CHANNEL.sendToServer(new SmelteryMonitorActionMessage(pos, action, argInt, argString));
        }
    }

    public static void sendRemoveModifier(BlockPos pos, String modifierId) {
        if (pos != null && modifierId != null && !modifierId.isEmpty()) {
            CHANNEL.sendToServer(new RemoveModifierMessage(pos, modifierId));
        }
    }

    public static void sendTravelRequest(BlockPos anchorPos) {
        if (anchorPos != null) {
            CHANNEL.sendToServer(new TravelTeleportMessage(anchorPos));
        }
    }

    public static void sendTravelRequest(BlockPos anchorPos, boolean allowBlink) {
        sendTravelRequest(anchorPos);
    }

    @Override
    public void fromBytes(ByteBuf buf) { }

    @Override
    public void toBytes(ByteBuf buf) { }

    public static void toggleForPlayer(EntityPlayerMP player) {
        ItemStack stack = PickaxeTilling.findTillerPickaxe(player);
        if (stack.isEmpty() || stack.getTagCompound() == null) return;
        boolean active = PickaxeTilling.toggle(stack.getTagCompound());
        ITextComponent status = new TextComponentTranslation(
            active ? "msg.embosslimit.tiller_on" : "msg.embosslimit.tiller_off");
        status.getStyle().setColor(active ? TextFormatting.GREEN : TextFormatting.RED);
        player.sendStatusMessage(status, true);
        player.inventoryContainer.detectAndSendChanges();
    }

    public static void toggleExcavationForPlayer(EntityPlayerMP player) {
        ItemStack stack = ExcavationGear.findExcavationTool(player);
        if (stack.isEmpty() || stack.getTagCompound() == null) return;
        int next = ExcavationGear.cycleMode(stack.getTagCompound());
        String key;
        TextFormatting color;
        if (next == ExcavationGear.MODE_AREA) {
            key = "msg.embosslimit.excavation_area";
            color = TextFormatting.GOLD;
        } else if (next == ExcavationGear.MODE_LINE) {
            key = "msg.embosslimit.excavation_line";
            color = TextFormatting.AQUA;
        } else {
            key = "msg.embosslimit.excavation_off";
            color = TextFormatting.RED;
        }
        ITextComponent status = new TextComponentTranslation(key);
        status.getStyle().setColor(color);
        player.sendStatusMessage(status, true);
        player.inventoryContainer.detectAndSendChanges();
    }

    public static void toggleMagnetForPlayer(EntityPlayerMP player) {
        ItemStack stack = ToolMagnet.findMagnetTool(player);
        if (stack.isEmpty() || stack.getTagCompound() == null) return;
        boolean active = ToolMagnet.toggle(stack.getTagCompound());
        ITextComponent status = new TextComponentTranslation(
            active ? "msg.embosslimit.magnet_on" : "msg.embosslimit.magnet_off");
        status.getStyle().setColor(active ? TextFormatting.GREEN : TextFormatting.RED);
        player.sendStatusMessage(status, true);
        player.inventoryContainer.detectAndSendChanges();
    }

    public static void toggleSilkFortuneForPlayer(EntityPlayerMP player) {
        ItemStack stack = SilkFortuneHarmony.findHarmonyTool(player);
        if (stack.isEmpty() || stack.getTagCompound() == null) return;
        net.minecraft.nbt.NBTTagCompound root = stack.getTagCompound();
        boolean hasFortune = SilkFortuneHarmony.hasFortune(root);
        boolean hasSilk = SilkFortuneHarmony.hasSilkTouch(root);
        if (!hasFortune && !hasSilk) {
            ITextComponent status = new TextComponentTranslation("msg.embosslimit.harmony_no_effects");
            status.getStyle().setColor(TextFormatting.YELLOW);
            player.sendStatusMessage(status, true);
            return;
        }
        if (hasFortune && !hasSilk) {
            ITextComponent status = new TextComponentTranslation("msg.embosslimit.harmony_missing_silk");
            status.getStyle().setColor(TextFormatting.YELLOW);
            player.sendStatusMessage(status, true);
            return;
        }
        if (!hasFortune && hasSilk) {
            ITextComponent status = new TextComponentTranslation("msg.embosslimit.harmony_missing_fortune");
            status.getStyle().setColor(TextFormatting.YELLOW);
            player.sendStatusMessage(status, true);
            return;
        }
        int next = SilkFortuneHarmony.toggleMode(root);
        boolean isSilk = next == SilkFortuneHarmony.MODE_SILK_TOUCH;
        ITextComponent status = new TextComponentTranslation(
            isSilk ? "msg.embosslimit.mode_silktouch" : "msg.embosslimit.mode_fortune");
        status.getStyle().setColor(isSilk ? TextFormatting.GREEN : TextFormatting.GOLD);
        player.sendStatusMessage(status, true);
        player.inventoryContainer.detectAndSendChanges();
    }

    @SubscribeEvent
    public static void onToolModify(slimeknights.tconstruct.library.events.TinkerCraftingEvent.ToolModifyEvent event) {
        ItemStack tool = event.getItemStack();
        if (!tool.isEmpty() && tool.getTagCompound() != null && SilkFortuneHarmony.hasModifier(tool.getTagCompound())) {
            SilkFortuneHarmony.syncEnchantments(tool.getTagCompound());
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        EnumActionResult result = PickaxeTilling.tryTill(
            event.getItemStack(), event.getEntityPlayer(), event.getWorld(),
            event.getPos(), event.getHand(), event.getFace(), event.getHitVec());
        if (result == EnumActionResult.SUCCESS) {
            event.getEntityPlayer().swingArm(event.getHand());
            event.setCancellationResult(EnumActionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }
        if (event.getWorld().isRemote
                && event.getEntityPlayer().isSneaking()
                && EnderTraveler.isEligibleTool(event.getItemStack())
                && EnderTraveler.hasModifier(event.getItemStack().getTagCompound())) {
            BlockPos target = EnderTraveler.findTargetedAnchor(event.getEntityPlayer(), event.getWorld());
            if (target != null) {
                sendTravelRequest(target);
            }
        }
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!event.getWorld().isRemote) return;
        ItemStack stack = event.getItemStack();
        if (!EnderTraveler.isEligibleTool(stack) || !EnderTraveler.hasModifier(stack.getTagCompound())) {
            return;
        }
        if (!event.getEntityPlayer().isSneaking()) return;
        BlockPos target = EnderTraveler.findTargetedAnchor(event.getEntityPlayer(), event.getWorld());
        if (target != null) {
            sendTravelRequest(target);
            event.setCancellationResult(EnumActionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    public static final class Handler implements IMessageHandler<ToggleTillingMessage, IMessage> {
        @Override
        public IMessage onMessage(ToggleTillingMessage message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> toggleForPlayer(player));
            return null;
        }
    }

    public static final class ToggleMagnetMessage implements IMessage {
        @Override
        public void fromBytes(ByteBuf buf) { }

        @Override
        public void toBytes(ByteBuf buf) { }
    }

    public static final class MagnetHandler implements IMessageHandler<ToggleMagnetMessage, IMessage> {
        @Override
        public IMessage onMessage(ToggleMagnetMessage message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> toggleMagnetForPlayer(player));
            return null;
        }
    }

    public static final class TravelTeleportMessage implements IMessage {
        private boolean hasAnchor;
        private BlockPos anchorPos;

        public TravelTeleportMessage() { }

        public TravelTeleportMessage(BlockPos anchorPos) {
            this.hasAnchor = anchorPos != null;
            this.anchorPos = anchorPos;
        }

        public TravelTeleportMessage(BlockPos anchorPos, boolean allowBlink) {
            this(anchorPos);
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            this.hasAnchor = buf.readBoolean();
            if (this.hasAnchor) {
                this.anchorPos = BlockPos.fromLong(buf.readLong());
            }
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeBoolean(this.hasAnchor);
            if (this.hasAnchor) {
                buf.writeLong(this.anchorPos.toLong());
            }
        }
    }

    public static final class TravelHandler implements IMessageHandler<TravelTeleportMessage, IMessage> {
        @Override
        public IMessage onMessage(TravelTeleportMessage message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            BlockPos target = message.hasAnchor ? message.anchorPos : null;
            if (target != null) {
                player.getServerWorld().addScheduledTask(() -> EnderTraveler.executeTravel(player, target));
            }
            return null;
        }
    }

    public static final class RemoveModifierMessage implements IMessage {
        private BlockPos pos;
        private String modifierId;

        public RemoveModifierMessage() { }

        public RemoveModifierMessage(BlockPos pos, String modifierId) {
            this.pos = pos;
            this.modifierId = modifierId;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            this.pos = BlockPos.fromLong(buf.readLong());
            int len = buf.readUnsignedShort();
            byte[] bytes = new byte[len];
            buf.readBytes(bytes);
            this.modifierId = new String(bytes, StandardCharsets.UTF_8);
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeLong(this.pos.toLong());
            byte[] bytes = this.modifierId.getBytes(StandardCharsets.UTF_8);
            buf.writeShort(bytes.length);
            buf.writeBytes(bytes);
        }
    }

    public static final class RemoveModifierHandler implements IMessageHandler<RemoveModifierMessage, IMessage> {
        @Override
        public IMessage onMessage(RemoveModifierMessage message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            BlockPos pos = message.pos;
            String modId = message.modifierId;
            player.getServerWorld().addScheduledTask(() -> {
                if (pos == null || modId == null || player.getDistanceSq(pos.add(0.5D, 0.5D, 0.5D)) > 64.0D) {
                    return;
                }
                TileEntity te = player.world.getTileEntity(pos);
                if (te instanceof TileModifierRemovalBench) {
                    TileModifierRemovalBench bench = (TileModifierRemovalBench) te;
                    if (!bench.hasNetherStar()) {
                        return;
                    }
                    ItemStack tool = bench.getToolStack();
                    if (ModifierRemovalLogic.removeModifier(tool, modId)) {
                        bench.consumeNetherStar();
                        bench.getInventory().setStackInSlot(TileModifierRemovalBench.SLOT_TOOL, tool);
                        bench.markDirty();
                        player.world.playSound(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                            SoundEvents.BLOCK_ANVIL_USE, SoundCategory.BLOCKS, 0.8F, 1.0F);
                        if (player.openContainer != null) {
                            player.openContainer.detectAndSendChanges();
                        }
                    }
                }
            });
            return null;
        }
    }

    public static final class ToggleSilkFortuneMessage implements IMessage {
        @Override
        public void fromBytes(ByteBuf buf) { }

        @Override
        public void toBytes(ByteBuf buf) { }
    }

    public static final class SilkFortuneHandler implements IMessageHandler<ToggleSilkFortuneMessage, IMessage> {
        @Override
        public IMessage onMessage(ToggleSilkFortuneMessage message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> toggleSilkFortuneForPlayer(player));
            return null;
        }
    }

    public static final class ToggleExcavationMessage implements IMessage {
        @Override
        public void fromBytes(ByteBuf buf) { }

        @Override
        public void toBytes(ByteBuf buf) { }
    }

    public static final class ExcavationHandler implements IMessageHandler<ToggleExcavationMessage, IMessage> {
        @Override
        public IMessage onMessage(ToggleExcavationMessage message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> toggleExcavationForPlayer(player));
            return null;
        }
    }

    public static final class SmelteryMonitorActionMessage implements IMessage {
        public static final int ACTION_SET_PIN = 0;
        public static final int ACTION_TOGGLE_GUARD = 1;
        public static final int ACTION_ALLOW_ALLOY = 2;
        public static final int ACTION_CYCLE_FILTER = 3;
        public static final int ACTION_BATCH_POUR = 4;
        public static final int ACTION_TOGGLE_AUTO = 5;
        public static final int ACTION_CANCEL_BATCH = 6;
        public static final int ACTION_PURGE_REMAINDER = 7;

        private BlockPos pos;
        private int action;
        private int argInt;
        private String argString;

        public SmelteryMonitorActionMessage() { }

        public SmelteryMonitorActionMessage(BlockPos pos, int action, int argInt, String argString) {
            this.pos = pos;
            this.action = action;
            this.argInt = argInt;
            this.argString = argString != null ? argString : "";
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            this.pos = BlockPos.fromLong(buf.readLong());
            this.action = buf.readInt();
            this.argInt = buf.readInt();
            int len = buf.readUnsignedShort();
            byte[] bytes = new byte[len];
            buf.readBytes(bytes);
            this.argString = new String(bytes, StandardCharsets.UTF_8);
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeLong(this.pos.toLong());
            buf.writeInt(this.action);
            buf.writeInt(this.argInt);
            byte[] bytes = (this.argString != null ? this.argString : "").getBytes(StandardCharsets.UTF_8);
            buf.writeShort(bytes.length);
            buf.writeBytes(bytes);
        }
    }

    public static final class SmelteryMonitorActionHandler implements IMessageHandler<SmelteryMonitorActionMessage, IMessage> {
        @Override
        public IMessage onMessage(SmelteryMonitorActionMessage message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            BlockPos pos = message.pos;
            int action = message.action;
            int argInt = message.argInt;
            String argString = message.argString;
            player.getServerWorld().addScheduledTask(() -> {
                if (pos == null || player.getDistanceSq(pos.add(0.5D, 0.5D, 0.5D)) > 64.0D) {
                    return;
                }
                TileEntity te = player.world.getTileEntity(pos);
                if (!(te instanceof TileSearedMonitorController)) {
                    return;
                }
                TileSearedMonitorController monitor = (TileSearedMonitorController) te;
                switch (action) {
                    case SmelteryMonitorActionMessage.ACTION_SET_PIN:
                        monitor.setPinnedFluidName(argString);
                        break;
                    case SmelteryMonitorActionMessage.ACTION_TOGGLE_GUARD:
                        monitor.toggleAlloyGuard();
                        break;
                    case SmelteryMonitorActionMessage.ACTION_ALLOW_ALLOY:
                        monitor.allowSingleAlloy(argString);
                        break;
                    case SmelteryMonitorActionMessage.ACTION_CYCLE_FILTER:
                        monitor.cycleTargetFilter();
                        break;
                    case SmelteryMonitorActionMessage.ACTION_BATCH_POUR:
                        monitor.triggerBatchPour(argInt);
                        break;
                    case SmelteryMonitorActionMessage.ACTION_TOGGLE_AUTO:
                        monitor.toggleAutoPour();
                        break;
                    case SmelteryMonitorActionMessage.ACTION_CANCEL_BATCH:
                        monitor.cancelBatchPour();
                        break;
                    case SmelteryMonitorActionMessage.ACTION_PURGE_REMAINDER: {
                        int purged = monitor.purgeBrokenRemainder(argString);
                        if (purged > 0) {
                            player.world.playSound(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                                SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 0.4F, 1.4F);
                            net.minecraftforge.fluids.Fluid fluid = net.minecraftforge.fluids.FluidRegistry.getFluid(argString);
                            String fluidLabel = fluid != null
                                ? fluid.getLocalizedName(new net.minecraftforge.fluids.FluidStack(fluid, purged))
                                : argString;
                            ITextComponent msg = new TextComponentTranslation("msg.embosslimit.monitor_purged", purged, fluidLabel);
                            msg.getStyle().setColor(TextFormatting.AQUA);
                            player.sendStatusMessage(msg, true);
                        }
                        break;
                    }
                    default:
                        break;
                }
                if (player.openContainer != null) {
                    player.openContainer.detectAndSendChanges();
                }
            });
            return null;
        }
    }
}
