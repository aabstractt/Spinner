package it.bitrule.spinner;

import cn.nukkit.plugin.PluginBase;
import cn.nukkit.utils.Config;
import cn.nukkit.utils.ConfigSection;
import it.bitrule.spinner.category.Category;
import it.bitrule.spinner.product.Product;
import it.bitrule.spinner.product.ProductOptions;
import it.bitrule.spinner.menu.product.MarketProductOptionsEditorMenu;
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
    private final @NonNull List<Category> categories = new ArrayList<>();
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

        this.config = new Config(plugin.getDataFolder() + "/market.yml");

        ConfigSection categoriesSection = this.config.getSection("categories");
        if (categoriesSection != null) {
            for (String categoryName : categoriesSection.getKeys(false)) {
                ConfigSection categorySection = categoriesSection.getSection(categoryName);
                if (categorySection == null) continue;

                ConfigSection itemSection = categorySection.getSection("item");
                if (itemSection == null) continue;

                Category category = new Category(categoryName);
                category.setItemId(itemSection.getInt("id"));
                category.setItemMeta(itemSection.getInt("meta"));
                category.setItemCount(itemSection.getInt("count"));
                category.setDisplayName(Optional.ofNullable(categorySection.getString("display-name"))
                        .filter(string -> !string.isEmpty())
                        .orElse(null)
                );
                category.setSlot(categorySection.getInt("slot"));
                category.getItemEnchantments().addAll(itemSection.getList("enchantments", new ArrayList<>()));

                this.categories.add(category);
            }
        }

        ConfigSection productsSection = this.config.getSection("products");
        if (productsSection == null) return;

        for (String key : productsSection.getKeys(false)) {
            ConfigSection mainSection = productsSection.getSection(key);
            if (mainSection == null) continue;

            ConfigSection optionsSection = mainSection.getSection("options");
            if (optionsSection == null) continue;

            ProductOptions productOptions = new ProductOptions();
            productOptions.setSlot(optionsSection.getInt("slot"));
            productOptions.setCost(optionsSection.getInt("cost"));

            productOptions.setCategory(Optional.ofNullable(optionsSection.getString("category"))
                    .filter(string -> !string.isEmpty())
                    .orElse(null)
            );
            productOptions.setItemTypeKey(Optional.ofNullable(optionsSection.getString("type-key"))
                    .filter(string -> !string.isEmpty())
                    .orElse(null)
            );
            productOptions.getItemTypeValues().addAll(optionsSection.getStringList("type-values"));

            Product product = new Product(
                    UUID.fromString(key),
                    productOptions,
                    Optional.ofNullable(mainSection.getString("display-name"))
                            .filter(string -> !string.isEmpty())
                            .orElse(null),
                    mainSection.getStringList("lore"),
                    mainSection.getInt("id"),
                    mainSection.getInt("meta"),
                    mainSection.getInt("count"),
                    mainSection.getList("enchantments", new ArrayList<>())
            );
            product.setOptionsEditorMenu(MarketProductOptionsEditorMenu.empty(product));

            this.products.add(product);
        }
    }

    /**
     * This method is used to save a product
     * @param product This is the product to save
     */
    public void save(@NonNull Product product) {
        if (this.config == null) {
            throw new IllegalStateException("Market items are not loaded!");
        }

        this.config.set("products." + product.getUniqueId(), product.serialize());

        if (this.config.save()) return;

        throw new IllegalStateException("An error occurred while saving the product!");
    }

    /**
     * This method is used to delete a product
     */
    public void pushProductsUpdate() {
        if (this.config == null) {
            throw new IllegalStateException("Market items are not loaded!");
        }

        this.config.set("products", this.products.stream()
                .collect(
                        HashMap::new,
                        (map, product) -> map.put(product.getUniqueId().toString(), product.serialize()),
                        HashMap::putAll
                )
        );
        if (this.config.save()) return;

        throw new IllegalStateException("An error occurred while deleting the product!");
    }

    /**
     * This method is used to save the categories
     */
    public void saveCategory(@NonNull Category category) {
        if (this.config == null) {
            throw new IllegalStateException("Market items are not loaded!");
        }

        this.config.set("categories." + category.getName(), category.serialize());

        if (this.config.save()) return;

        throw new IllegalStateException("An error occurred while adding the category!");
    }
}