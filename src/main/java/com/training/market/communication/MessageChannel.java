package com.training.market.communication;

import com.hazelcast.collection.IQueue;
import com.hazelcast.core.HazelcastInstance;
import com.training.market.domain.model.quote.QuoteMessage;
import org.springframework.stereotype.Component;

@Component
public class MessageChannel {

    private final IQueue<QuoteMessage> toMarketMaker;

    private final IQueue<QuoteMessage> toSimulator;

    public MessageChannel(HazelcastInstance hazelcastInstance) {

        this.toMarketMaker =
                hazelcastInstance.getQueue("toMarketMaker");

        this.toSimulator =
                hazelcastInstance.getQueue("toSimulator");
    }

    public IQueue<QuoteMessage> getToMarketMaker() {
        return toMarketMaker;
    }

    public IQueue<QuoteMessage> getToSimulator() {
        return toSimulator;
    }
}
