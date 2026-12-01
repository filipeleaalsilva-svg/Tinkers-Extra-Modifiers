package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.EmbossLimitMod;
import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import slimeknights.tconstruct.library.tools.ToolCore;
import slimeknights.tconstruct.library.utils.TinkerUtil;
import slimeknights.tconstruct.library.utils.ToolHelper;

@Mod.EventBusSubscriber(modid = EmbossLimitMod.MOD_ID)
public final class ToolMagnet {
    public static final String MODIFIER_ID = "magnet";
    public static final String ACTIVE_TAG = "embosslimit_magnet_active";
    public static final double RADIUS = 6.0D;

    private ToolMagnet() { }

    public static boolean isEligibleTool(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ToolCore;
    }

    public static boolean hasModifier(NBTTagCompound root) {
        return root != null && TinkerUtil.hasModifier(root, MODIFIER_ID);
    }

    public static boolean isActive(NBTTagCompound root) {
        return hasModifier(root) && root.getBoolean(ACTIVE_TAG);
    }

    public static boolean toggle(NBTTagCompound root) {
        if (!hasModifier(root)) return false;
        boolean next = !root.getBoolean(ACTIVE_TAG);
        root.setBoolean(ACTIVE_TAG, next);
        return next;
    }

    public static ItemStack findMagnetTool(EntityPlayer player) {
        if (player == null) return ItemStack.EMPTY;
        ItemStack main = player.getHeldItemMainhand();
        if (isEligibleTool(main) && hasModifier(main.getTagCompound())) return main;
        ItemStack off = player.getHeldItemOffhand();
        if (isEligibleTool(off) && hasModifier(off.getTagCompound())) return off;
        return ItemStack.EMPTY;
    }

    public static boolean hasActiveMagnet(EntityPlayer player) {
        ItemStack stack = findMagnetTool(player);
        return !stack.isEmpty() && isActive(stack.getTagCompound()) && !ToolHelper.isBroken(stack);
    }

    @SubscribeEvent
    public static void onHarvestDrops(BlockEvent.HarvestDropsEvent event) {
        if (event.getWorld().isRemote || event.getHarvester() == null || !hasActiveMagnet(event.getHarvester())) {
            return;
        }
        EntityPlayer player = event.getHarvester();
        Iterator<ItemStack> iterator = event.getDrops().iterator();
        while (iterator.hasNext()) {
            ItemStack drop = iterator.next();
            if (!drop.isEmpty() && !event.getWorld().restoringBlockSnapshots) {
                EntityItem entityItem = new EntityItem(event.getWorld(), player.posX, player.posY, player.posZ, drop.copy());
                entityItem.setNoPickupDelay();
                event.getWorld().spawnEntity(entityItem);
                iterator.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote || !hasActiveMagnet(event.player)) {
            return;
        }
        EntityPlayer player = event.player;
        AxisAlignedBB box = new AxisAlignedBB(
            player.posX - RADIUS, player.posY - RADIUS, player.posZ - RADIUS,
            player.posX + RADIUS, player.posY + RADIUS, player.posZ + RADIUS);
        List<EntityItem> items = player.world.getEntitiesWithinAABB(EntityItem.class, box);
        for (EntityItem item : items) {
            if (!item.isDead) {
                item.setNoPickupDelay();
                item.setPosition(player.posX, player.posY, player.posZ);
            }
        }
        List<EntityXPOrb> orbs = player.world.getEntitiesWithinAABB(EntityXPOrb.class, box);
        for (EntityXPOrb orb : orbs) {
            if (!orb.isDead) {
                orb.delayBeforeCanPickup = 0;
                orb.setPosition(player.posX, player.posY, player.posZ);
            }
        }
    }
}
