package me.end.kigemnpctest1;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

@Mod.EventBusSubscriber(modid = EndAIAPIClient.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config {

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.ConfigValue<String> GEMINI_API_KEY = BUILDER
            .comment("Dein persönlicher Google Gemini API Key (bekommst du kostenlos im Google AI Studio)")
            .define("geminiApiKey", "HIER_API_KEY_EINTRAGEN");

    private static final ForgeConfigSpec.ConfigValue<String> GEMINI_MODEL = BUILDER
            .comment("Das verwendete Gemini-Modell (z. B. gemini-3.5-flash-lite oder gemini-3.0-flash)")
            .define("geminiModel", "gemini-3.5-flash-lite");

    static final ForgeConfigSpec SPEC = BUILDER.build();

    public static String apiKey;
    public static String model;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        apiKey = GEMINI_API_KEY.get();
        model = GEMINI_MODEL.get();
    }
}
