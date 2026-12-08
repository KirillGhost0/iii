package com.industrialprotection;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class ShieldBlock extends BaseEntityBlock {
    final int tier;
    ShieldBlock(int tier) { super(Properties.of().strength(4f,8f).requiresCorrectToolForDrops()); this.tier=tier; }
    @Override public RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new ShieldBE(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){return level.isClientSide?null:createTickerHelper(type,IndustrialProtection.BE.get(),ShieldBE::tick);}
    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,net.minecraft.world.entity.LivingEntity placer,net.minecraft.world.item.ItemStack stack){
        super.setPlacedBy(level,pos,state,placer,stack);
        if(!level.isClientSide && placer!=null && level.getBlockEntity(pos) instanceof ShieldBE b){b.owner=placer.getUUID();b.setChanged();}
    }
    @Override public void onRemove(BlockState old,Level level,BlockPos pos,BlockState next,boolean moving){
        if(!old.is(next.getBlock()) && level instanceof net.minecraft.server.level.ServerLevel l && level.getBlockEntity(pos) instanceof ShieldBE b && b.active())Effects.stop(l,b);
        super.onRemove(old,level,pos,next,moving);
    }
    @Override public InteractionResult use(BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
        if(!level.isClientSide && level.getBlockEntity(pos) instanceof ShieldBE b){
            if(player.isShiftKeyDown()) b.toggle(player);
            else if(player instanceof net.minecraft.server.level.ServerPlayer sp)sp.openMenu(new SimpleMenuProvider((id,inv,user)->new ShieldMenu(id,inv,b),state.getBlock().getName()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
