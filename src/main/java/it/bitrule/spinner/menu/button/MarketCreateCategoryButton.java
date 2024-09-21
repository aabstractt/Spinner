package it.bitrule.spinner.menu.button;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemClock;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.input.InputWrapper;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.menuapi.object.viewer.SessionMenu;
import it.bitrule.spinner.event.MarketCreateCategoryEvent;
import it.bitrule.spinner.event.MarketSearchProductsEvent;
import it.bitrule.spinner.menu.MainMarketEditorMenu;
import it.bitrule.spinner.product.Product;
import lombok.Data;
import lombok.NonNull;

import java.util.Optional;

@Data
public final class MarketCreateCategoryButton implements Button, ButtonClickable {

    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        return new ItemClock()
                .setCustomName(TextFormat.colorize("&r&2&lCrate Category"))
                .setLore(TextFormat.colorize("&r&7Create a new category"));
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        Player source = viewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        SessionMenu sessionMenu = viewer.getCurrentSessionMenu();
        if (sessionMenu == null) return true;

        InventoryMenu inventoryMenu = sessionMenu.getInventoryMenu();
        if (!(inventoryMenu instanceof MainMarketEditorMenu)) return true;

        InputWrapper.listenInput(
                source,
                TextFormat.colorize("&u&l< Editor Mode >&r\n&7Provide a name"),
                inputHandler -> {
                    String textRaw = inputHandler.getTextRaw().trim();
                    if (textRaw.isEmpty()) {
                        source.sendMessage(TextFormat.RED + "The name cannot be empty");

                        return false;
                    }

                    if (textRaw.equalsIgnoreCase("cancel")) {
                        source.sendMessage(TextFormat.DARK_RED + "The operation has been cancelled");

                        return true;
                    }

                    MarketCreateCategoryEvent event = new MarketCreateCategoryEvent(source, textRaw);
                    event.call();

                    Server.getInstance().getScheduler().scheduleDelayedTask(
                            () -> ((MainMarketEditorMenu) inventoryMenu).adjustIntern(),
                            3
                    );

                    MarketSearchProductsEvent searchProductsEvent = new MarketSearchProductsEvent();
                    searchProductsEvent.call();

                    for (Product product : searchProductsEvent.getResults()) {
                        Optional.ofNullable(product.getOptionsEditorMenu())
                                .ifPresent(optionsEditorMenu -> optionsEditorMenu.adjustIntern(product));
                    }

                    return !event.isCancelled();
                }
        );

        return false;
    }
}