package com.supermartijn642.core.block;

import com.supermartijn642.core.registry.Registries;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

/**
 * Created 1/26/2021 by SuperMartijn642
 */
public abstract class BaseBlockEntity extends TileEntity {

    private final BaseBlockEntityType<?> type;

    // Used for block drops
    boolean destroyedByCreativePlayer = false;
    /**
     * Create's contraptions call {@link #getUpdatePacket()} when placing back blocks, so this should be {@code true} initially
     */
    private boolean dataChanged = true;

    public BaseBlockEntity(BaseBlockEntityType<?> type){
        super();
        this.type = type;

        // Add the block entity's class to type's list of classes
        type.blockEntityClasses.add(this.getClass());
    }

    /**
     * Marks the tile entity as dirty and send an update packet to clients.
     */
    public void dataChanged(){
        this.dataChanged = true;
        this.markDirty();
        this.world.notifyBlockUpdate(this.pos, this.getBlockState(), this.getBlockState(), 2 | 4);
    }

    /**
     * Writes tile entity data to be saved with the chunk.
     * The stored data will be read in {@link #readData(NBTTagCompound)}.
     * @return a {@link NBTTagCompound} with the stored data
     */
    protected abstract NBTTagCompound writeData();

    /**
     * Writes tile entity data to be sent to the client.
     * The stored data will be read in {@link #readData(NBTTagCompound)}.
     * @return a {@link NBTTagCompound} with the stored client data
     */
    protected NBTTagCompound writeClientData(){
        return this.writeData();
    }

    /**
     * Writes tile entity data to be stored on item stacks.
     * The stored data will be read in {@link #readData(NBTTagCompound)}.
     * @return a {@link NBTTagCompound} with the stored item stack data
     */
    protected NBTTagCompound writeItemStackData(){
        return this.writeData();
    }

    /**
     * Reads data stored by {@link #writeData()}, {@link #writeClientData()},
     * and {@link #writeItemStackData()}.
     * @param tag data to be read
     */
    protected abstract void readData(NBTTagCompound tag);

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound){
        super.writeToNBT(compound);
        // Replace the 'id' key
        compound.setString("id", Registries.BLOCK_ENTITY_TYPES.getIdentifier(this.type).toString());
        NBTTagCompound data = this.writeData();
        if(data != null && !data.hasNoTags())
            compound.setTag("data", data);
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt){
        super.readFromNBT(nbt);
        this.readData(nbt.hasKey("data", Constants.NBT.TAG_COMPOUND) ? nbt.getCompoundTag("data") : new NBTTagCompound());
    }

    @Override
    public NBTTagCompound getUpdateTag(){
        NBTTagCompound tag = super.writeToNBT(new NBTTagCompound());
        NBTTagCompound data = this.writeClientData();
        if(data != null)
            tag.setTag("data", data);
        return tag;
    }

    @Override
    public SPacketUpdateTileEntity getUpdatePacket(){
        if(this.dataChanged){
            this.dataChanged = false;
            NBTTagCompound tag = new NBTTagCompound();
            NBTTagCompound data = this.writeClientData();
            if(data != null)
                tag.setTag("data", data);
            return new SPacketUpdateTileEntity(this.pos, 0, tag);
        }
        return null;
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt){
        NBTTagCompound tag = pkt.getNbtCompound();
        if(tag != null && tag.hasKey("data", Constants.NBT.TAG_COMPOUND))
            this.readData(tag.getCompoundTag("data"));
    }

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState){
        return oldState.getBlock() != newState.getBlock() || !newState.getBlock().hasTileEntity(newState);
    }

    public IBlockState getBlockState(){
        return this.world.getBlockState(this.pos);
    }

    public BaseBlockEntityType<?> getType(){
        return this.type;
    }
}
