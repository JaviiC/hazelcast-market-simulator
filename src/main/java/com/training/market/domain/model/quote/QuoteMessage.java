package com.training.market.domain.model.quote;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public abstract class QuoteMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    protected final UUID requestId;
    protected final String instrumentIsin;

    protected QuoteMessage(UUID requestId, String instrumentIsin){
        this.requestId = requestId;
        this.instrumentIsin = Objects.requireNonNull(instrumentIsin);
    }

    public UUID getRequestId() {
        return requestId;
    }

    public String getInstrumentIsin() {
        return instrumentIsin;
    }

    @Override
    public String toString() {
        return "\nQuoteMessage{" +
                "\nrequestId=" + requestId +
                "\n, instrumentIsin=" + instrumentIsin +
                "\n}";
    }
}
