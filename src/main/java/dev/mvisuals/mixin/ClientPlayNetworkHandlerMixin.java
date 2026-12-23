package dev.mvisuals.mixin;

import dev.mvisuals.render.MVisualsRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {
    @Shadow
    public abstract net.minecraft.client.world.ClientWorld getWorld();

    @Inject(method = "onEntityStatus", at = @At("HEAD"))
    private void mvisuals$onEntityStatus(EntityStatusS2CPacket packet, CallbackInfo ci) {
        if (packet.getStatus() != 35) return;
        Entity entity = packet.getEntity(getWorld());
        if (entity instanceof PlayerEntity player) {
            MVisualsRenderer.onTotemPop(player);
        }
    }
}
