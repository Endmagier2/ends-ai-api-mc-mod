package me.end.kigemnpctest1;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = EndAIAPIServer.MODID)
public class AICommands {

    private static final SuggestionProvider<CommandSourceStack> ROLE_SUGGESTIONS = (context, builder) ->
            SharedSuggestionProvider.suggest(RoleManager.getRoleIds(), builder);

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        // Nur registrieren, wenn in der Config ausdrücklich auf true gesetzt!
        if (!Config.enableDebugCommands) {
            return;
        }

        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("ai")
                .requires(source -> source.hasPermission(2)) // NUR für OPs (Permission-Level 2) und Konsole!
                // 1. /ai create <id> <anzeigename> <kontext>
                .then(Commands.literal("create")
                        .then(Commands.argument("id", StringArgumentType.word())
                                .then(Commands.argument("name", StringArgumentType.string())
                                        .then(Commands.argument("kontext", StringArgumentType.greedyString())
                                                .executes(ctx -> {
                                                    String id = StringArgumentType.getString(ctx, "id");
                                                    String name = StringArgumentType.getString(ctx, "name");
                                                    String kontext = StringArgumentType.getString(ctx, "kontext");
                                                    MinecraftServer server = ctx.getSource().getServer();

                                                    if (RoleManager.createRole(server, id, name, kontext)) {
                                                        ctx.getSource().sendSuccess(() -> Component.literal(
                                                                "§aRolle '§e" + id + "§a' in dieser Welt erstellt! Pfad: §7<WeltOrdner>/end_ai_api/roles/" + id.toLowerCase() + ".json"
                                                        ), false);
                                                        return 1;
                                                    } else {
                                                        ctx.getSource().sendFailure(Component.literal("§cFehler beim Erstellen der Rolle!"));
                                                        return 0;
                                                    }
                                                })))))

                // 2. /ai reload
                .then(Commands.literal("reload")
                        .executes(ctx -> {
                            RoleManager.loadAllRoles(ctx.getSource().getServer());
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    "§aAlle Welt-Rollen neu geladen! (" + RoleManager.getRoleIds().size() + " gefunden)"
                            ), false);
                            return 1;
                        }))

                // 3. /ai chat <rolle> <nachricht>
                .then(Commands.literal("chat")
                        .then(Commands.argument("rolle", StringArgumentType.word())
                                .suggests(ROLE_SUGGESTIONS)
                                .then(Commands.argument("nachricht", StringArgumentType.greedyString())
                                        .executes(ctx -> {
                                            String roleId = StringArgumentType.getString(ctx, "rolle");
                                            String nachricht = StringArgumentType.getString(ctx, "nachricht");
                                            CommandSourceStack source = ctx.getSource();

                                            RoleManager.RoleData role = RoleManager.getRole(roleId);
                                            if (role == null) {
                                                source.sendFailure(Component.literal("§cRolle '" + roleId + "' existiert nicht in dieser Welt!"));
                                                return 0;
                                            }

                                            source.sendSystemMessage(Component.literal("§7[" + role.displayName + " überlegt...]"));
                                            MinecraftServer server = source.getServer();

                                            AI.ask(role.context, nachricht).thenAccept(antwort -> {
                                                server.execute(() -> {
                                                    source.sendSystemMessage(Component.literal("§6<" + role.displayName + "> §f" + antwort));
                                                });
                                            });
                                            return 1;
                                        }))))
        );
    }
}
