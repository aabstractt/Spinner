package it.bitrule.spinner;

import cn.nukkit.plugin.PluginBase;
import cn.nukkit.utils.Config;
import cn.nukkit.utils.ConfigSection;
import com.google.common.collect.ImmutableMap;
import it.bitrule.spinner.product.Product;
import it.bitrule.spinner.product.ProductTracker;
import it.bitrule.spinner.menu.MarketProductOptionsEditorMenu;
import lombok.Getter;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

@Getter
public final class MarketStorage {

    /**
     * This is the available categories of the market
     * The key is the name of the category and the value is the slot of the category
     */
    private final @NonNull Map<String, Integer> categories = new HashMap<>();
    /**
     * This is the list of the products in the market
     */
    private final @NonNull List<Product> products = new ArrayList<>();
    /**
     * This is the configuration of the market
     */
    private @Nullable Config config;

    public void loadAll(PluginBase plugin) {
        if (this.config != null) {
            throw new IllegalStateException("Market items are already loaded!");
        }

        this.config = new Config(plugin.getDataFolder() + "/market.yml", Config.YAML);

        ConfigSection categoriesSection = this.config.getSection("categories");
        if (categoriesSection != null) {
            for (String categoryName : categoriesSection.getKeys(false)) {
                this.categories.put(categoryName, categoriesSection.getInt(categoryName));
            }
        }

        ConfigSection productsSection = this.config.getSection("products");
        if (productsSection == null) return;

        for (String key : productsSection.getKeys(false)) {
            ConfigSection mainSection = productsSection.getSection(key);
            if (mainSection == null) continue;

            ConfigSection itemSection = mainSection.getSection("item");
            if (itemSection == null) continue;

            ProductTracker tracker = new ProductTracker();
            tracker.setSlot(mainSection.getInt("slot"));
            tracker.setCost(mainSection.getInt("cost"));

            tracker.setItemTypeKey(Optional.ofNullable(mainSection.getString("type-key"))
                    .filter(String::isEmpty)
                    .orElse(null)
            );
            tracker.getItemTypeValues().addAll(mainSection.getStringList("type-values"));

            Product product = new Product(
                    UUID.fromString(key),
                    tracker,
                    itemSection.getInt("id"),
                    itemSection.getInt("meta"),
                    itemSection.getInt("count"),
                    itemSection.get("enchantments", new HashMap<>())
            );
            product.setOptionsEditorMenu(MarketProductOptionsEditorMenu.empty(product));

            this.products.add(product);
        }
    }

    /**
     * This method is used to save a market item
     * @param product This is the market item to save
     */
    public void save(@NonNull Product product) {
        if (this.config == null) {
            throw new IllegalStateException("Market items are not loaded!");
        }

        this.config.set("products." + product.getUniqueId(), ImmutableMap.<String, Object>builder()
                .put("item", ImmutableMap.<String, Object>builder()
                        .put("id", product.getItemId())
                        .put("meta", product.getItemMeta())
                        .put("count", product.getItemCount())
                        .put("enchantments", product.getItemEnchantments())
                        .build()
                )
                .put("tracker", product.getTracker().serialize())
                .build()
        );

        if (this.config.save()) return;

        throw new IllegalStateException("An error occurred while saving the market item!");
    }

    /**
     * This method is used to delete a market item
     * @param marketItemUniqueId This is the unique id of the market item to delete
     */
    public void delete(@NonNull UUID marketItemUniqueId) {
        if (this.config == null) {
            throw new IllegalStateException("Market items are not loaded!");
        }

        this.config.remove("products." + marketItemUniqueId);
        if (this.config.save()) return;

        this.products.removeIf(marketItem -> marketItem.getUniqueId().equals(marketItemUniqueId));

        throw new IllegalStateException("An error occurred while deleting the market item!");
    }

    /**
     * This method is used to save the categories
     */
    public void saveCategories() {
        if (this.config == null) {
            throw new IllegalStateException("Market items are not loaded!");
        }

        this.config.set("categories", this.categories);

        if (this.config.save()) return;

        throw new IllegalStateException("An error occurred while adding the category!");
    }
}