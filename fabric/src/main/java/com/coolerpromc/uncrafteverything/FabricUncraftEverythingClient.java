package com.coolerpromc.uncrafteverything;

import com.coolerpromc.uncrafteverything.command.ModCommands;
import com.coolerpromc.uncrafteverything.networking.ClientBoundResponseConfigPayload;
import com.coolerpromc.uncrafteverything.networking.ClientBoundUncraftingRecipeSelectionRequestPayload;
import com.coolerpromc.uncrafteverything.networking.ClientBoundUncraftingTableDataPayload;
import com.coolerpromc.uncrafteverything.platform.util.FabricClientPayloadContext;
import com.coolerpromc.uncrafteverything.platform.util.RegistryHandler;
import com.coolerpromc.uncrafteverything.screen.UEMenuTypes;
import com.coolerpromc.uncrafteverything.screen.custom.AutoUncraftingTableScreen;
import com.coolerpromc.uncrafteverything.screen.custom.UncraftingTableScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.recipe.v1.sync.ClientRecipeSynchronizedEvent;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.core.Registry;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;

public class FabricUncraftEverythingClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        registerScreen(UEMenuTypes.UNCRAFTING_TABLE_MENU, UncraftingTableScreen::new);
        registerScreen(UEMenuTypes.AUTO_UNCRAFTING_TABLE_MENU, AutoUncraftingTableScreen::new);

        ClientPlayNetworking.registerGlobalReceiver(ClientBoundUncraftingTableDataPayload.TYPE, (payload, context) -> ClientBoundUncraftingTableDataPayload.ClientHandler.handle(payload, new FabricClientPayloadContext(context)));
        ClientPlayNetworking.registerGlobalReceiver(ClientBoundResponseConfigPayload.TYPE, (payload, context) -> ClientBoundResponseConfigPayload.ClientHandler.handle(payload, new FabricClientPayloadContext(context)));
        ClientPlayNetworking.registerGlobalReceiver(ClientBoundUncraftingRecipeSelectionRequestPayload.TYPE, (payload, context) -> ClientBoundUncraftingRecipeSelectionRequestPayload.ClientHandler.handle(payload, new FabricClientPayloadContext(context)));

        ClientCommandRegistrationCallback.EVENT.register((commandDispatcher, _) -> ModCommands.register(commandDispatcher));

        ClientRecipeSynchronizedEvent.EVENT.register((minecraft, synchronizedRecipes) -> {
            UncraftEverythingClient.recipesFromServer.clear();
            UncraftEverythingClient.recipesFromServer.addAll(synchronizedRecipes.getAllOfType(RecipeType.CRAFTING));
            UncraftEverythingClient.recipesFromServer.addAll(synchronizedRecipes.getAllOfType(RecipeType.SMITHING));
        });
    }

    private static <M extends AbstractContainerMenu, S extends Screen & MenuAccess<M>> void registerScreen(RegistryHandler<MenuType<?>, MenuType<M>> menu, MenuScreens.ScreenConstructor<M, S> constructor) {
        Registry.register(BuiltInClientRegistries.MENU_SCREEN, menu.id(), constructor);
    }
}
