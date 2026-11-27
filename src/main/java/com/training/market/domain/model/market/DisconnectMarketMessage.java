package com.training.market.domain.model.market;

public class DisconnectMarketMessage extends MarketMessage{
    public DisconnectMarketMessage(String message) {
        super(false, message);
    }
}
