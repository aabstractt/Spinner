package it.bitrule.spinner.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import com.google.common.collect.ImmutableMap;
import it.bitrule.spinner.MarketStorage;
import it.bitrule.spinner.category.Category;
import it.bitrule.spinner.event.category.MarketCreateCategoryEvent;
import it.bitrule.spinner.product.Product;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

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

        Category category = new Category(ev.getName());
        category.setItemId(item.getId());
        category.setItemMeta(item.getDamage());
        category.setItemCount(item.getCount());

        for (Enchantment enchantment : item.getEnchantments()) {
            category.getItemEnchantments().add(ImmutableMap.<String, Integer>builder()
                    .put("id", enchantment.getId())
                    .put("level", enchantment.getLevel())
                    .build()
            );
        }

        Promise.runAsync(() -> this.storage.saveCategory(category));

        this.storage.getCategories().add(category);

        for (Product product : this.storage.getProducts()) {
            Optional.ofNullable(product.getOptionsEditorMenu())
                    .ifPresent(optionsEditorMenu -> optionsEditorMenu.adjustIntern(product));
        }
    }
}