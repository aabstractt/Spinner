package it.bitrule.spinner;

import cn.nukkit.plugin.PluginBase;
import it.bitrule.spinner.item.MarketItem;
import lombok.Getter;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.List;

@Getter
public final class MarketStorage {

    private final @NonNull List<MarketItem> marketItems = new ArrayList<>();

    public void loadAll(PluginBase plugin) {

    }
}