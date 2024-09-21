package it.bitrule.spinner.menu.category;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.inventory.InventoryType;
import cn.nukkit.inventory.PlayerInventory;
import cn.nukkit.item.ItemBed;
import cn.nukkit.utils.DyeColor;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.impl.BackButton;
import it.bitrule.menuapi.object.input.InputWrapper;
import it.bitrule.menuapi.object.inventory.InventoryClickable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.category.Category;
import it.bitrule.spinner.event.MarketSearchCategoriesEvent;
import it.bitrule.spinner.event.category.MarketCreateCategoryEvent;
import it.bitrule.spinner.menu.category.button.MarketCategoryEditorButton;
import lombok.NonNull;

public final class MarketCategoriesEditorMenu extends InventoryMenu implements InventoryClickable {

    public MarketCategoriesEditorMenu() {
        super(InventoryType.DOUBLE_CHEST, Spinner.DEFAULT_TITLE);
    }

    public void adjustIntern() {
        MarketSearchCategoriesEvent searchCategoriesEvent = new MarketSearchCategoriesEvent();
        searchCategoriesEvent.call();

        this.refresh(() -> {
            Spinner.adjustIntern(this);

            for (Category category : searchCategoriesEvent.getResults()) {
                this.addButton(new MarketCategoryEditorButton(
                        category.getName(),
                        category.toNukkitItem(),
                        Spinner.safeSlot(this, 10)
                ));
            }

            this.addButton(new BackButton(
                    Spinner.getSlotAtRow(5, 4),
                    new ItemBed(DyeColor.RED.getWoolData())
                            .setCustomName(TextFormat.colorize("&r&c&lBack")),
                    player -> Server.getInstance().dispatchCommand(player, "spinner editor")
            ));
        });
    }

    @Override
    public void onInventoryClickEvent(@NonNull InventoryClickEvent ev) {
        if (!ev.getClick().isShiftClick()) return;
        if (!(ev.getSourceInventory() instanceof PlayerInventory)) return;

        Player source = ev.getPlayer();
        if (!source.isOnline()) return;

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

                    MarketCreateCategoryEvent event = new MarketCreateCategoryEvent(source, textRaw, ev.getSourceItem());
                    event.call();

                    Server.getInstance().getScheduler().scheduleDelayedTask(
                            this::adjustIntern,
                            3
                    );

//                    MarketSearchProductsEvent searchProductsEvent = new MarketSearchProductsEvent();
//                    searchProductsEvent.call();
//
//                    for (Product product : searchProductsEvent.getResults()) {
//                        Optional.ofNullable(product.getOptionsEditorMenu())
//                                .ifPresent(optionsEditorMenu -> optionsEditorMenu.adjustIntern(product));
//                    }

                    return !event.isCancelled();
                }
        );
    }
}