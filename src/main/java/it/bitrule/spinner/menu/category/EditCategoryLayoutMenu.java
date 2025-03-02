package it.bitrule.spinner.menu.category;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.inventory.fake.FakeInventoryType;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemBed;
import cn.nukkit.utils.DyeColor;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.impl.BackButton;
import it.bitrule.menuapi.object.inventory.InventoryClickable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.menuapi.object.viewer.SessionMenu;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.category.Category;
import it.bitrule.spinner.event.category.MarketUpdateCategoryEvent;
import it.bitrule.spinner.event.MarketSearchCategoriesEvent;
import it.bitrule.spinner.menu.category.button.EmptyCategoryLayoutButton;
import lombok.NonNull;


public final class EditCategoryLayoutMenu extends InventoryMenu implements InventoryClickable {

    public EditCategoryLayoutMenu() {
        super(FakeInventoryType.DOUBLE_CHEST, Spinner.DEFAULT_TITLE);
    }

    /**
     * Refreshes the preview inventory of the prize editor.
     */
    public void adjustIntern() {
        MarketSearchCategoriesEvent ev = new MarketSearchCategoriesEvent();
        Server.getInstance().getPluginManager().callEvent(ev);

        this.refresh(() -> {
            Spinner.adjustIntern(this);

            for (Category category : ev.getResults()) {
                this.addButton(new EmptyCategoryLayoutButton(
                        category,
                        category.getSlot() != -1 ? category.getSlot() : Spinner.safeSlot(this, 10),
                        true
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
        Player source = ev.getPlayer();
        if (!source.isOnline()) return;

        MenuViewer menuViewer = MenuViewer.byPlayer(source);
        if (menuViewer == null) return;

        SessionMenu currentSessionMenu = menuViewer.getCurrentSessionMenu();
        if (currentSessionMenu == null) return;
        if (ev.getSourceItem().isNull() && ev.getTargetItem().isNull()) return;

        if (!ev.isCursorClick() && !ev.getTargetInventory().equals(menuViewer.getInventory()) && !ev.getSourceInventory().equals(ev.getTargetInventory())) {
            ev.setCancelled();

            return;
        }

        Button button = this.getButtonBySlot(ev.getSourceSlot());
        if (!(button instanceof EmptyCategoryLayoutButton)) return;

        ((EmptyCategoryLayoutButton) button).setShowing(!ev.isCursorClick());

        int slot = ev.isCursorClick() ? ev.getSourceSlot() : ev.getTargetSlot();

        Server.getInstance()
                .getScheduler()
                .scheduleDelayedTask(
                        Spinner.instance,
                        () -> {
                            Spinner.updateSlot(
                                    currentSessionMenu.getInventoryMenu(),
                                    slot,
                                    viewer -> ((EmptyCategoryLayoutButton) button).isShowing() ? button.toNukkitItem(viewer) : Item.AIR
                            );

                            source.getCursorInventory().setItem(0, button.toNukkitItem(source));
                            },
                        3
                );

        if (ev.isCursorClick()) return;

        button.setSlot(slot);

        Server.getInstance().getPluginManager().callEvent(new MarketUpdateCategoryEvent<>(
                ((EmptyCategoryLayoutButton) button).getCategory().getName(),
                "slot",
                slot
        ));

        Server.getInstance()
                .getScheduler()
                .scheduleDelayedTask(
                        Spinner.instance,
                        () -> source.getCursorInventory().clearAll(),
                        3
                );
    }
}