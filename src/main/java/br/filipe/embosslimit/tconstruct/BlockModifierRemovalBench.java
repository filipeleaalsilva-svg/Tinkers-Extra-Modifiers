package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.EmbossLimitMod;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockModifierRemovalBench extends Block {
    public BlockModifierRemovalBench() {
        super(Material.ROCK);
        setHardness(2.5F);
        setResistance(10.0F);
        setRegistryName(new ResourceLocation(EmbossLimitMod.MOD_ID, "modifier_removal_bench"));
        setTranslationKey(EmbossLimitMod.MOD_ID + ".modifier_removal_bench");
        setCreativeTab(CreativeTabs.DECORATIONS);
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileModifierRemovalBench();
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn,
            EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!worldIn.isRemote) {
            playerIn.openGui(EmbossLimitMod.MOD_ID, 0, worldIn, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }

    @Override
    public void breakBlock(World worldIn, BlockPos pos, IBlockState state) {
        TileEntity te = worldIn.getTileEntity(pos);
        if (te instanceof TileModifierRemovalBench) {
            TileModifierRemovalBench bench = (TileModifierRemovalBench) te;
            for (int i = 0; i < bench.getInventory().getSlots(); i++) {
                ItemStack stack = bench.getInventory().getStackInSlot(i);
                if (!stack.isEmpty()) {
                    InventoryHelper.spawnItemStack(worldIn, pos.getX(), pos.getY(), pos.getZ(), stack);
                }
            }
        }
        super.breakBlock(worldIn, pos, state);
    }
}
