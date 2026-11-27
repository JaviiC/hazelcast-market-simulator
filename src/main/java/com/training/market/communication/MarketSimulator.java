package com.training.market.communication;

import com.training.market.domain.exception.MarketConnectionTrace;
import com.training.market.domain.exception.QuoteRequestException;
import com.training.market.domain.exception.QuoteServiceException;
import com.training.market.domain.exception.QuoteStatusReportException;
import com.training.market.domain.model.market.DisconnectMarketMessage;
import com.training.market.domain.model.market.MarketMessage;
import com.training.market.domain.model.market.ReconnectMarketMessage;
import com.training.market.domain.model.quote.QuoteMessage;
import com.training.market.domain.model.quote.QuoteRequest;
import com.training.market.domain.model.quote.QuoteStatusReport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class MarketSimulator {

    private static final Logger log = LoggerFactory.getLogger(MarketSimulator.class);

    private final MessageChannel channel;

    public MarketSimulator(MessageChannel channel) {
        this.channel = channel;
    }

    public QuoteMessage receiveResponse() throws InterruptedException {

        QuoteMessage response = channel.getToSimulator().take();

        if (response instanceof DisconnectMarketMessage){
            boolean sent = channel.getToSimulator().offer(response);
            if (!sent)
                throw new QuoteServiceException("Unable to send QuoteRequest");
        }
        return response;
    }

    public void sendRequestQuote(QuoteRequest request) throws InterruptedException {

        if (!channel.getToSimulator().isEmpty())
            if (!verifyMarketConnection())
                throw new MarketConnectionTrace("The market is NOT AVAILABLE");

        if (request == null)
            throw new QuoteRequestException("QuoteRequest cannot be null");

        log.info("[SENDING QUOTE REQUEST] {}", request);

        boolean sent = channel.getToMarketMaker().offer(request);

        if (!sent)
            throw new QuoteServiceException("Unable to send QuoteRequest");

        log.info("[REQUEST CORRECTLY SENT]");
    }

    private boolean verifyMarketConnection() throws InterruptedException {

        log.info("Verifying Market Connection");

        QuoteMessage response = channel.getToSimulator().take();

        if (response instanceof DisconnectMarketMessage){
            log.error("[MARKET IS NOT AVAILABLE]");
            channel.getToSimulator().offer(response);
            return false;
        }
        else if (!(response instanceof ReconnectMarketMessage))
            channel.getToSimulator().offer(response);

        return true;
    }

    public ResponseEntity<Void> sendStatusReport(QuoteStatusReport report) {

        if (report == null)
            throw new QuoteStatusReportException("QuoteStatusReport cannot be null");

        log.info("[SENDING QUOTE STATUS REPORT ({})]: {}",report.getStatus(), report.getRequestId());
        boolean sent = channel.getToMarketMaker().offer(report);

        if (!sent)
            throw new QuoteServiceException("Unable to send QuoteStatusReport");

        log.info("[STATUS REPORT SENT]");
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

}
