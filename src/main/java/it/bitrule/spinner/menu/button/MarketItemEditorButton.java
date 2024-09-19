package it.bitrule.spinner.menu.button;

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
import it.bitrule.spinner.event.RemoveMarketItemEvent;
import it.bitrule.spinner.menu.MainMarketMenu;
import lombok.Data;
import lombok.NonNull;

import java.util.UUID;

@Data
public final class MarketItemEditorButton implements Button, ButtonDroppable, ButtonClickable {

    private final @NonNull UUID itemId;
    private final @NonNull Item item;
    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        return this.item.clone();
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        return false;
    }

    @Override
    public boolean onDrop(@NonNull MenuViewer menuViewer) {
        Player source = menuViewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        SessionMenu currentSessionMenu = menuViewer.getCurrentSessionMenu();
        if (currentSessionMenu == null) return false;

        InventoryMenu inventoryMenu = currentSessionMenu.getInventoryMenu();
        if (!(inventoryMenu instanceof MainMarketMenu)) return false;

        RemoveMarketItemEvent event = new RemoveMarketItemEvent(source, this.itemId);
        Server.getInstance().getPluginManager().callEvent(event);

        if (event.isCancelled()) return false;

        ((MainMarketMenu) inventoryMenu).update();

        Server.getInstance().getScheduler().scheduleTask(() -> inventoryMenu.open(source, 1));

        return true;
    }
}