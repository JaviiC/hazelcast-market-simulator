package com.training.market.domain.model.market;

public class ReconnectMarketMessage extends MarketMessage{
    public ReconnectMarketMessage(String message) {
        super(true, message);
    }
}
