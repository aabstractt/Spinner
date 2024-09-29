package it.bitrule.spinner.menu.product.button;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.block.BlockRedstoneTorch;
import cn.nukkit.item.Item;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.menu.product.EditProductLayoutMenu;
import it.bitrule.spinner.menu.product.button.options.OptionChooseItemTypeButton;
import lombok.Data;
import lombok.NonNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public final class MarketEditProductLayoutButton implements Button, ButtonClickable {

    private final static @NonNull String[] LORE = new String[] {
            "&7Edit the preview layout of the selected category",
            "&7this preview will be shown to the players",
            "&7",
            "<values>",
            "&a",
            "&a&lActions:&r",
            "&a- &fShift + Left Click: &aToggle Line",
            "&a- &fLeft Click: &aStart Editing"
    };

    public final static @NonNull Map<String, Integer> TYPE_SELECTION = new HashMap<>();

    /**
     * The categories of the market
     */
    private final @NonNull List<String> categories;
    /**
     * The slot of the button
     */
    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        return new BlockRedstoneTorch().toItem()
                .setCustomName(TextFormat.colorize("&r&9&lEdit Products Layout"))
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

        Integer index = TYPE_SELECTION.getOrDefault(source.getLoginChainData().getXUID(), 0);
        if (index == null) return true;

        try {
            EditProductLayoutMenu menu = new EditProductLayoutMenu();

            menu.adjustIntern(this.categories.get(index));
            menu.open(source, 1);
        } catch (Exception e) {
            source.kick(TextFormat.RED + "An error occurred while opening the layout editor");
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