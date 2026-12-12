package me.end.kigemnpctest1;

import net.minecraft.server.MinecraftServer;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Öffentliche Schnittstelle (API) für andere Minecraft-Mods.
 */
public class EndAIApiService {

    /**
     * Sendet eine Nachricht an die KI unter Verwendung einer gespeicherten Welt-Rolle.
     *
     * @param roleId        Die ID der Rolle (z. B. "schmied")
     * @param playerMessage Die Nachricht des Spielers an den NPC
     * @return CompletableFuture mit der Antwort der KI (oder null, falls Rolle nicht existiert)
     */
    @Nullable
    public static CompletableFuture<String> askWithRole(String roleId, String playerMessage) {
        RoleManager.RoleData role = RoleManager.getRole(roleId);
        if (role == null) {
            return null;
        }
        return AI.ask(role.context, playerMessage);
    }

    /**
     * Sendet eine freie Anfrage an die KI mit einem eigenen System-Prompt (ohne gespeicherte Rolle).
     *
     * @param customContext Die Rollenbeschreibung / Anweisung für die KI
     * @param playerMessage Die Nachricht des Spielers
     * @return CompletableFuture mit der Antwort der KI
     */
    public static CompletableFuture<String> askCustom(String customContext, String playerMessage) {
        return AI.ask(customContext, playerMessage);
    }

    /**
     * Gibt die Daten (Anzeigename & Kontext) einer Rolle zurück.
     */
    @Nullable
    public static RoleManager.RoleData getRole(String roleId) {
        return RoleManager.getRole(roleId);
    }

    /**
     * Prüft, ob eine Rolle in der aktuellen Welt existiert.
     */
    public static boolean hasRole(String roleId) {
        return RoleManager.getRole(roleId) != null;
    }

    /**
     * Gibt alle verfügbaren Rollen-IDs der aktuellen Welt zurück (z. B. für eigene Commands/GUIs).
     */
    public static Set<String> getAllRoleIds() {
        return Collections.unmodifiableSet(RoleManager.getRoleIds());
    }

    /**
     * Ermöglicht es anderen Mods, per Code neue Welt-Rollen anzulegen.
     */
    public static boolean registerRole(MinecraftServer server, String id, String displayName, String context) {
        return RoleManager.createRole(server, id, displayName, context);
    }
}
