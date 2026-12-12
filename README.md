# EndAIApi

**EndAIApi** is a lightweight library mod for **Minecraft Forge 1.20.1** that provides an easy-to-use Java API for integrating **Google Gemini AI** into other mods—such as custom NPCs, interactive villagers, quests, or dynamic chat systems.

Instead of handling HTTP requests, JSON parsing, API keys, and timeouts in every single mod, developers can simply hook into `EndAIApiService` and get clean, asynchronous AI responses.

## IMPORTENT
Real Source Code wll be uploaded  soon!

---

## ✨ Key Features

* **Simple Developer API:** Request AI responses asynchronously (`CompletableFuture<String>`) using predefined world roles or custom system prompts.
* **Per-World Role System:** Roles (display name & system context) are stored as clean `.json` files directly inside each world folder (`<world>/end_ai_api/roles/`), making maps and servers easy to share and customize.
* **Built-in Stability:** Includes automatic timeouts and retry handling when the Gemini API experiences high demand.
* **Client & Server Separation:**
  * **Server Edition (`end_ai_api_server`):** Runs exclusively on dedicated servers. **Vanilla players without the mod can still join** and interact with server-side AI features.
  * **Client Edition (`end_ai_api_client`):** Works seamlessly in singleplayer and verifies that multiplayer servers have the Server Edition installed before connecting.
* **Optional Debug Commands:** Includes OP-only `/ai` commands (`create`, `reload`, `chat`) for testing—disabled by default on servers (`enableDebugCommands = false`).

---

## ⚙️ Setup & Configuration

1. Get a free API key from **Google AI Studio**.
2. Start your game or server once to generate the config file:
   * Client: `config/end_ai_api_client-common.toml`
   * Server: `config/end_ai_api_server-common.toml`
3. Paste your API key into `geminiApiKey` and adjust `geminiModel` if needed (default: `gemini-3.5-flash-lite`).

> ⚠️ **Important:** Do not install the Client Edition on a dedicated server—use the dedicated Server Edition instead.

---

## 🛠️ For Mod Developers

Add the EndAIApi `.jar` to your project's `libs/` folder and call `EndAIApiService` from your code:

```java
// Ask the AI using a saved world role
if (EndAIApiService.hasRole("blacksmith")) {
    EndAIApiService.askWithRole("blacksmith", "Do you have an iron sword?")
        .thenAccept(reply -> {
            server.execute(() -> {
                player.sendSystemMessage(Component.literal(reply));
            });
        });
}

// Or send a custom prompt directly
EndAIApiService.askCustom("You are a grumpy Minecraft villager.", "Hello!")
    .thenAccept(reply -> {
        // Handle reply on server thread
    });
```

### Available API Methods (`EndAIApiService`)
* `askWithRole(String roleId, String playerMessage)`
* `askCustom(String customContext, String playerMessage)`
* `getRole(String roleId)` / `hasRole(String roleId)`
* `getAllRoleIds()`
* `registerRole(MinecraftServer server, String id, String displayName, String context)`
