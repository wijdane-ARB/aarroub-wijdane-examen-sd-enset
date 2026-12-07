package ma.enset.transferservice.controllers;

import ma.enset.transferservice.commands.*;
import ma.enset.transferservice.dto.*;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.UUID;
import java.util.Map;
import java.time.Instant;

@RestController
@RequestMapping("/api/transfers")
public class TransferCommandController {

    private final CommandGateway commandGateway;

    public TransferCommandController(
            CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    public ResponseEntity<?> create(
            @RequestBody TransferRequest request) {

        String id = UUID.randomUUID().toString();

        try {
            commandGateway.sendAndWait(
                new CreateTransferCommand(
                    id,
                    request.beneficiaryId(),
                    request.sourceRib(),
                    request.amount(),
                    request.description(),
                    Instant.now(),
                    request.type()
                )
            );

            return ResponseEntity.status(201).body(
                Map.of(
                    "id", id,
                    "message", "Transfer created",
                    "status", "PENDING"
                )
            );

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                Map.of("error", e.getMessage() == null ?
                    "Command failed" : e.getMessage())
            );
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable String id,
            @RequestBody UpdateStatusRequest request) {

        try {
            commandGateway.sendAndWait(
                new UpdateTransferStatusCommand(
                    id,
                    request.status()
                )
            );

            return ResponseEntity.ok(
                Map.of(
                    "id", id,
                    "message", "Status updated",
                    "status", request.status().name()
                )
            );

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                Map.of("error", e.getMessage() == null ?
                    "Command failed" : e.getMessage())
            );
        }
    }
}