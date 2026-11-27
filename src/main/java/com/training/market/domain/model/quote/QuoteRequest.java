package com.training.market.domain.model.quote;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public class QuoteRequest extends QuoteMessage{

    private static final long serialVersionUID = 1L;

    @JsonCreator
    public QuoteRequest(
            @JsonProperty("instrumentIsin") String instrumentIsin) {
        super(UUID.randomUUID(), instrumentIsin);
    }

    @Override
    public String toString() {
        return "\nQuoteRequest" +
                "\n{" +
                "\n   requestId=" + requestId +
                ",\n   instrumentIsin=" + instrumentIsin +
                "\n}";
    }

}
