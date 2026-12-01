package br.filipe.embosslimit.tconstruct;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import slimeknights.tconstruct.library.events.TinkerToolEvent;
import slimeknights.tconstruct.library.utils.TinkerUtil;
import slimeknights.tconstruct.library.utils.ToolHelper;
import slimeknights.tconstruct.tools.tools.Pickaxe;

public final class PickaxeTilling {
    public static final String MODIFIER_ID = "pickaxe_tiller";
    public static final String ACTIVE_TAG = "embosslimit_tilling_active";

    private PickaxeTilling() { }

    public static boolean isEligiblePickaxe(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem().getClass() == Pickaxe.class;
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

    public static ItemStack findTillerPickaxe(EntityPlayer player) {
        if (player == null) return ItemStack.EMPTY;
        ItemStack main = player.getHeldItemMainhand();
        if (isEligiblePickaxe(main) && hasModifier(main.getTagCompound())) return main;
        ItemStack off = player.getHeldItemOffhand();
        if (isEligiblePickaxe(off) && hasModifier(off.getTagCompound())) return off;
        return ItemStack.EMPTY;
    }

    public static EnumActionResult tryTill(ItemStack stack, EntityPlayer player, World world,
            BlockPos pos, EnumHand hand, EnumFacing facing, Vec3d hitVec) {
        if (!isEligiblePickaxe(stack) || ToolHelper.isBroken(stack) || !isActive(stack.getTagCompound())) {
            return EnumActionResult.PASS;
        }
        float hitX = hitVec == null ? 0.5F : (float) (hitVec.x - pos.getX());
        float hitY = hitVec == null ? 0.5F : (float) (hitVec.y - pos.getY());
        float hitZ = hitVec == null ? 0.5F : (float) (hitVec.z - pos.getZ());
        int damage = stack.getItemDamage();
        EnumActionResult result = Items.DIAMOND_HOE.onItemUse(player, world, pos, hand, facing, hitX, hitY, hitZ);
        stack.setItemDamage(damage);
        if (result == EnumActionResult.SUCCESS) {
            if (!world.isRemote) {
                ToolHelper.damageTool(stack, 1, player);
            }
            TinkerToolEvent.OnMattockHoe.fireEvent(stack, player, world, pos);
        }
        return result;
    }
}
