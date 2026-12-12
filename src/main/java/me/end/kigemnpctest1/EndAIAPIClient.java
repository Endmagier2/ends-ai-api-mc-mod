package me.end.kigemnpctest1;

import com.mojang.logging.LogUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(EndAIAPIClient.MODID)
public class EndAIAPIClient {

    public static final String MODID = "end_ai_api_client";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EndAIAPIClient() {
        // Sperre, falls die Client-Mod auf einem Dedicated Server installiert wurde
        if (FMLEnvironment.dist == Dist.DEDICATED_SERVER) {
            throw new IllegalStateException(
                    "\n====================================================================\n" +
                            "[EndAIApi] FEHLER: Du hast die CLIENT-Version auf einem Server installiert!\n" +
                            "Bitte entferne diese Datei und benutze stattdessen die SERVER-Version.\n" +
                            "===================================================================="
            );
        }

        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::commonSetup);

        MinecraftForge.EVENT_BUS.register(this);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        NetworkHandler.register();
        LOGGER.info("EndAIApi (Client) erfolgreich geladen!");
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        // Wird nur im Singleplayer ausgelöst; auf fremden Servern bleibt der Client passiv
        RoleManager.loadAllRoles(event.getServer());
    }
}
