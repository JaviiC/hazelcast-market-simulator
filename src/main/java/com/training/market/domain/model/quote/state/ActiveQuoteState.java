package com.training.market.domain.model.quote.state;

public class ActiveQuoteState extends QuoteState {

    private static final long serialVersionUID = 1L;

    public ActiveQuoteState(QuoteStatus status) {
        super(status);
    }

    @Override
    public void execute() {
        new ExecutedQuoteState(QuoteStatus.EXECUTED);
    }

    @Override
    public void cancel() {
        new CancelQuoteState(QuoteStatus.CANCELLED);
    }
}
