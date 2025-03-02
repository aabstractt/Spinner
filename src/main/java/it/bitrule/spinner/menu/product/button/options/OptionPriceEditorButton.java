package it.bitrule.spinner.menu.product.button.options;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemGoldIngot;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.input.InputWrapper;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.spinner.event.MarketProductUpdateEvent;
import it.bitrule.spinner.product.ProductOptions;
import it.bitrule.stray.common.utils.JavaUtils;
import lombok.Data;
import lombok.NonNull;

import java.util.UUID;

@Data
public final class OptionPriceEditorButton implements Button, ButtonClickable {

    private final static @NonNull String[] LORE = new String[] {
            "&7Set the price of the product",
            "&7",
            "&u&lCurrent&r&7: &r&b<price>",
            "&a",
            "&a&lActions:&r",
            "&a- &fLeft Click: &aEdit Price"
    };

    /**
     * The id of the product
     */
    private final @NonNull UUID productId;
    /**
     * The tracker of the product
     */
    private final @NonNull ProductOptions productOptions;

    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        return new ItemGoldIngot()
                .setCustomName(TextFormat.colorize("&r&b&lPrice"))
                .setLore(TextFormat.colorize(String.join("\n", LORE)));
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        Player source = viewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        InputWrapper.listenInput(
                source,
                TextFormat.colorize("&u&l< Editor Mode >&r\n&7Provide a price"),
                inputHandler -> {
                    String textRaw = inputHandler.getTextRaw().trim();
                    if (textRaw.isEmpty()) {
                        source.sendMessage(TextFormat.RED + "The price cannot be empty");

                        return false;
                    }

                    if (textRaw.equalsIgnoreCase("cancel")) {
                        source.sendMessage(TextFormat.DARK_RED + "The operation has been cancelled");

                        return true;
                    }

                    Integer price = JavaUtils.parseNumeric(textRaw);
                    if (price == null) {
                        source.sendMessage(TextFormat.RED + "The price must be a number");

                        return false;
                    }

                    this.productOptions.setCost(price);

                    Server.getInstance().getPluginManager().callEvent(new MarketProductUpdateEvent(source, this.productId));

                    return true;
                }
        );

        return true;
    }
}