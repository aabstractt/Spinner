package it.bitrule.spinner.event.editor;

import cn.nukkit.Player;
import cn.nukkit.event.Event;
import cn.nukkit.event.HandlerList;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true) @Data
public final class MarketItemUpdateEvent<T> extends Event {

    @Getter private static final @NonNull HandlerList handlers = new HandlerList();

    /**
     * The player that is updating the market item
     */
    private final @NonNull Player source;
    /**
     * The unique identifier of the market item
     */
    private final @NonNull UUID itemId;

    /**
     * The key of the value that is being updated
     */
    private final @NonNull String key;
    /**
     * The new value
     */
    private final @NonNull T value;
}