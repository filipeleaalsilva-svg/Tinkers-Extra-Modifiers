package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.EmbossLimitMod;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import slimeknights.tconstruct.library.TinkerRegistry;

public class BlockSearedRedstoneController extends Block {
    public static final PropertyBool POWERED = PropertyBool.create("powered");
    public static final PropertyBool INVERTED = PropertyBool.create("inverted");

    public BlockSearedRedstoneController() {
        super(Material.ROCK);
        setHardness(3.0F);
        setResistance(20.0F);
        setRegistryName(new ResourceLocation(EmbossLimitMod.MOD_ID, "seared_redstone_controller"));
        setTranslationKey(EmbossLimitMod.MOD_ID + ".seared_redstone_controller");
        setCreativeTab(TinkerRegistry.tabSmeltery != null ? TinkerRegistry.tabSmeltery : CreativeTabs.REDSTONE);
        setDefaultState(this.blockState.getBaseState().withProperty(POWERED, false).withProperty(INVERTED, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, POWERED, INVERTED);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState()
            .withProperty(POWERED, (meta & 1) != 0)
            .withProperty(INVERTED, (meta & 2) != 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        int meta = 0;
        if (state.getValue(POWERED)) meta |= 1;
        if (state.getValue(INVERTED)) meta |= 2;
        return meta;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileSearedRedstoneController();
    }

    @Override
    public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos) {
        if (!worldIn.isRemote) {
            boolean powered = worldIn.isBlockPowered(pos);
            if (powered != state.getValue(POWERED)) {
                worldIn.setBlockState(pos, state.withProperty(POWERED, powered), 3);
                TileEntity te = worldIn.getTileEntity(pos);
                if (te instanceof TileSearedRedstoneController) {
                    ((TileSearedRedstoneController) te).notifyMasterOfChange();
                }
            }
        }
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn,
            EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!worldIn.isRemote) {
            boolean inverted = !state.getValue(INVERTED);
            worldIn.setBlockState(pos, state.withProperty(INVERTED, inverted), 3);
            TileEntity te = worldIn.getTileEntity(pos);
            if (te instanceof TileSearedRedstoneController) {
                ((TileSearedRedstoneController) te).notifyMasterOfChange();
            }
            ITextComponent msg = new TextComponentTranslation(
                inverted ? "msg.embosslimit.redstone_controller_inverted" : "msg.embosslimit.redstone_controller_normal"
            );
            msg.getStyle().setColor(inverted ? TextFormatting.AQUA : TextFormatting.GOLD);
            playerIn.sendStatusMessage(msg, true);
        }
        return true;
    }
}
