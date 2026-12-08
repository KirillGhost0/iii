package com.industrialprotection.mixin;
import com.industrialprotection.Shields;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(targets={ "net.mcreator.jujutsucraft.procedures.KeyReverseCursedTechniqueOnKeyPressedProcedure",
    "net.mcreator.jujutsucraft.procedures.KeyDomainAmplificationOnKeyPressedProcedure" }, remap=false)
public abstract class KeyMixin {
    @Inject(method="execute(Lnet/minecraft/world/entity/Entity;)V", at=@At("HEAD"), cancellable=true, remap=false, require=1)
    private static void industrialProtection$guard(Entity e,CallbackInfo ci) {if(Shields.suppressed(e))ci.cancel();}
}
