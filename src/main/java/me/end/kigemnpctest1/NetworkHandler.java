package me.end.kigemnpctest1;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class NetworkHandler {
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("end_ai_api", "sync"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            // Erlaubt sowohl Clients mit Protokoll "1" ALS AUCH Spieler ganz ohne Mod (ACCEPTVANILLA)
            version -> PROTOCOL_VERSION.equals(version) || NetworkRegistry.ACCEPTVANILLA.equals(version)
    );

    public static void register() {
        // Kanal wird durch den Aufruf initialisiert
    }
}
