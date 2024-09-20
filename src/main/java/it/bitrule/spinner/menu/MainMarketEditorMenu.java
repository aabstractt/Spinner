package it.bitrule.spinner.menu;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.inventory.InventoryType;
import cn.nukkit.inventory.PlayerInventory;
import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.inventory.InventoryClickable;
import it.bitrule.menuapi.object.inventory.InventoryClosable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.spinner.event.MarketCreateProductEvent;
import it.bitrule.spinner.event.MarketSearchCategoriesEvent;
import it.bitrule.spinner.event.MarketSearchProductsEvent;
import it.bitrule.spinner.menu.button.MarketCreateCategoryButton;
import it.bitrule.spinner.menu.button.MarketEditCategoriesLayoutButton;
import it.bitrule.spinner.menu.button.MarketEditLayoutButton;
import it.bitrule.spinner.menu.options.OptionChooseItemTypeEditorButton;
import it.bitrule.spinner.product.Product;
import it.bitrule.spinner.menu.button.MarketItemEditorButton;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public final class MainMarketEditorMenu extends InventoryMenu implements InventoryClickable, InventoryClosable {

    public MainMarketEditorMenu() {
        super(InventoryType.DOUBLE_CHEST, "Black Market (Editor)");
    }

    public void update() {
        MarketSearchProductsEvent searchProductsEvent = new MarketSearchProductsEvent();
        searchProductsEvent.call();

        MarketSearchCategoriesEvent searchCategoriesEvent = new MarketSearchCategoriesEvent();
        searchCategoriesEvent.call();

        this.refresh(() -> {
            Item sorroundItem = Item.get(Item.STAINED_GLASS_PANE, 15);
            sorroundItem.setCustomName(" ");
            sorroundItem.addEnchantment(Enchantment.getEnchantment(Enchantment.ID_PROTECTION_ALL).setLevel(1));

            surroundInventory(this, sorroundItem);

            this.addButton(new MarketEditCategoriesLayoutButton(3));
            this.addButton(new MarketCreateCategoryButton(4));
            this.addButton(new MarketEditLayoutButton(new ArrayList<>(searchCategoriesEvent.getResults().keySet()), 5));

            AtomicInteger slotCounter = new AtomicInteger(0);
            for (Product product : searchProductsEvent.getResults()) {
                while (this.getButtonBySlot(slotCounter.get()) != null) {
                    slotCounter.incrementAndGet();
                }

                this.addButton(new MarketItemEditorButton(product.getUniqueId(), product.toNukkitItem(), slotCounter.get()));
            }
        });
    }

    @Override
    public void onInventoryClickEvent(@NonNull InventoryClickEvent ev) {
        if (!ev.getClick().isShiftClick()) return;
        if (!(ev.getSourceInventory() instanceof PlayerInventory)) return;

        MarketCreateProductEvent event = new MarketCreateProductEvent(ev.getPlayer(), ev.getSourceItem());
        Server.getInstance().getPluginManager().callEvent(event);

        this.update();
    }

    @Override
    public void onClose(@NonNull Player source, @NonNull MenuViewer viewer, boolean literal) {
        OptionChooseItemTypeEditorButton.TYPE_SELECTION.remove(source.getLoginChainData().getXUID());
        MarketEditLayoutButton.TYPE_SELECTION.remove(source.getLoginChainData().getXUID());
    }
}