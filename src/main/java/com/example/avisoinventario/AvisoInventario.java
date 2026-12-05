package com.example.avisoinventario;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

public class AvisoInventario implements ClientModInitializer {
    private static final int DURACION = 20 * 10; // 20 ticks = 1 segundo
    private static final String MENSAJE = "¡Inventario lleno! Vacíalo o no podrás recoger objetos nuevos";

    private boolean estabaLleno = false;
    private int ticksRestantes = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            LocalPlayer player = client.player;
            if (player == null) {
                estabaLleno = false;
                ticksRestantes = 0;
                return;
            }

            // Los 36 huecos normales (sin armadura ni mano secundaria)
            boolean lleno = player.getInventory().getNonEquipmentItems()
                    .stream().noneMatch(ItemStack::isEmpty);

            // Avisa solo en el momento en que pasa a estar lleno
            if (lleno && !estabaLleno) {
                ticksRestantes = DURACION;
                player.playSound(SoundEvents.NOTE_BLOCK_PLING.value(), 1.0F, 0.6F);
            }
            if (!lleno) {
                ticksRestantes = 0;
            }

            // Reenvía el mensaje cada segundo para que no se desvanezca
            if (ticksRestantes > 0) {
                if (ticksRestantes % 20 == 0) {
                    player.sendOverlayMessage(
                            Component.literal(MENSAJE).withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
                }
                ticksRestantes--;
            }
            estabaLleno = lleno;
        });
    }
}
