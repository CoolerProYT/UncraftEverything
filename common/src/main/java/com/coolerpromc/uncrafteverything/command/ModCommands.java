package com.coolerpromc.uncrafteverything.command;

import com.coolerpromc.uncrafteverything.compat.ftbquests.QuestHelper;
import com.coolerpromc.uncrafteverything.networking.ServerBoundRequestConfigPayload;
import com.coolerpromc.uncrafteverything.platform.Services;
import com.coolerpromc.uncrafteverything.screen.custom.FTBQuestsProgressionConfigScreen;
import com.coolerpromc.uncrafteverything.screen.custom.PerItemExpConfigScreen;
import com.coolerpromc.uncrafteverything.screen.custom.UEClientConfigScreen;
import com.coolerpromc.uncrafteverything.screen.custom.UEConfigScreen;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.GameModeCommand;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.PermissionSetSupplier;
import net.minecraft.world.entity.player.Player;

public class ModCommands {
    public static <T extends PermissionSetSupplier> void register(CommandDispatcher<T> dispatcher){
        dispatcher.register(LiteralArgumentBuilder.<T>literal("ueconfig")
                .then(LiteralArgumentBuilder.<T>literal("common").requires(Commands.hasPermission(CreativeOrPermissionCheck.INSTANCE)).executes(ModCommands::common))
                .then(LiteralArgumentBuilder.<T>literal("exp").requires(Commands.hasPermission(CreativeOrPermissionCheck.INSTANCE)).executes(ModCommands::exp))
                .then(LiteralArgumentBuilder.<T>literal("progression").requires(Commands.hasPermission(FTBQuestCheck.INSTANCE)).executes(ModCommands::progression))
                .then(LiteralArgumentBuilder.<T>literal("client").executes(ModCommands::client)));
    }

    private static boolean isCreativeOrHasPermission(){
        Player player = Minecraft.getInstance().player;
        if (player == null) return false;

        return player.isCreative() || GameModeCommand.PERMISSION_CHECK.check(player.permissions());
    }

    private enum CreativeOrPermissionCheck implements PermissionCheck {
        INSTANCE;

        private static final MapCodec<CreativeOrPermissionCheck> MAP_CODEC = MapCodec.unit(INSTANCE);

        @Override
        public boolean check(PermissionSet source) {
            return isCreativeOrHasPermission();
        }

        @Override
        public MapCodec<CreativeOrPermissionCheck> codec() {
            return MAP_CODEC;
        }
    }

    private enum FTBQuestCheck implements PermissionCheck {
        INSTANCE;

        private static final MapCodec<FTBQuestCheck> MAP_CODEC = MapCodec.unit(INSTANCE);

        @Override
        public boolean check(PermissionSet source) {
            return isCreativeOrHasPermission() && QuestHelper.FTBQUESTS_LOADED;
        }

        @Override
        public MapCodec<FTBQuestCheck> codec() {
            return MAP_CODEC;
        }
    }

    private static <T extends PermissionSetSupplier> int common(CommandContext<T> context){
        Minecraft.getInstance().schedule(() -> {
            Services.NETWORK.sendToServer(new ServerBoundRequestConfigPayload());
            Minecraft.getInstance().gui.setScreen(new UEConfigScreen(Component.translatable("screen.uncrafteverything.uncraft_everything_config")));
        });
        return 1;
    }

    private static <T extends PermissionSetSupplier> int exp(CommandContext<T> context){
        Minecraft.getInstance().schedule(() -> {
            Services.NETWORK.sendToServer(new ServerBoundRequestConfigPayload());
            Minecraft.getInstance().gui.setScreen(new PerItemExpConfigScreen(Component.translatable("screen.uncrafteverything.per_item_xp_config")));
        });
        return 1;
    }

    private static <T extends PermissionSetSupplier> int client(CommandContext<T> context){
        Minecraft.getInstance().schedule(() -> {
            Minecraft.getInstance().gui.setScreen(new UEClientConfigScreen(Component.translatable("screen.uncrafteverything.uncraft_everything_client_config")));
        });
        return 1;
    }

    private static <T extends PermissionSetSupplier> int progression(CommandContext<T> context){
        Minecraft.getInstance().schedule(() -> {
            Services.NETWORK.sendToServer(new ServerBoundRequestConfigPayload());
            Minecraft.getInstance().gui.setScreen(new FTBQuestsProgressionConfigScreen(Component.translatable("screen.uncrafteverything.ftb_quest_progression_config")));
        });
        return 1;
    }
}