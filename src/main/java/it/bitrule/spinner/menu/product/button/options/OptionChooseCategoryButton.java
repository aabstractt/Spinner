package it.bitrule.spinner.menu.product.button.options;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemQuartz;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.event.MarketProductUpdateEvent;
import it.bitrule.spinner.product.ProductOptions;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

import java.util.*;

@EqualsAndHashCode @Data
public final class OptionChooseCategoryButton implements Button, ButtonClickable {

    private final static @NonNull String[] LORE = new String[] {
            "&7Choose the category of the product",
            "&7the category will be used to",
            "&7group the product in the market",
            "&7",
            "<values>",
            "&c",
            "&a&lActions:&r",
            "&a- &fShift + Left Click: &aToggle Line",
            "&a- &fLeft Click: &aSelect Category"
    };

    /**
     * This is the map that contains the selection of the categories from the player
     */
    public final static @NonNull Map<String, Integer> TYPE_SELECTION = new HashMap<>();

    /**
     * The id of the product
     */
    private final @NonNull UUID productId;
    /**
     * The tracker of the product
     */
    private final @NonNull ProductOptions productOptions;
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
        return new ItemQuartz()
                .setCustomName(TextFormat.colorize("&r&b&lCategory"))
                .setLore(TextFormat.colorize("&r" + String.join("\n", LORE).replace("<values>", OptionChooseItemTypeButton.adaptLore(
                        this.categories,
                        TYPE_SELECTION.getOrDefault(
                                player.getLoginChainData().getXUID(),
                                Optional.ofNullable(this.productOptions.getCategory())
                                        .map(this.categories::indexOf)
                                        .filter(i -> i != -1)
                                        .orElse(0)
                        ),
                        Optional.ofNullable(this.productOptions.getCategory())
                                .map(this.categories::indexOf)
                                .orElse(-1)
                ))));
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        Player source = viewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        if (this.categories.isEmpty()) return true;

        if (ev.getClick().isShiftClick()) {
            TYPE_SELECTION.compute(
                    source.getLoginChainData().getXUID(),
                    (k, v) -> v == null ? 1 : (v + 1) % this.categories.size()
            );

            return true;
        }

        Integer selectedType = TYPE_SELECTION.getOrDefault(source.getLoginChainData().getXUID(), 0);
        if (selectedType == null) return true;

        try {
            String categorySelected = this.categories.get(selectedType);
            if (Objects.equals(categorySelected, this.productOptions.getCategory())) return true;

            this.productOptions.setCategory(categorySelected);

            Server.getInstance().getPluginManager().callEvent(new MarketProductUpdateEvent(source, this.productId));
        } catch (Exception e) {
            source.kick(TextFormat.RED + "An error occurred while setting the item type identifier");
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