package com.training.market.domain.model.quote.state;

import com.training.market.domain.exception.QuoteTransitionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExecutedQuoteState extends QuoteState{

    private static final Logger log = LoggerFactory.getLogger(ExecutedQuoteState.class);

    private static final long serialVersionUID = 1L;

    protected ExecutedQuoteState(QuoteStatus status) {
        super(status);
    }

    @Override
    public void execute() {
        log.error("[ERROR TRANSITION]: This Quote is already executed");
        throw new QuoteTransitionException("This Quote is already executed");
    }

    @Override
    public void cancel() {
        log.error("[ERROR TRANSITION]: Is not possible to cancel an executed Quote");
        throw new QuoteTransitionException("Is not possible to cancel an executed Quote");
    }
}
