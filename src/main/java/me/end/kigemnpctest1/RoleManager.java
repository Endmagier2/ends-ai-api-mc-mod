package me.end.kigemnpctest1;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

public class RoleManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String, RoleData> ROLES = new HashMap<>();

    public static class RoleData {
        public String displayName;
        public String context;

        public RoleData(String displayName, String context) {
            this.displayName = displayName;
            this.context = context;
        }
    }

    // Speicherort: <WeltOrdner>/end_ai_api/roles/
    private static Path getRolesDir(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve("end_ai_api").resolve("roles");
    }

    public static boolean createRole(MinecraftServer server, String id, String displayName, String context) {
        String cleanId = id.toLowerCase().replaceAll("[^a-z0-9_-]", "");
        if (cleanId.isEmpty()) return false;

        try {
            Path rolesDir = getRolesDir(server);
            Files.createDirectories(rolesDir);
            Path file = rolesDir.resolve(cleanId + ".json");
            RoleData data = new RoleData(displayName, context);

            Files.writeString(file, GSON.toJson(data));
            ROLES.put(cleanId, data);
            return true;
        } catch (IOException e) {
            EndAIAPIClient.LOGGER.error("Konnte Rolle {} nicht speichern", cleanId, e);
            return false;
        }
    }

    public static void loadAllRoles(MinecraftServer server) {
        ROLES.clear();
        try {
            Path rolesDir = getRolesDir(server);
            Files.createDirectories(rolesDir);
            try (Stream<Path> files = Files.list(rolesDir)) {
                files.filter(path -> path.toString().endsWith(".json")).forEach(path -> {
                    try {
                        String json = Files.readString(path);
                        RoleData data = GSON.fromJson(json, RoleData.class);
                        String id = path.getFileName().toString().replace(".json", "").toLowerCase();
                        if (data != null && data.context != null) {
                            ROLES.put(id, data);
                        }
                    } catch (Exception e) {
                        EndAIAPIClient.LOGGER.error("Fehler beim Laden der Datei: {}", path, e);
                    }
                });
            }
            EndAIAPIClient.LOGGER.info("{} Rollen für diese Welt geladen.", ROLES.size());
        } catch (IOException e) {
            EndAIAPIClient.LOGGER.error("Fehler beim Lesen des Rollen-Ordners", e);
        }
    }

    public static RoleData getRole(String id) {
        return ROLES.get(id.toLowerCase());
    }

    public static Set<String> getRoleIds() {
        return ROLES.keySet();
    }
}
