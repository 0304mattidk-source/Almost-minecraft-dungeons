package dk.mattidk.amd;

import java.nio.file.*;
import java.util.Properties;
import java.io.IOException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.text.Text;
import static net.minecraft.server.command.CommandManager.*;
import static com.mojang.brigadier.arguments.IntegerArgumentType.*;

final class Rules {
    private static Path file;
    private static final Properties values = new Properties();

    enum Rule {
        enabled(1,0,1), air(0,0,1), speed(115,40,180), cooldown(Dash.COOLDOWN,10,400);
        final int initial, min, max;
        Rule(int initial, int min, int max) {
            this.initial = initial;
            this.min = min;
            this.max = max;
        }
        int get() {
            try {
                return Math.clamp(Integer.parseInt(values.getProperty(name())), min, max);
            } catch (NumberFormatException e) { return initial; }
        }
    }

    static boolean enabled() { return Rule.enabled.get() == 1; }
    static boolean air() { return Rule.air.get() == 1; }
    static int speed() { return Rule.speed.get(); }
    static int cooldown() { return Rule.cooldown.get(); }

    static void load(Path path) {
        file = path;
        values.clear();
        if (Files.exists(file)) try (var in = Files.newInputStream(file)) {
            values.load(in);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Cannot read AMD settings: " + e);
        }
    }

    static void commands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> {
            var root = literal("amd").requires(source -> {
                var player = source.getPlayer();
                var server = source.getServer();
                if (player == null) return source.hasPermissionLevel(4);
                return server.isHost(player.getGameProfile())
                    || server.getPlayerManager().getOpList().get(player.getGameProfile()) != null;
            }).executes(ctx -> {
                ctx.getSource().sendFeedback(() -> Text.literal("Dash enabled=" + enabled()
                    + " | air=" + air() + " | speed=" + speed() + " | cooldown=" + cooldown()), false);
                return 1;
            });
            for (Rule rule : Rule.values()) {
                root.then(literal(rule.name()).then(argument("value", integer(rule.min, rule.max))
                    .executes(ctx -> {
                        Properties next = new Properties();
                        next.putAll(values);
                        next.setProperty(rule.name(), Integer.toString(getInteger(ctx, "value")));
                        try (var out = Files.newOutputStream(file)) {
                            next.store(out, "Almost Minecraft Dungeons");
                        } catch (IOException e) {
                            ctx.getSource().sendError(Text.literal("Could not save amd.properties"));
                            return 0;
                        }
                        values.putAll(next);
                        ctx.getSource().sendFeedback(() -> Text.literal("AMD " + rule + " = " + rule.get()), true);
                        return 1;
                    })));
            }
            dispatcher.register(root);
        });
    }
}
