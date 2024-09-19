package it.bitrule.spinner.event;

import cn.nukkit.event.Event;
import it.bitrule.spinner.item.MarketItem;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true) @Data
public final class MarketRetrieveItemsEvent extends Event {

    /**
     * This is the results of the market items
     */
    private @NonNull List<MarketItem> results = new ArrayList<>();
}