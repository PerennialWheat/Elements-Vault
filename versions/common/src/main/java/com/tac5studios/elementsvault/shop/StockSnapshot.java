package com.tac5studios.elementsvault.shop;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * A shop's live stock when it was measured. Player shops are read from their container (and linked
 * vault) and only while their chunk is loaded. Server shops keep stock in their saved rows, so
 * it's always known.
 */
public record StockSnapshot(String shopId, Instant measuredAt, List<OfferStock> offers) {

    public StockSnapshot {
        offers = List.copyOf(offers);
    }

    /** Stock for the offer with this key, if the shop has one. */
    public Optional<OfferStock> offer(String key) {
        for (OfferStock o : offers) {
            if (o.key().equals(key)) return Optional.of(o);
        }
        return Optional.empty();
    }
}
