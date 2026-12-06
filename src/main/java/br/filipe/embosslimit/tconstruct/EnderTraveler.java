package br.filipe.embosslimit.tconstruct;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import slimeknights.tconstruct.library.tools.ToolCore;
import slimeknights.tconstruct.library.utils.TinkerUtil;
import slimeknights.tconstruct.library.utils.ToolHelper;

public final class EnderTraveler {
    public static final String MODIFIER_ID = "ender_traveler";
    public static final String COOLDOWN_TAG = "embosslimit_cooldown_until";
    public static final int ANCHOR_RANGE = 64;
    public static final int BLINK_RANGE = 16;
    public static final int DURABILITY_COST = 5;
    public static final int COOLDOWN_TICKS = 10;

    private EnderTraveler() { }

    public static boolean isEligibleTool(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ToolCore;
    }

    public static boolean hasModifier(NBTTagCompound root) {
        return root != null && TinkerUtil.hasModifier(root, MODIFIER_ID);
    }

    public static ItemStack findTravelerTool(EntityPlayer player) {
        if (player == null) return ItemStack.EMPTY;
        ItemStack main = player.getHeldItemMainhand();
        if (isEligibleTool(main) && hasModifier(main.getTagCompound()) && !ToolHelper.isBroken(main)) {
            return main;
        }
        ItemStack off = player.getHeldItemOffhand();
        if (isEligibleTool(off) && hasModifier(off.getTagCompound()) && !ToolHelper.isBroken(off)) {
            return off;
        }
        return ItemStack.EMPTY;
    }

    public static boolean isTravelAnchor(World world, BlockPos pos, TileEntity te, EntityPlayer player) {
        if (world == null || pos == null) return false;
        boolean matched = false;
        Block block = world.getBlockState(pos).getBlock();
        ResourceLocation regName = block.getRegistryName();
        if (regName != null) {
            String full = regName.toString();
            if ("enderio:block_travel_anchor".equals(full) || "enderio:block_tele_pad".equals(full)) {
                matched = true;
            }
        }
        if (!matched && te != null) {
            String className = te.getClass().getName();
            if (className.contains("TravelAnchor") || className.contains("TelePad")
                || implementsInterface(te.getClass(), "crazypants.enderio.api.teleport.ITravelAccessable")) {
                matched = true;
            }
        }
        if (!matched) return false;
        if (te != null && player != null) {
            try {
                Method canSeeBlock = te.getClass().getMethod("canSeeBlock", EntityPlayer.class);
                Object result = canSeeBlock.invoke(te, player);
                if (result instanceof Boolean && !((Boolean) result).booleanValue()) {
                    return false;
                }
            } catch (Exception ignored) { }
        }
        return !world.getBlockState(pos.up()).getMaterial().blocksMovement()
            && !world.getBlockState(pos.up(2)).getMaterial().blocksMovement();
    }

    private static boolean implementsInterface(Class<?> clazz, String interfaceName) {
        Class<?> current = clazz;
        while (current != null) {
            for (Class<?> iface : current.getInterfaces()) {
                if (interfaceName.equals(iface.getName()) || implementsInterface(iface, interfaceName)) {
                    return true;
                }
            }
            current = current.getSuperclass();
        }
        return false;
    }

    public static String getAnchorLabel(World world, BlockPos pos) {
        if (world == null || pos == null) return "";
        TileEntity te = world.getTileEntity(pos);
        if (te != null) {
            try {
                Method getLabel = te.getClass().getMethod("getLabel");
                Object result = getLabel.invoke(te);
                if (result instanceof String) {
                    String label = ((String) result).trim();
                    if (!label.isEmpty()) return label;
                }
            } catch (Exception ignored) { }
        }
        return world.getBlockState(pos).getBlock().getLocalizedName();
    }

    public static List<BlockPos> findNearbyAnchors(EntityPlayer player, World world) {
        List<BlockPos> result = new ArrayList<BlockPos>();
        if (player == null || world == null) return result;
        double maxDistSq = (double) (ANCHOR_RANGE * ANCHOR_RANGE);
        BlockPos underFeet = new BlockPos(player.posX, player.posY - 1.0D, player.posZ);
        List<TileEntity> snapshot = new ArrayList<TileEntity>(world.loadedTileEntityList);
        for (TileEntity te : snapshot) {
            if (te == null || te.isInvalid()) continue;
            BlockPos pos = te.getPos();
            if (pos == null || pos.equals(underFeet)) continue;
            if (pos.distanceSq(player.posX, player.posY, player.posZ) <= maxDistSq
                && isTravelAnchor(world, pos, te, player)) {
                result.add(pos);
            }
        }
        return result;
    }

    public static BlockPos findTargetedAnchor(EntityPlayer player, World world) {
        if (player == null || world == null) return null;
        List<BlockPos> anchors = findNearbyAnchors(player, world);
        if (anchors.isEmpty()) return null;
        Vec3d eyes = player.getPositionEyes(1.0F);
        Vec3d look = player.getLookVec().normalize();
        BlockPos best = null;
        double bestDot = 0.965D;
        for (BlockPos pos : anchors) {
            Vec3d toAnchor = new Vec3d(
                pos.getX() + 0.5D - eyes.x,
                pos.getY() + 0.5D - eyes.y,
                pos.getZ() + 0.5D - eyes.z
            );
            double len = Math.sqrt(toAnchor.x * toAnchor.x + toAnchor.y * toAnchor.y + toAnchor.z * toAnchor.z);
            if (len < 1.0E-4D) continue;
            double dot = (toAnchor.x * look.x + toAnchor.y * look.y + toAnchor.z * look.z) / len;
            if (dot >= bestDot) {
                bestDot = dot;
                best = pos;
            }
        }
        return best;
    }

    public static Vec3d findBlinkDestination(World world, EntityPlayer player) {
        if (world == null || player == null) return null;
        Vec3d eyes = player.getPositionEyes(1.0F);
        Vec3d look = player.getLookVec().normalize();
        Vec3d lastSafe = null;
        double step = 0.5D;
        int maxSteps = (int) (BLINK_RANGE / step);
        for (int i = 2; i <= maxSteps; i++) {
            double dist = i * step;
            Vec3d sample = eyes.add(look.x * dist, look.y * dist, look.z * dist);
            BlockPos feet = new BlockPos(sample.x, Math.floor(sample.y), sample.z);
            if (isSafeStandPos(world, feet)) {
                lastSafe = new Vec3d(feet.getX() + 0.5D, feet.getY(), feet.getZ() + 0.5D);
            } else {
                BlockPos above = feet.up();
                if (isSafeStandPos(world, above)) {
                    lastSafe = new Vec3d(above.getX() + 0.5D, above.getY(), above.getZ() + 0.5D);
                }
                break;
            }
        }
        return lastSafe;
    }

    private static boolean isSafeStandPos(World world, BlockPos feet) {
        return !world.getBlockState(feet).getMaterial().blocksMovement()
            && !world.getBlockState(feet.up()).getMaterial().blocksMovement();
    }

    public static boolean executeTravel(EntityPlayerMP player, BlockPos requestedAnchor, boolean allowBlink) {
        if (player == null) return false;
        ItemStack stack = findTravelerTool(player);
        World world = player.getServerWorld();
        if (stack.isEmpty() || stack.getTagCompound() == null
                || player.getCooldownTracker().hasCooldown(stack.getItem())
                || world.getTotalWorldTime() < stack.getTagCompound().getLong(COOLDOWN_TAG)) {
            return false;
        }

        double destX;
        double destY;
        double destZ;

        if (requestedAnchor != null) {
            double maxAnchorDistSq = (double) ((ANCHOR_RANGE + 2) * (ANCHOR_RANGE + 2));
            if (requestedAnchor.distanceSq(player.posX, player.posY, player.posZ) > maxAnchorDistSq
                    || !isTravelAnchor(world, requestedAnchor, world.getTileEntity(requestedAnchor), player)) {
                return false;
            }
            destX = requestedAnchor.getX() + 0.5D;
            destY = requestedAnchor.getY() + 1.0D;
            destZ = requestedAnchor.getZ() + 0.5D;
        } else if (allowBlink) {
            Vec3d blink = findBlinkDestination(world, player);
            if (blink == null) {
                return false;
            }
            destX = blink.x;
            destY = blink.y;
            destZ = blink.z;
        } else {
            return false;
        }

        if (player.connection != null) {
            player.setPositionAndUpdate(destX, destY, destZ);
        } else {
            player.setPosition(destX, destY, destZ);
        }
        player.fallDistance = 0.0F;
        world.playSound(null, destX, destY, destZ, SoundEvents.ENTITY_ENDERMEN_TELEPORT, SoundCategory.PLAYERS, 1.0F, 1.0F);
        ToolHelper.damageTool(stack, DURABILITY_COST, player);
        stack.getTagCompound().setLong(COOLDOWN_TAG, world.getTotalWorldTime() + COOLDOWN_TICKS);
        if (player.connection != null) {
            player.getCooldownTracker().setCooldown(stack.getItem(), COOLDOWN_TICKS);
        }
        return true;
    }

    public static boolean executeTravel(EntityPlayerMP player, BlockPos requestedAnchor) {
        return executeTravel(player, requestedAnchor, false);
    }
}
