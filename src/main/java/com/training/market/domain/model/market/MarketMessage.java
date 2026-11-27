package com.training.market.domain.model.market;

import com.training.market.domain.model.quote.QuoteMessage;

import java.util.UUID;

public class MarketMessage extends QuoteMessage {

    private static final long serialVersionUID = 1L;

    private boolean active;
    private final String message;

    public MarketMessage(boolean active, String message) {
        super(UUID.randomUUID(), "");
        this.active = active;
        this.message = message;
    }

    public boolean isActive() {
        return active;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "\nMarketMessage" +
                "\n{" +
                "\n   active=" + active +
                ",\n   message='" + message +
                "\n}";
    }
}
