package com.training.market.domain.model.quote;

import java.util.UUID;

public class QuoteCancel extends QuoteIdentifiedMessage{

    private static final long serialVersionUID = 1L;

    private final String reason;
    public QuoteCancel(UUID quoteId, UUID requestId, String instrumentIsin, String reason) {
        super(quoteId, requestId, instrumentIsin);
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }

    @Override
    public String toString() {
        return "QuoteCancel" +
                "\n{" +
                "\n   reason='" + reason + '\'' +
                ",\n   quoteId=" + quoteId +
                ",\n   requestId=" + requestId +
                ",\n   instrumentIsin=" + instrumentIsin +
                "\n}";
    }
}
