package com.training.market.domain.model.quote;

import java.util.UUID;

public abstract class QuoteIdentifiedMessage extends QuoteMessage{

    private static final long serialVersionUID = 1L;

    protected final UUID quoteId;

    protected QuoteIdentifiedMessage(UUID quoteId, UUID requestId, String instrumentIsin) {
        super(requestId, instrumentIsin);
        this.quoteId = quoteId;
    }

    public UUID getQuoteId() {
        return quoteId;
    }

}
