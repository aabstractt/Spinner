package it.bitrule.spinner.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import it.bitrule.spinner.MarketStorage;
import it.bitrule.spinner.category.Category;
import it.bitrule.spinner.event.category.MarketUpdateCategoryEvent;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public final class MarketUpdateCategoryListener implements Listener {

    /**
     * The storage of the market
     */
    private final @NonNull MarketStorage storage;

    @EventHandler
    public void onMarketCategoryUpdateEvent(@NonNull MarketUpdateCategoryEvent<?> ev) {
        Category category = this.storage.getCategories().stream()
                .filter(c -> c.getName().equalsIgnoreCase(ev.getName()))
                .findFirst()
                .orElse(null);
        if (category == null) return;

        String key = ev.getKey();
        if (key.equalsIgnoreCase("display-name")) {
            category.setDisplayName((String) ev.getValue());
        } else if (key.equalsIgnoreCase("slot")) {
            category.setSlot((int) ev.getValue());
        } else if (key.equalsIgnoreCase("representative-item")) {
            Item item = (Item) ev.getValue();

            category.setItemId(item.getId());
            category.setItemMeta(item.getDamage());
            category.setItemCount(item.getCount());
            category.getItemEnchantments().clear();

            for (Enchantment enchantment : item.getEnchantments()) {
                Map<String, Integer> enchantmentMap = new HashMap<>();
                enchantmentMap.put("id", enchantment.getId());
                enchantmentMap.put("level", enchantment.getLevel());

                category.getItemEnchantments().add(enchantmentMap);
            }
        }

        Promise.runAsync(() -> this.storage.saveCategory(category));
    }
}