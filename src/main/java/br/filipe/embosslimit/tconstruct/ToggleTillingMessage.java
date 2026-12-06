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
        CHANNEL.registerMessage(ApplyCosmeticHandler.class, ApplyCosmeticMessage.class, 7, Side.SERVER);
    }

    public static void sendApplyCosmetic(BlockPos pos, boolean resetAll,
            java.util.Map<Integer, String> partOverrides, java.util.Collection<String> hiddenMods,
            boolean updateName, String rawName, int colorIndex, boolean bold, boolean italic) {
        if (pos != null) {
            CHANNEL.sendToServer(new ApplyCosmeticMessage(
                pos, resetAll, partOverrides, hiddenMods, updateName, rawName, colorIndex, bold, italic));
        }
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
        sendTravelRequest(anchorPos, anchorPos == null);
    }

    public static void sendTravelRequest(BlockPos anchorPos, boolean allowBlink) {
        if (anchorPos != null || allowBlink) {
            CHANNEL.sendToServer(new TravelTeleportMessage(anchorPos, allowBlink));
        }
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
            sendTravelRequest(target, target == null);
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
        sendTravelRequest(target, target == null);
        event.setCancellationResult(EnumActionResult.SUCCESS);
        event.setCanceled(true);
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
        private boolean allowBlink;

        public TravelTeleportMessage() { }

        public TravelTeleportMessage(BlockPos anchorPos) {
            this(anchorPos, anchorPos == null);
        }

        public TravelTeleportMessage(BlockPos anchorPos, boolean allowBlink) {
            this.hasAnchor = anchorPos != null;
            this.anchorPos = anchorPos;
            this.allowBlink = allowBlink;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            this.hasAnchor = buf.readBoolean();
            if (this.hasAnchor) {
                this.anchorPos = BlockPos.fromLong(buf.readLong());
            }
            this.allowBlink = buf.readableBytes() > 0 && buf.readBoolean();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeBoolean(this.hasAnchor);
            if (this.hasAnchor) {
                buf.writeLong(this.anchorPos.toLong());
            }
            buf.writeBoolean(this.allowBlink);
        }
    }

    public static final class TravelHandler implements IMessageHandler<TravelTeleportMessage, IMessage> {
        @Override
        public IMessage onMessage(TravelTeleportMessage message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            BlockPos target = message.hasAnchor ? message.anchorPos : null;
            boolean allowBlink = message.allowBlink;
            if (target != null || allowBlink) {
                player.getServerWorld().addScheduledTask(() -> EnderTraveler.executeTravel(player, target, allowBlink));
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
        public static final int ACTION_SET_STATION_ROUTE = 8;
        public static final int ACTION_POUR_STATION = 9;

        public static String encodeStationRoute(BlockPos castingPos, String fluidName) {
            long packed = castingPos != null ? castingPos.toLong() : 0L;
            return Long.toString(packed) + "|" + (fluidName != null ? fluidName : "");
        }

        public static String encodeStationPos(BlockPos castingPos) {
            return Long.toString(castingPos != null ? castingPos.toLong() : 0L);
        }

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
                    case SmelteryMonitorActionMessage.ACTION_SET_STATION_ROUTE: {
                        int sep = argString != null ? argString.indexOf('|') : -1;
                        if (sep > 0) {
                            try {
                                BlockPos castingPos = BlockPos.fromLong(Long.parseLong(argString.substring(0, sep)));
                                String fluidName = argString.substring(sep + 1);
                                monitor.setStationRoute(castingPos, fluidName);
                            } catch (NumberFormatException ignored) {
                            }
                        }
                        break;
                    }
                    case SmelteryMonitorActionMessage.ACTION_POUR_STATION: {
                        if (argString != null && !argString.isEmpty()) {
                            try {
                                BlockPos castingPos = BlockPos.fromLong(Long.parseLong(argString));
                                monitor.pourSingleStation(castingPos);
                            } catch (NumberFormatException ignored) {
                            }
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

    public static final class ApplyCosmeticMessage implements IMessage {
        private BlockPos pos;
        private boolean resetAll;
        private java.util.Map<Integer, String> partOverrides = new java.util.LinkedHashMap<Integer, String>();
        private java.util.List<String> hiddenMods = new java.util.ArrayList<String>();
        private boolean updateName;
        private String rawName = "";
        private int colorIndex = ToolCosmeticLogic.COLOR_NONE;
        private boolean bold;
        private boolean italic;

        public ApplyCosmeticMessage() { }

        public ApplyCosmeticMessage(BlockPos pos, boolean resetAll,
                java.util.Map<Integer, String> partOverrides, java.util.Collection<String> hiddenMods,
                boolean updateName, String rawName, int colorIndex, boolean bold, boolean italic) {
            this.pos = pos;
            this.resetAll = resetAll;
            if (partOverrides != null) {
                this.partOverrides.putAll(partOverrides);
            }
            if (hiddenMods != null) {
                this.hiddenMods.addAll(hiddenMods);
            }
            this.updateName = updateName;
            this.rawName = rawName != null ? rawName : "";
            this.colorIndex = colorIndex;
            this.bold = bold;
            this.italic = italic;
        }

        private static void writeUtf8(ByteBuf buf, String text) {
            byte[] bytes = (text != null ? text : "").getBytes(StandardCharsets.UTF_8);
            int len = Math.min(bytes.length, 256);
            buf.writeShort(len);
            buf.writeBytes(bytes, 0, len);
        }

        private static String readUtf8(ByteBuf buf) {
            int len = buf.readUnsignedShort();
            if (len > 256) len = 256;
            byte[] bytes = new byte[len];
            buf.readBytes(bytes);
            return new String(bytes, StandardCharsets.UTF_8);
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            this.pos = BlockPos.fromLong(buf.readLong());
            this.resetAll = buf.readBoolean();
            int partCount = Math.min(buf.readUnsignedByte(), 16);
            this.partOverrides = new java.util.LinkedHashMap<Integer, String>();
            for (int i = 0; i < partCount; i++) {
                int idx = buf.readUnsignedByte();
                String mat = readUtf8(buf);
                this.partOverrides.put(idx, mat);
            }
            int modCount = Math.min(buf.readUnsignedByte(), ToolCosmeticLogic.MAX_HIDDEN_MODS);
            this.hiddenMods = new java.util.ArrayList<String>(modCount);
            for (int i = 0; i < modCount; i++) {
                this.hiddenMods.add(readUtf8(buf));
            }
            this.updateName = buf.readBoolean();
            this.rawName = readUtf8(buf);
            this.colorIndex = buf.readByte();
            this.bold = buf.readBoolean();
            this.italic = buf.readBoolean();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeLong(this.pos.toLong());
            buf.writeBoolean(this.resetAll);
            int partCount = Math.min(this.partOverrides.size(), 16);
            buf.writeByte(partCount);
            int writtenParts = 0;
            for (java.util.Map.Entry<Integer, String> entry : this.partOverrides.entrySet()) {
                if (writtenParts >= partCount) break;
                buf.writeByte(entry.getKey() != null ? entry.getKey() : 0);
                writeUtf8(buf, entry.getValue());
                writtenParts++;
            }
            int modCount = Math.min(this.hiddenMods.size(), ToolCosmeticLogic.MAX_HIDDEN_MODS);
            buf.writeByte(modCount);
            for (int i = 0; i < modCount; i++) {
                writeUtf8(buf, this.hiddenMods.get(i));
            }
            buf.writeBoolean(this.updateName);
            writeUtf8(buf, this.rawName);
            buf.writeByte(this.colorIndex);
            buf.writeBoolean(this.bold);
            buf.writeBoolean(this.italic);
        }
    }

    public static final class ApplyCosmeticHandler implements IMessageHandler<ApplyCosmeticMessage, IMessage> {
        @Override
        public IMessage onMessage(ApplyCosmeticMessage message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            BlockPos pos = message.pos;
            player.getServerWorld().addScheduledTask(() -> {
                if (pos == null || player.getDistanceSq(pos.add(0.5D, 0.5D, 0.5D)) > 64.0D) {
                    return;
                }
                TileEntity te = player.world.getTileEntity(pos);
                if (!(te instanceof TileToolCosmeticBench)) {
                    return;
                }
                TileToolCosmeticBench bench = (TileToolCosmeticBench) te;
                ItemStack tool = bench.getToolStack();
                if (!ToolCosmeticLogic.isEligibleTool(tool)) {
                    return;
                }
                net.minecraft.nbt.NBTTagCompound root = tool.getTagCompound();
                if (root == null) {
                    root = new net.minecraft.nbt.NBTTagCompound();
                    tool.setTagCompound(root);
                }

                if (message.resetAll) {
                    if (!ToolCosmeticLogic.hasAnyCustomization(tool)) {
                        return;
                    }
                    ToolCosmeticLogic.clearVisualOverrides(root);
                    tool.clearCustomName();
                    bench.getInventory().setStackInSlot(TileToolCosmeticBench.SLOT_TOOL, tool);
                    bench.markDirty();
                    player.world.playSound(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                        SoundEvents.BLOCK_ANVIL_USE, SoundCategory.BLOCKS, 0.5F, 1.35F);
                    if (player.openContainer != null) {
                        player.openContainer.detectAndSendChanges();
                    }
                    return;
                }

                if (!bench.hasPigment()) {
                    return;
                }

                slimeknights.tconstruct.library.tools.ToolCore toolCore =
                    (slimeknights.tconstruct.library.tools.ToolCore) tool.getItem();
                java.util.Map<Integer, String> sanitizedParts =
                    ToolCosmeticLogic.sanitizePartOverrides(toolCore, message.partOverrides);
                if (!ToolCosmeticLogic.hasPendingChanges(tool, sanitizedParts, message.hiddenMods,
                        message.updateName, message.rawName, message.colorIndex, message.bold, message.italic)) {
                    return;
                }
                ToolCosmeticLogic.applyVisualOverrides(root, sanitizedParts, message.hiddenMods);
                if (message.updateName) {
                    ToolCosmeticLogic.applyFormattedName(
                        tool, message.rawName, message.colorIndex, message.bold, message.italic);
                }
                bench.consumePigment();
                bench.getInventory().setStackInSlot(TileToolCosmeticBench.SLOT_TOOL, tool);
                bench.markDirty();
                player.world.playSound(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    SoundEvents.BLOCK_ANVIL_USE, SoundCategory.BLOCKS, 0.7F, 1.15F);
                if (player.openContainer != null) {
                    player.openContainer.detectAndSendChanges();
                }
            });
            return null;
        }
    }
}
