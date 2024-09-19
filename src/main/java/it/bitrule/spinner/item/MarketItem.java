package it.bitrule.spinner.item;

import cn.nukkit.item.Item;
import lombok.Data;
import lombok.NonNull;

import java.util.UUID;

@Data
public final class MarketItem {

    private final @NonNull UUID uniqueId;
    private final @NonNull Item nukkitItem;

    private int pointsCost = -1;
    private int slot = -1;
}