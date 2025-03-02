package it.bitrule.spinner.menu.category;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.inventory.HumanInventory;
import cn.nukkit.inventory.fake.FakeInventoryType;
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
        super(FakeInventoryType.DOUBLE_CHEST, Spinner.DEFAULT_TITLE);
    }

    public void adjustIntern() {
        MarketSearchCategoriesEvent searchCategoriesEvent = new MarketSearchCategoriesEvent();
        Server.getInstance().getPluginManager().callEvent(searchCategoriesEvent);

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
                    player -> Server.getInstance().executeCommand(player, "spinner editor")
            ));
        });
    }

    @Override
    public void onInventoryClickEvent(@NonNull InventoryClickEvent ev) {
        if (!ev.getClick().isShiftClick()) return;
        if (!(ev.getSourceInventory() instanceof HumanInventory)) return;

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
                    Server.getInstance().getPluginManager().callEvent(event);

                    Server.getInstance().getScheduler().scheduleDelayedTask(
                            this::adjustIntern,
                            3
                    );

                    return !event.isCancelled();
                }
        );
    }
}