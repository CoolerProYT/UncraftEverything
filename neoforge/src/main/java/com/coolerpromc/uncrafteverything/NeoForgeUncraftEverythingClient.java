package com.coolerpromc.uncrafteverything;

import com.coolerpromc.uncrafteverything.networking.ClientBoundResponseConfigPayload;
import com.coolerpromc.uncrafteverything.networking.ClientBoundUncraftingRecipeSelectionRequestPayload;
import com.coolerpromc.uncrafteverything.networking.ClientBoundUncraftingTableDataPayload;
import com.coolerpromc.uncrafteverything.platform.util.NeoForgePayloadContext;
import com.coolerpromc.uncrafteverything.platform.util.RegistryHandler;
import com.coolerpromc.uncrafteverything.screen.UEMenuTypes;
import com.coolerpromc.uncrafteverything.screen.custom.AutoUncraftingTableScreen;
import com.coolerpromc.uncrafteverything.screen.custom.UncraftingTableScreen;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(value = Constants.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = Constants.MODID, value = Dist.CLIENT)
public class NeoForgeUncraftEverythingClient {
    private static final DeferredRegister<MenuScreens.ScreenConstructor<?, ?>> MENU_SCREENS = DeferredRegister.create(ClientRegistries.MENU_SCREEN, Constants.MODID);

    public NeoForgeUncraftEverythingClient(IEventBus modBus) {
        registerScreen(UEMenuTypes.UNCRAFTING_TABLE_MENU, UncraftingTableScreen::new);
        registerScreen(UEMenuTypes.AUTO_UNCRAFTING_TABLE_MENU, AutoUncraftingTableScreen::new);
        MENU_SCREENS.register(modBus);
    }

    private static <M extends AbstractContainerMenu, S extends Screen & MenuAccess<M>> void registerScreen(RegistryHandler<MenuType<?>, MenuType<M>> menu, MenuScreens.ScreenConstructor<M, S> constructor) {
        MENU_SCREENS.register(menu.id().getPath(), () -> constructor);
    }

    @SubscribeEvent
    public static void onRegisterClientPayloadHandlers(RegisterClientPayloadHandlersEvent event) {
        event.register(ClientBoundResponseConfigPayload.TYPE, (payload, context) -> ClientBoundResponseConfigPayload.ClientHandler.handle(payload, new NeoForgePayloadContext(context)));
        event.register(ClientBoundUncraftingRecipeSelectionRequestPayload.TYPE, (payload, context) -> ClientBoundUncraftingRecipeSelectionRequestPayload.ClientHandler.handle(payload, new NeoForgePayloadContext(context)));
        event.register(ClientBoundUncraftingTableDataPayload.TYPE, (payload, context) -> ClientBoundUncraftingTableDataPayload.ClientHandler.handle(payload, new NeoForgePayloadContext(context)));
    }

    @SubscribeEvent
    public static void onRecipesReceived(RecipesReceivedEvent event) {
        RecipeMap recipes = event.getRecipeMap();
        UncraftEverythingClient.recipesFromServer.clear();
        UncraftEverythingClient.recipesFromServer.addAll(recipes.byType(RecipeType.CRAFTING));
        UncraftEverythingClient.recipesFromServer.addAll(recipes.byType(RecipeType.SMITHING));
    }
}
