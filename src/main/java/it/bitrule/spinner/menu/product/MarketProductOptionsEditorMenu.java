package it.bitrule.spinner.menu.product;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.inventory.fake.FakeInventoryType;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemBed;
import cn.nukkit.item.enchantment.Enchantment;
import cn.nukkit.utils.DyeColor;
import cn.nukkit.utils.TextFormat;
import it.bitrule.menuapi.object.buttons.impl.BackButton;
import it.bitrule.menuapi.object.inventory.InventoryClosable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.category.Category;
import it.bitrule.spinner.event.MarketSearchCategoriesEvent;
import it.bitrule.spinner.menu.product.button.MarketEditProductLayoutButton;
import it.bitrule.spinner.menu.product.button.options.OptionChooseCategoryButton;
import it.bitrule.spinner.product.Product;
import it.bitrule.spinner.menu.product.button.options.OptionChooseItemTypeButton;
import it.bitrule.spinner.menu.product.button.options.OptionChooseItemValueButton;
import it.bitrule.spinner.menu.product.button.options.OptionPriceEditorButton;
import it.bitrule.spuffer.SearchItemTypesEvent;
import lombok.NonNull;


public final class MarketProductOptionsEditorMenu extends InventoryMenu implements InventoryClosable {

    public MarketProductOptionsEditorMenu() {
        super(FakeInventoryType.DOUBLE_CHEST, Spinner.DEFAULT_TITLE);
    }

    /**
     * Adjust the menu
     * This will refresh the menu and adjust the buttons accordingly
     * This will also add the buttons to edit the item type, value and price
     *
     * @param product the product to edit
     */
    public void adjustIntern(@NonNull Product product) {
        MarketSearchCategoriesEvent searchCategoriesEvent = new MarketSearchCategoriesEvent();
        Server.getInstance().getPluginManager().callEvent(searchCategoriesEvent);

        SearchItemTypesEvent searchItemTypesEvent = new SearchItemTypesEvent();
        Server.getInstance().getPluginManager().callEvent(searchItemTypesEvent);

        this.refresh(() -> {
            Item sorroundItem = Item.get(Item.STAINED_GLASS_PANE, 15);
            sorroundItem.setCustomName(" ");
            sorroundItem.addEnchantment(Enchantment.getEnchantment(Enchantment.ID_PROTECTION_ALL).setLevel(1));

            surroundInventory(this, sorroundItem);

            this.addButton(new OptionPriceEditorButton(
                    product.getUniqueId(),
                    product.getProductOptions(),
                    Spinner.getSlotAtRow(1, 4)
            ));

            this.addButton(new OptionChooseItemTypeButton(
                    product.getUniqueId(),
                    product.getProductOptions(),
                    searchItemTypesEvent.getResults(),
                    Spinner.getSlotAtRow(2, 3)
            ));
            this.addButton(new OptionChooseItemValueButton(
                    product.getUniqueId(),
                    product.getProductOptions(),
                    Spinner.getSlotAtRow(2, 5)
            ));
            this.addButton(new OptionChooseCategoryButton(
                    product.getUniqueId(),
                    product.getProductOptions(),
                    searchCategoriesEvent.getResults().stream()
                            .map(Category::getName)
                            .toList()
                    ,
                    Spinner.getSlotAtRow(3, 4)
            ));

            this.addButton(new BackButton(
                    Spinner.getSlotAtRow(5, 4),
                    new ItemBed(DyeColor.RED.getWoolData())
                            .setCustomName(TextFormat.colorize("&r&c&lBack")),
                    player -> Server.getInstance().executeCommand(player, "spinner editor")
            ));
        });
    }

    @Override
    public void onClose(@NonNull Player source, @NonNull MenuViewer viewer, boolean literal) {
        OptionChooseItemTypeButton.TYPE_SELECTION.remove(source.getLoginChainData().getXUID());
        OptionChooseCategoryButton.TYPE_SELECTION.remove(source.getLoginChainData().getXUID());
        MarketEditProductLayoutButton.TYPE_SELECTION.remove(source.getLoginChainData().getXUID());
    }

    /**
     * Creates an empty product options editor menu
     * @param product the product to edit
     * @return the empty product options editor menu
     */
    public static @NonNull MarketProductOptionsEditorMenu empty(@NonNull Product product) {
        MarketProductOptionsEditorMenu menu = new MarketProductOptionsEditorMenu();
        menu.adjustIntern(product);

        return menu;
    }
}