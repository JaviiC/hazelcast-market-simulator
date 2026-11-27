package com.training.market.domain.model.quote;

import java.util.UUID;

public class QuoteRequestReject extends QuoteMessage{

    private static final long serialVersionUID = 1L;

    private final String reason;

    public QuoteRequestReject(UUID requestId, String instrumentIsin, String reason) {
        super(requestId, instrumentIsin);
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }

    @Override
    public String toString() {
        return "\nQuoteRequestReject" +
                "\n{" +
                "\n   reason='" + reason + '\'' +
                ",\n   requestId=" + requestId +
                ",\n   instrumentIsin=" + instrumentIsin +
                "\n}";
    }

}
