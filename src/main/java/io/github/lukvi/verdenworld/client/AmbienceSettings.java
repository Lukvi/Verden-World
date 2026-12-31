package io.github.lukvi.verdenworld.client;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

import io.github.lukvi.verdenworld.core.AmbienceLevel;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;

/** Comando /efeitos, só no cliente; a escolha fica guardada em config/verden_efeitos.txt. */
public final class AmbienceSettings {
    private static AmbienceLevel level = AmbienceLevel.COMPLETOS;

    private AmbienceSettings() { }

    public static boolean runs(long time) {
        return level.runs(time);
    }

    public static boolean off() {
        return level == AmbienceLevel.DESLIGADOS;
    }

    public static void register() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("verden_efeitos.txt");
        try {
            if (Files.exists(file)) level = AmbienceLevel.parse(Files.readString(file));
        } catch (IOException ignored) {
            // Sem leitura, vale o padrão.
        }
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> {
            var command = literal("efeitos").executes(context -> {
                context.getSource().sendFeedback(Text.literal("Efeitos de ambiente: " + name(level)
                        + ". Use /efeitos completos, leves ou desligados."));
                return 1;
            });
            for (AmbienceLevel choice : AmbienceLevel.values()) {
                command.then(literal(name(choice)).executes(context -> {
                    level = choice;
                    String saved = "";
                    try {
                        Files.writeString(file, choice.name());
                    } catch (IOException error) {
                        saved = " (não foi possível salvar a escolha)";
                    }
                    context.getSource().sendFeedback(Text.literal("Efeitos de ambiente: " + name(choice) + saved));
                    return 1;
                }));
            }
            dispatcher.register(command);
        });
    }

    private static String name(AmbienceLevel value) {
        return value.name().toLowerCase(java.util.Locale.ROOT);
    }
}
