package com.tac5studios.elementsvault.event;

import com.tac5studios.elementsvault.shop.ShopSale;
import com.tac5studios.elementsvault.shop.ShopSaleReceipt;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

/**
 * Fired on the NeoForge game bus around every shop trade.
 *
 * @see Pre cancel a trade before any money or items move
 * @see Post a trade completed (items and money moved)
 */
public abstract class ShopSaleEvent extends Event {

    private final ShopSale sale;

    protected ShopSaleEvent(ShopSale sale) {
        this.sale = sale;
    }

    public ShopSale sale() {
        return sale;
    }

    /** Before settlement. Cancel to stop the trade; set a readable message for the player. */
    public static class Pre extends ShopSaleEvent implements ICancellableEvent {
        private Component message = Component.empty();

        public Pre(ShopSale sale) {
            super(sale);
        }

        public Component message() {
            return message;
        }

        public void setMessage(Component message) {
            this.message = message == null ? Component.empty() : message;
        }

        public void cancel(Component message) {
            this.message = message == null ? Component.empty() : message;
            setCanceled(true);
        }
    }

    /** After the items and money have both moved. */
    public static class Post extends ShopSaleEvent {
        private final ShopSaleReceipt receipt;

        public Post(ShopSale sale, ShopSaleReceipt receipt) {
            super(sale);
            this.receipt = receipt;
        }

        public ShopSaleReceipt receipt() {
            return receipt;
        }
    }
}
