package net.kruzzikkron.montesiaresearch;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.Team;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;

/** Comandos de admin para probar: /montesia completar <id> y /montesia reiniciar */
public final class ResearchCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("montesia")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("completar")
                        .then(Commands.argument("id", ResourceLocationArgument.id())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggestResource(
                                        ResearchManager.INSTANCE.catalog().keySet(), builder))
                                .executes(ctx -> {
                                    var id = ResourceLocationArgument.getId(ctx, "id");
                                    if (!ResearchManager.INSTANCE.catalog().containsKey(id)) {
                                        ctx.getSource().sendFailure(Component.literal("No existe: " + id));
                                        return 0;
                                    }
                                    TeamProgress.get(ctx.getSource().getServer())
                                            .complete(teamOf(ctx.getSource()).getId(), id);
                                    ctx.getSource().sendSuccess(() -> Component.literal("Completada: " + id), true);
                                    return 1;
                                })))
                .then(Commands.literal("reiniciar")
                        .executes(ctx -> {
                            TeamProgress.get(ctx.getSource().getServer()).reset(teamOf(ctx.getSource()).getId());
                            ctx.getSource().sendSuccess(() -> Component.literal("Progreso reiniciado"), true);
                            return 1;
                        })));
    }

    private static Team teamOf(CommandSourceStack source) throws CommandSyntaxException {
        return FTBTeamsAPI.api().getManager().getTeamForPlayer(source.getPlayerOrException()).orElseThrow();
    }
}
