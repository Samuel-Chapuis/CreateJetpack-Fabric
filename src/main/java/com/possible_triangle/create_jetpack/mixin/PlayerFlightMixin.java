package com.possible_triangle.create_jetpack.mixin;

import com.possible_triangle.create_jetpack.flight.JetpackFlightHandler;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerFlightMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void createJetpack$tickJetpack(CallbackInfo ci) {
        JetpackFlightHandler.tickPlayer((Player) (Object) this);
    }
}
