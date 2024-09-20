package it.bitrule.spinner;

import cn.nukkit.nbt.NBTIO;
import cn.nukkit.plugin.PluginBase;
import cn.nukkit.utils.Config;
import cn.nukkit.utils.ConfigSection;
import com.google.common.collect.ImmutableMap;
import it.bitrule.spinner.item.MarketItem;
import it.bitrule.spinner.menu.MarketItemOptionsEditorMenu;
import lombok.Getter;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public final class MarketStorage {

    private final @NonNull List<MarketItem> marketItems = new ArrayList<>();

    private @Nullable Config config;

    public void loadAll(PluginBase plugin) throws IOException {
        if (this.config != null) {
            throw new IllegalStateException("Market items are already loaded!");
        }

        this.config = new Config(plugin.getDataFolder() + "/market.yml", Config.YAML);
        for (String key : this.config.getKeys(false)) {
            ConfigSection mainSection = this.config.getSection(key);
            if (mainSection == null) continue;

            // TODO: Remove this and adapt everything with the Linkable project
            // the linkable project allow us linking everything with many plugins
            // instead of storing the item data, this allow if any item change his data
            // TODO: Fix this
            MarketItem marketItem = new MarketItem(
                    UUID.fromString(key),
                    NBTIO.getItemHelper(NBTIO.read(mainSection.getString("item").getBytes(StandardCharsets.UTF_8)))
            );
            marketItem.setSlot(mainSection.getInt("slot"));
            marketItem.setPointsCost(mainSection.getInt("points"));

            marketItem.setOptionsEditorMenu(MarketItemOptionsEditorMenu.empty());

            this.marketItems.add(marketItem);
        }
    }

    /**
     * This method is used to save a market item
     * @param marketItem This is the market item to save
     */
    public void save(@NonNull MarketItem marketItem) {
        if (this.config == null) {
            throw new IllegalStateException("Market items are not loaded!");
        }

        try {
            this.config.set(marketItem.getUniqueId().toString(), ImmutableMap.<String, Object>builder()
                    .put("item", new String(NBTIO.write(NBTIO.putItemHelper(marketItem.getNukkitItem()))))
                    .put("slot", marketItem.getSlot())
                    .put("points", marketItem.getPointsCost())
                    .build()
            );
        } catch (IOException e) {
            throw new IllegalStateException("An error occurred while saving the market item!", e);
        }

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

        this.config.remove(marketItemUniqueId.toString());
        if (this.config.save()) return;

        this.marketItems.removeIf(marketItem -> marketItem.getUniqueId().equals(marketItemUniqueId));

        throw new IllegalStateException("An error occurred while deleting the market item!");
    }
}