package it.bitrule.spinner.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import cn.nukkit.utils.TextFormat;
import it.bitrule.spinner.MarketStorage;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.event.MarketCreateProductEvent;
import it.bitrule.spinner.product.Product;
import it.bitrule.spinner.product.ProductOptions;
import it.bitrule.spinner.menu.product.MarketProductOptionsEditorMenu;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.HashMap;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public final class MarketCreateProductListener implements Listener {

    /**
     * This is the storage of the market
     */
    private final @NonNull MarketStorage storage;

    @EventHandler
    public void onMarketCreateProductEvent(@NonNull MarketCreateProductEvent ev) {
        Player source = ev.getSource();
        if (!source.isOnline()) return;

        Item item = ev.getItem();
        if (item.isNull()) {
            throw new IllegalArgumentException("The item cannot be null");
        }

        Product product = new Product(
                UUID.randomUUID(),
                new ProductOptions(),
                item.getCustomName(),
                Arrays.asList(item.getLore()),
                item.getId(),
                item.getDamage(),
                item.getCount(),
                Arrays.stream(item.getEnchantments())
                        .collect(Collectors.toMap(
                                Enchantment::getId,
                                Enchantment::getLevel,
                                (a, b) -> a,
                                HashMap::new
                        ))
        );
        product.setOptionsEditorMenu(MarketProductOptionsEditorMenu.empty(product));

        this.storage.getProducts().add(product);
        Promise.runAsync(() -> this.storage.save(product));

        source.sendMessage(Spinner.marketPrefix() + TextFormat.GREEN + "Product successfully added to the market!");
    }
}