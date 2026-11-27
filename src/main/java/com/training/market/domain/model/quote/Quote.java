package com.training.market.domain.model.quote;

import com.training.market.domain.model.quote.state.ActiveQuoteState;
import com.training.market.domain.model.quote.state.QuoteState;
import com.training.market.domain.model.quote.state.QuoteStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class Quote extends QuoteIdentifiedMessage {

    private static final long serialVersionUID = 1L;

    private static final String INVALID_QUOTE_STATUS = "INVALID_QUOTE_STATUS";

    private final BigDecimal bidPrice;
    private final BigDecimal askPrice;
    private final Instant createdAt;
    private final QuoteState status;

    public Quote(UUID requestId,
                 String instrumentIsin,
                 BigDecimal bidPrice,
                 BigDecimal askPrice) {
        super(UUID.randomUUID(), requestId, instrumentIsin);
        this.bidPrice = bidPrice;
        this.askPrice = askPrice;
        this.status = new ActiveQuoteState(QuoteStatus.QUOTED);
        this.createdAt = Instant.now();
    }

    public BigDecimal getBidPrice() {
        return bidPrice;
    }

    public BigDecimal getAskPrice() {
        return askPrice;
    }

    public QuoteStatus getStatus() {
        return status.getStatus();
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public synchronized void execute() {
        this.status.execute();
    }

    public synchronized void cancel() {
        this.status.cancel();
    }

    @Override
    public String toString() {
        return "\nQuote" +
                "\n{" +
                "\n   status=" + status +
                ",\n   quoteId=" + quoteId +
                ",\n   requestId=" + requestId +
                ",\n   instrumentIsin=" + instrumentIsin +
                ",\n   askPrice=" + askPrice +
                ",\n   bidPrice=" + bidPrice +
                ",\n   createdAt=" + createdAt +
                "\n}";
    }

}
