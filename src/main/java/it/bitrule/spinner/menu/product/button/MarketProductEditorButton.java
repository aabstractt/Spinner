package it.bitrule.spinner.menu.product.button;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.item.Item;
import cn.nukkit.utils.TextFormat;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor @Getter
public final class MarketProductEditorButton implements Button, ButtonDroppable, ButtonClickable {

    /**
     * The id of the product
     */
    private final @NonNull UUID productId;
    /**
     * The categories of the market
     */
    private final @NonNull List<String> categories;
    /**
     * The item that represents the product
     */
    private final @NonNull Item item;

    private final int cost;
    /**
     * The slot of the button
     */
    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        Item item = this.item.clone();
        item.setCustomName(item.getCustomName() + TextFormat.colorize("&r&7 (ID: &f" + this.productId.toString().substring(0, 8) + "&7)"));
        List<String> lore = new ArrayList<>(Arrays.asList(item.getLore()));

        lore.addAll(Arrays.asList(
                TextFormat.GRAY.toString(),
                TextFormat.colorize("&r&g&lCurrent:&r"),
                TextFormat.colorize("&r&g- &fPrice: &r&g" + (this.cost > 0 ? this.cost + "$" : TextFormat.GREEN + TextFormat.BOLD.toString() + "FREE")),
                TextFormat.RED.toString(),
                TextFormat.colorize("&r&a&lActions:&r"),
                TextFormat.colorize("&r&a- &fLeft Click: &aEdit"),
                TextFormat.colorize("&r&a- &f[Q/Drop] Key: &aDelete &4(No Undo)")
        ));

        item.setLore(lore.toArray(new String[0]));

        return item;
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
        Server.getInstance().getPluginManager().callEvent(event);

        if (event.isCancelled()) return false;

        try {
            ((MainMarketEditorMenu) inventoryMenu).adjustIntern(this.categories.get(FilterProductsButton.TYPE_SELECTION.getOrDefault(source.getLoginChainData().getXUID(), 0)));
        } catch (Exception e) {
            e.printStackTrace(System.err);
        }

        ((MainMarketEditorMenu) inventoryMenu).adjustIntern(null);

        Server.getInstance().getScheduler().scheduleTask(() -> inventoryMenu.open(source, 1));

        return true;
    }
}