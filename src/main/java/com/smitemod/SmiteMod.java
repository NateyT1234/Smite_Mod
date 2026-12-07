package com.smitemod;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@Mod(SmiteMod.MODID)
@EventBusSubscriber(modid = SmiteMod.MODID)
public class SmiteMod {
    public static final String MODID = "smitemod";

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(
            Commands.literal("smite")
                .requires(src -> src.hasPermission(2)) // ops only
                .then(Commands.argument("target", EntityArgument.player())
                    .executes(SmiteMod::smite))
        );
    }

    private static int smite(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
        ServerLevel level = target.serverLevel();

        // Lightning strike at the player's position
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(target.getX(), target.getY(), target.getZ());
            level.addFreshEntity(bolt);
        }

        // Uses the "generic kill" damage type (same as /kill), which bypasses
        // invulnerability, so it works in creative and spectator mode too.
        target.kill();

        ctx.getSource().sendSuccess(
            () -> Component.literal("Smote ").append(target.getDisplayName()), true);
        return 1;
    }
}
