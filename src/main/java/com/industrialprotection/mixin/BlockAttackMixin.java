package com.industrialprotection.mixin;
import com.industrialprotection.Shields;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets="net.mcreator.jujutsucraft.procedures.BlockDestroyAllDirectionProcedure",remap=false)
public abstract class BlockAttackMixin {
    // The uploaded ver51 has exactly this SRG call before each block is processed.
    // Returning true skips only the protected block, before any mutation or NBT write.
    @Redirect(method="execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/LevelAccessor;m_46859_(Lnet/minecraft/core/BlockPos;)Z",remap=false),remap=false,require=1)
    private static boolean industrialProtection$skipProtectedBlock(LevelAccessor access,BlockPos pos,LevelAccessor world,double x,double y,double z,Entity source){
        return access.isEmptyBlock(pos)||Shields.protectBlock(access,pos,source);
    }
}
