package it.bitrule.spinner.menu.product.button;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemClock;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.menuapi.object.viewer.SessionMenu;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.menu.MainMarketEditorMenu;
import it.bitrule.spinner.menu.product.button.options.OptionChooseItemTypeButton;
import lombok.Data;
import lombok.NonNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public final class FilterProductsButton implements Button, ButtonClickable {

    private final static @NonNull String[] LORE = new String[] {
            "&r&7Open the filter menu",
            "&r&7that menu contains the list of the",
            "&r&7filters that are available in the market",
            "&r&7",
            "<values>",
            "&a",
            "&r&a&lActions:&r",
            "&r&a- &fShift + Left Click: &aToggle Line",
            "&r&a- &fLeft Click: &aUpdate Filter"
    };

    public final static @NonNull Map<String, Integer> TYPE_SELECTION = new HashMap<>();

    /**
     * The categories of the market
     */
    private final @NonNull List<String> categories;

    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        return new ItemClock()
                .setCustomName(TextFormat.colorize("&r&b&lFilter Products"))
                .setLore(TextFormat.colorize("&r" + String.join("\n", LORE).replace("<values>", OptionChooseItemTypeButton.adaptLore(
                        this.categories,
                        TYPE_SELECTION.getOrDefault(player.getLoginChainData().getXUID(), 0),
                        -1
                ))));
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        Player source = viewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        if (ev.getClick().isShiftClick()) {
            TYPE_SELECTION.compute(
                    source.getLoginChainData().getXUID(),
                    (k, v) -> v == null ? 1 : (v + 1) % this.categories.size()
            );

            return true;
        }

        SessionMenu sessionMenu = viewer.getCurrentSessionMenu();
        if (sessionMenu == null) return true;

        InventoryMenu inventoryMenu = sessionMenu.getInventoryMenu();
        if (!(inventoryMenu instanceof MainMarketEditorMenu)) return true;

        try {
            ((MainMarketEditorMenu) inventoryMenu).adjustIntern(this.categories.get(TYPE_SELECTION.getOrDefault(source.getLoginChainData().getXUID(), 0)));
        } catch (Exception e) {
            e.printStackTrace(System.err);
        }

        return true;
    }

    @Override
    public void onUpdateAfterClick(
            @NonNull MenuViewer menuViewer,
            @NonNull InventoryMenu inventoryMenu,
            boolean clickCancelled,
            int sot,
            @NonNull InventoryClickEvent.ClickType clickType
    ) {
        Server.getInstance().getScheduler().scheduleDelayedTask(
                Spinner.instance,
                () -> Spinner.updateSlot(
                        inventoryMenu,
                        slot,
                        this::toNukkitItem
                ),
                3
        );
    }
}