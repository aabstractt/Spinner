package it.bitrule.spinner.menu.product.button;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.item.Item;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.buttons.ButtonDroppable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.menuapi.object.viewer.SessionMenu;
import it.bitrule.spinner.event.MarketRemoveProductEvent;
import it.bitrule.spinner.event.MarketStartEditProductEvent;
import it.bitrule.spinner.menu.MainMarketEditorMenu;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor @Getter
public final class MarketProductEditorButton implements Button, ButtonDroppable, ButtonClickable {

    /**
     * The id of the product
     */
    private final @NonNull UUID productId;
    /**
     * The item that represents the product
     */
    private final @NonNull Item item;
    /**
     * The slot of the button
     */
    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        return this.item.clone();
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        Player source = viewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        MarketStartEditProductEvent event = new MarketStartEditProductEvent(source, this.productId);
        Server.getInstance().getPluginManager().callEvent(event);

        return true;
    }

    @Override
    public boolean onDrop(@NonNull MenuViewer menuViewer) {
        Player source = menuViewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        SessionMenu currentSessionMenu = menuViewer.getCurrentSessionMenu();
        if (currentSessionMenu == null) return false;

        InventoryMenu inventoryMenu = currentSessionMenu.getInventoryMenu();
        if (!(inventoryMenu instanceof MainMarketEditorMenu)) return false;

        MarketRemoveProductEvent event = new MarketRemoveProductEvent(source, this.productId);
        event.call();

        if (event.isCancelled()) return false;

        ((MainMarketEditorMenu) inventoryMenu).adjustIntern(null);

        Server.getInstance().getScheduler().scheduleTask(() -> inventoryMenu.open(source, 1));

        return true;
    }
}