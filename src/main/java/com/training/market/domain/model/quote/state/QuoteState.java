package com.training.market.domain.model.quote.state;

import java.io.Serializable;

public abstract class QuoteState implements Serializable {

    private static final long serialVersionUID = 1L;

    protected QuoteStatus status;

    protected QuoteState(QuoteStatus status) {
        this.status = status;
    }

    public QuoteStatus getStatus() {
        return status;
    }

    public abstract void execute();
    public abstract void cancel();

    @Override
    public String toString() {
        return status.toString();
    }
}
