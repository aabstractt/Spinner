package it.bitrule.spinner.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import it.bitrule.spinner.MarketStorage;
import it.bitrule.spinner.category.Category;
import it.bitrule.spinner.event.category.MarketCreateCategoryEvent;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.HashMap;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public final class MarketCreateCategoryListener implements Listener {

    /**
     * This is the storage of the market
     */
    private final @NonNull MarketStorage storage;

    @EventHandler
    public void onMarketCreateCategoryEvent(@NonNull MarketCreateCategoryEvent ev) {
        ev.setCancelled(this.storage.getCategories().stream()
                .anyMatch(category -> category.getName().equalsIgnoreCase(ev.getName()))
        );

        if (ev.isCancelled()) return;

        Item item = ev.getItem();
        if (item.isNull()) {
            ev.setCancelled(true);

            return;
        }

        Category category = new Category(
                ev.getName(),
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

        Promise.runAsync(() -> this.storage.saveCategory(category));

        this.storage.getCategories().add(category);
    }
}