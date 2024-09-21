package it.bitrule.spinner;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import cn.nukkit.plugin.PluginBase;
import cn.nukkit.utils.TextFormat;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.plorex.commands.abstraction.MainCommand;
import it.bitrule.plorex.commands.abstraction.argument.spec.ArgumentSpec;
import it.bitrule.plorex.commands.util.Predicates;
import it.bitrule.spinner.command.BlackMarketEditorArgument;
import it.bitrule.spinner.command.BlackMarketShowArgument;
import it.bitrule.spinner.listener.*;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public final class Spinner extends PluginBase {

    public final static @NonNull String DEFAULT_TITLE = "Black Market (Editor)";
    public static @Nullable Spinner instance = null;

    @Override
    public void onEnable() {
        instance = this;

        MarketStorage marketStorage = new MarketStorage();


        this.getServer().getPluginManager().registerEvents(new MarketSearchCategoriesListener(marketStorage), this);
        this.getServer().getPluginManager().registerEvents(new MarketUpdateCategoryListener(marketStorage), this);
        this.getServer().getPluginManager().registerEvents(new MarketCreateCategoryListener(marketStorage), this);

        this.getServer().getPluginManager().registerEvents(new MarketStartEditProductListener(marketStorage), this);
        this.getServer().getPluginManager().registerEvents(new MarketProductUpdateListener(marketStorage), this);

        this.getServer().getPluginManager().registerEvents(new MarketSearchProductsListener(marketStorage), this);
        this.getServer().getPluginManager().registerEvents(new MarketCreateProductListener(marketStorage), this);
        this.getServer().getPluginManager().registerEvents(new MarketRemoveProductListener(marketStorage), this);

        try {
            marketStorage.loadAll(this);
        } catch (Exception e) {
            throw new RuntimeException("An error occurred while loading the market items", e);
        }

        MainCommand mainCommand = new MainCommand(
                "spinner",
                "Spinner is a plugin that allows you to create a market for your server",
                new String[0],
                ArgumentSpec.of(
                        "Use /<label> help",
                        Predicates.not(0)
                )
        );
        mainCommand.registerArgument(new BlackMarketEditorArgument());
        mainCommand.registerArgument(new BlackMarketShowArgument());
        mainCommand.injectSuggestions();

        this.getServer().getCommandMap().register("spinner", mainCommand);
    }

    public static @NonNull String marketPrefix() {
        return TextFormat.colorize("&1&lBlack Market&8 » &r");
    }

    /**
     * Adapts the slot to the next available slot.
     * @param inventoryMenu the inventory to adjust
     * @param expectedSlot the expected slot
     * @return the next available slot
     */
    public static int safeSlot(@NonNull InventoryMenu inventoryMenu, int expectedSlot) {
        while (inventoryMenu.getButtonBySlot(expectedSlot) != null) {
            expectedSlot++;
        }

        return expectedSlot;
    }

    /**
     * Applies the adjustments to the inventory.
     * Both GUIs use the same adjustments.
     *
     * @param inventoryMenu the inventory to adjust
     */
    public static void adjustIntern(InventoryMenu inventoryMenu) {
        Item sorroundItem = Item.get(Item.STAINED_GLASS_PANE, 15);
        sorroundItem.setCustomName(" ");
        sorroundItem.addEnchantment(Enchantment.getEnchantment(Enchantment.ID_PROTECTION_ALL).setLevel(1));

        InventoryMenu.surroundInventory(inventoryMenu, sorroundItem);
    }

    public static int getSlotAtRow(int row, int column) {
        return (row * 9) + column;
    }

    public static void updateSlot(@NonNull InventoryMenu inventoryMenu, int slot, @NonNull Function<Player, Item> item) {
        InventoryMenu.iterateViewers(
                inventoryMenu,
                inventorySession -> {
                    Player player = inventorySession.toPlayer();
                    if (player == null) return;

                    Button.setLiteralItem(
                            inventorySession.getInventory(),
                            slot,
                            item.apply(player)
                    );
                }
        );
    }
}