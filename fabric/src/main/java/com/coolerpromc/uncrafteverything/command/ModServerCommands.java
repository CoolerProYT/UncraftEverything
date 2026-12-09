package com.coolerpromc.uncrafteverything.command;

import com.coolerpromc.uncrafteverything.compat.ftbquests.QuestHelper;
import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.commands.GameModeCommand;
import net.minecraft.world.entity.player.Player;

public class ModServerCommands {
    public static void registerServer(CommandDispatcher<CommandSourceStack> dispatcher){
        dispatcher.register(Commands.literal("ueconfig")
                .then(Commands.literal("common").requires(PermissionPredicates.custom(ModServerCommands::isCreativeOrHasPermission, false)).executes(s -> 1))
                .then(Commands.literal("exp").requires(PermissionPredicates.custom(ModServerCommands::isCreativeOrHasPermission, false)).executes(s -> 1))
                .then(Commands.literal("progression").requires(PermissionPredicates.custom(ModServerCommands::hasFTBQuest, false)).executes(s -> 1))
                .then(Commands.literal("client").executes(s -> 1)));
    }

    private static boolean isCreativeOrHasPermission(PermissionContext context){
        if (!(context.get(PermissionContext.ENTITY) instanceof Player player)) return false;
        return player.isCreative() || GameModeCommand.PERMISSION_CHECK.check(player.permissions());
    }

    private static boolean hasFTBQuest(PermissionContext context){
        return isCreativeOrHasPermission(context) && QuestHelper.FTBQUESTS_LOADED;
    }

}
