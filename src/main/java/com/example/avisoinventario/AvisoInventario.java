package com.example.avisoinventario;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

public class AvisoInventario implements ClientModInitializer {
    private boolean estabaLleno = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            LocalPlayer player = client.player;
            if (player == null) {
                estabaLleno = false;
                return;
            }

            // Los 36 huecos normales (sin armadura ni mano secundaria)
            boolean lleno = player.getInventory().getNonEquipmentItems()
                    .stream().noneMatch(ItemStack::isEmpty);

            // Avisa solo en el momento en que pasa a estar lleno
            if (lleno && !estabaLleno) {
                player.sendOverlayMessage(
                        Component.literal("¡Inventario lleno!").withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
                player.playSound(SoundEvents.NOTE_BLOCK_PLING.value(), 1.0F, 0.6F);
            }
            estabaLleno = lleno;
        });
    }
}
