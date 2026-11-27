package com.training.market.domain.model.quote;

import com.training.market.domain.model.quote.state.QuoteStatus;

import java.util.UUID;

public class QuoteStatusReport extends QuoteIdentifiedMessage{

    private static final long serialVersionUID = 1L;

    private final QuoteStatus status;

    protected QuoteStatusReport(
            UUID quoteId,
            UUID requestId,
            String instrumentIsin,
            QuoteStatus satus) {
        super(quoteId, requestId, instrumentIsin);
        this.status = satus;
    }

    public QuoteStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "QuoteStatusReport" +
                "\n{" +
                "\n   status=" + status +
                ",\n   quoteId=" + quoteId +
                ",\n   requestId=" + requestId +
                ",\n   instrumentId=" + instrumentIsin +
                "\n}";
    }

}
