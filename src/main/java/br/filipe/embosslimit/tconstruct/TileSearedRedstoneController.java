package br.filipe.embosslimit.tconstruct;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import slimeknights.mantle.multiblock.IMasterLogic;
import slimeknights.mantle.multiblock.MultiServantLogic;

public class TileSearedRedstoneController extends MultiServantLogic {
    private static final BlockPos DUMMY_DEACTIVATED_POS = new BlockPos(0, -999, 0);
    private BlockPos realMasterPos;

    public static boolean isDeactivating(boolean powered, boolean inverted) {
        // Default (not inverted): powered -> deactivate.
        // Inverted: unpowered -> deactivate.
        return inverted ? !powered : powered;
    }

    public boolean isDeactivatingMaster() {
        if (this.world == null) return false;
        IBlockState state = this.world.getBlockState(this.pos);
        if (!(state.getBlock() instanceof BlockSearedRedstoneController)) return false;
        boolean powered = state.getValue(BlockSearedRedstoneController.POWERED);
        boolean inverted = state.getValue(BlockSearedRedstoneController.INVERTED);
        return isDeactivating(powered, inverted);
    }

    @Override
    public boolean hasValidMaster() {
        if (isDeactivatingMaster()) {
            return true;
        }
        return super.hasValidMaster();
    }

    @Override
    public BlockPos getMasterPosition() {
        if (isDeactivatingMaster()) {
            return DUMMY_DEACTIVATED_POS;
        }
        return super.getMasterPosition();
    }

    @Override
    public void overrideMaster(BlockPos masterPos) {
        this.realMasterPos = masterPos;
        if (this.world != null) {
            super.overrideMaster(masterPos);
        }
    }

    @Override
    public boolean setPotentialMaster(IMasterLogic masterLogic, World world, BlockPos masterPos) {
        this.realMasterPos = masterPos;
        return super.setPotentialMaster(masterLogic, world, masterPos);
    }

    @Override
    public boolean setMaster(BlockPos masterPos) {
        this.realMasterPos = masterPos;
        if (this.world != null) {
            return super.setMaster(masterPos);
        }
        return true;
    }

    @Override
    public void removeMaster() {
        this.realMasterPos = null;
        if (this.world != null) {
            super.removeMaster();
        }
    }

    @Override
    public void notifyMasterOfChange() {
        BlockPos target = this.realMasterPos;
        if (target != null && this.world != null) {
            TileEntity te = this.world.getTileEntity(target);
            if (te instanceof IMasterLogic) {
                ((IMasterLogic) te).notifyChange(this, this.pos);
            }
        }
    }

    public BlockPos getRealMasterPos() {
        return this.realMasterPos;
    }

    @Override
    public NBTTagCompound writeCustomNBT(NBTTagCompound tags) {
        tags = super.writeCustomNBT(tags);
        if (this.realMasterPos != null) {
            tags.setLong("RealMasterPos", this.realMasterPos.toLong());
        }
        return tags;
    }

    @Override
    public void readCustomNBT(NBTTagCompound tags) {
        super.readCustomNBT(tags);
        if (tags.hasKey("RealMasterPos")) {
            this.realMasterPos = BlockPos.fromLong(tags.getLong("RealMasterPos"));
        }
    }
}
