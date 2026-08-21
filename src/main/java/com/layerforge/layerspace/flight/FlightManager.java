/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$PlayerTickEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.layerforge.layerspace.flight;

import com.layerforge.layerspace.LayerForgeMod;
import com.layerforge.layerspace.config.LayerForgeConfig;
import com.layerforge.layerspace.data.Layer;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="layerforge", bus=Mod.EventBusSubscriber.Bus.FORGE)
public class FlightManager {
    private static final Map<UUID, PlayerFlightState> flightStates = new HashMap<UUID, PlayerFlightState>();
    private static final Map<UUID, Boolean> ourFlightEnabled = new HashMap<UUID, Boolean>();
    private static final Map<UUID, Boolean> manualToggle = new HashMap<UUID, Boolean>();
    private static final Map<UUID, Vec3> lastPositions = new HashMap<UUID, Vec3>();

    public static void onLayerChanged(ServerPlayer player, Layer newLayer, boolean isBaseLayer) {
        if (!((Boolean)LayerForgeConfig.ENABLE_LAYER_FLIGHT.get()).booleanValue()) {
            return;
        }
        UUID playerId = player.getUUID();
        if (!isBaseLayer) {
            FlightManager.enableFlight(player);
        } else {
            FlightManager.disableFlight(player);
        }
        manualToggle.remove(playerId);
    }

    public static void enableFlight(ServerPlayer player) {
        UUID playerId = player.getUUID();
        if (player.isSpectator()) {
            return;
        }
        if (ourFlightEnabled.getOrDefault(playerId, false).booleanValue()) {
            return;
        }
        if (!flightStates.containsKey(playerId)) {
            PlayerFlightState state = new PlayerFlightState();
            state.originalMayfly = player.getAbilities().mayfly;
            state.originalFlying = player.getAbilities().flying;
            state.originalFlySpeed = player.getAbilities().getFlyingSpeed();
            state.wasCreative = player.isCreative();
            state.wasSpectator = player.isSpectator();
            flightStates.put(playerId, state);
        }
        if (!player.isCreative() && ((Boolean)LayerForgeConfig.RESPECT_EXTERNAL_FLIGHT.get()).booleanValue() && FlightManager.hasExternalFlightSource(player)) {
            LayerForgeMod.LOGGER.debug("\u73a9\u5bb6 {} \u5df2\u6709\u5916\u90e8\u98de\u884c\u6e90\uff0c\u4e0d\u542f\u7528LayerForge\u98de\u884c", (Object)playerId);
            return;
        }
        player.getAbilities().mayfly = true;
        player.getAbilities().flying = true;
        float flySpeed = 0.05f * ((Double)LayerForgeConfig.FLIGHT_SPEED_MULTIPLIER.get()).floatValue();
        player.getAbilities().setFlyingSpeed(flySpeed);
        player.onUpdateAbilities();
        ourFlightEnabled.put(playerId, true);
        LayerForgeMod.LOGGER.debug("\u5df2\u4e3a\u73a9\u5bb6 {} \u542f\u7528LayerForge\u98de\u884c\uff0c\u901f\u5ea6\u500d\u7387: {}", (Object)playerId, LayerForgeConfig.FLIGHT_SPEED_MULTIPLIER.get());
    }

    public static void disableFlight(ServerPlayer player) {
        UUID playerId = player.getUUID();
        if (player.isSpectator()) {
            flightStates.remove(playerId);
            ourFlightEnabled.remove(playerId);
            return;
        }
        if (!ourFlightEnabled.getOrDefault(playerId, false).booleanValue()) {
            flightStates.remove(playerId);
            return;
        }
        PlayerFlightState state = flightStates.remove(playerId);
        if (state != null) {
            player.getAbilities().mayfly = state.originalMayfly;
            player.getAbilities().flying = state.originalFlying;
            player.getAbilities().setFlyingSpeed(state.originalFlySpeed);
            player.onUpdateAbilities();
        }
        ourFlightEnabled.remove(playerId);
        LayerForgeMod.LOGGER.debug("\u5df2\u4e3a\u73a9\u5bb6 {} \u6062\u590d\u539f\u59cb\u98de\u884c\u72b6\u6001", (Object)playerId);
    }

    public static void toggleFlight(ServerPlayer player) {
        boolean newToggle;
        UUID playerId = player.getUUID();
        if (!ourFlightEnabled.getOrDefault(playerId, false).booleanValue()) {
            FlightManager.enableFlight(player);
            return;
        }
        player.getAbilities().flying = newToggle = manualToggle.getOrDefault(playerId, true) == false;
        player.onUpdateAbilities();
        manualToggle.put(playerId, newToggle);
    }

    private static boolean hasExternalFlightSource(ServerPlayer player) {
        if (player.isFallFlying()) {
            return true;
        }
        if (player.hasEffect(MobEffects.LEVITATION)) {
            return true;
        }
        if (player.getAbilities().mayfly && !player.isCreative()) {
            return true;
        }
        UUID playerId = player.getUUID();
        Vec3 currentPos = player.position();
        Vec3 lastPos = lastPositions.get(playerId);
        if (lastPos != null) {
            boolean ascending;
            double dy = currentPos.y - lastPos.y;
            boolean bl = ascending = dy > 0.1 && player.getDeltaMovement().y > 0.0;
            if (ascending) {
                lastPositions.put(playerId, currentPos);
                return true;
            }
        }
        lastPositions.put(playerId, currentPos);
        return false;
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Player player = event.player;
        if (!(player instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer serverPlayer = (ServerPlayer)player;
        if (serverPlayer.level().isClientSide()) {
            return;
        }
        UUID playerId = serverPlayer.getUUID();
        if (ourFlightEnabled.getOrDefault(playerId, false).booleanValue()) {
            boolean manualState;
            if (serverPlayer.isSpectator()) {
                return;
            }
            if (serverPlayer.isFallFlying()) {
                return;
            }
            if (!serverPlayer.getAbilities().mayfly) {
                serverPlayer.getAbilities().mayfly = true;
            }
            if ((manualState = manualToggle.getOrDefault(playerId, true).booleanValue()) && !serverPlayer.getAbilities().flying) {
                serverPlayer.getAbilities().flying = true;
                serverPlayer.onUpdateAbilities();
            }
            if (((Boolean)LayerForgeConfig.FLIGHT_CANCEL_FALL_DAMAGE.get()).booleanValue() && serverPlayer.fallDistance > 0.0f) {
                serverPlayer.fallDistance = 0.0f;
            }
        }
    }

    public static void cleanupPlayer(UUID playerId) {
        flightStates.remove(playerId);
        ourFlightEnabled.remove(playerId);
        manualToggle.remove(playerId);
        lastPositions.remove(playerId);
    }

    public static boolean isOurFlightEnabled(UUID playerId) {
        return ourFlightEnabled.getOrDefault(playerId, false);
    }

    private static class PlayerFlightState {
        boolean originalMayfly;
        boolean originalFlying;
        float originalFlySpeed;
        boolean wasCreative;
        boolean wasSpectator;

        private PlayerFlightState() {
        }
    }
}

