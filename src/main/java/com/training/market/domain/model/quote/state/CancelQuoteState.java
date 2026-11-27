package com.training.market.domain.model.quote.state;

import com.training.market.domain.exception.QuoteTransitionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CancelQuoteState extends QuoteState{

    private static final Logger log = LoggerFactory.getLogger(CancelQuoteState.class);

    private static final long serialVersionUID = 1L;

    protected CancelQuoteState(QuoteStatus status) {
        super(status);
    }

    @Override
    public void execute() {
        log.error("[ERROR TRANSITION]: Is not possible to execute a cancel Quote");
        throw new QuoteTransitionException("Is not possible to execute a cancel Quote");
    }

    @Override
    public void cancel() {
    log.error("[ERROR TRANSITION]: This Quote is already cancelled");
        throw new QuoteTransitionException("This Quote is already cancelled");
    }
}
