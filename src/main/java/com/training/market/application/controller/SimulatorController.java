package com.training.market.application.controller;

import com.training.market.communication.MarketSimulator;
import com.training.market.domain.model.market.MarketMessage;
import com.training.market.domain.model.quote.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/simulator")
@Tag(name = "Client Simulator", description = "simule clients quote request to the Market and receive its response")
public class SimulatorController {

    private static final Logger log = LoggerFactory.getLogger(SimulatorController.class);
    private final MarketSimulator simulator;

    public SimulatorController(MarketSimulator simulator) {
        this.simulator = simulator;
    }

    @GetMapping
    public ResponseEntity<QuoteMessage> receiveResponse() throws InterruptedException {

        QuoteMessage received = simulator.receiveResponse();

        log.info("[QUOTE RESPONSE RECEIVED] {}", received);

        if (received instanceof Quote)
            return ResponseEntity.status(HttpStatus.OK).body(received);

        if (received instanceof QuoteRequestReject)
            return ResponseEntity
                    .status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(received);

        if (received instanceof MarketMessage){
            return ResponseEntity
                    .status(HttpStatus.PRECONDITION_REQUIRED)
                    .body(received);
        }

        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PostMapping
    public ResponseEntity<Void> sendRequestQuote(@RequestBody QuoteRequest request) throws InterruptedException {
        simulator.sendRequestQuote(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/status-report")
    public ResponseEntity<Void> sendStatusReport(@RequestBody QuoteStatusReport status){
        return simulator.sendStatusReport(status);
    }

}
