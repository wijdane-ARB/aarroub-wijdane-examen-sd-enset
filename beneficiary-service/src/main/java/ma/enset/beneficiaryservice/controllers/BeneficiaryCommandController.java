package ma.enset.beneficiaryservice.controllers;

import ma.enset.beneficiaryservice.commands.*;
import ma.enset.beneficiaryservice.dto.BeneficiaryRequest;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.UUID;
import java.util.Map;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;

    public BeneficiaryCommandController(
            CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    public ResponseEntity<?> create(
            @RequestBody BeneficiaryRequest request) {

        String id = UUID.randomUUID().toString();

        try {
            commandGateway.sendAndWait(
                new CreateBeneficiaryCommand(
                    id,
                    request.firstName(),
                    request.lastName(),
                    request.rib(),
                    request.type()
                )
            );

            return ResponseEntity.status(201).body(
                Map.of("id", id, "message", "Beneficiary created")
            );

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                Map.of("error", e.getMessage() == null ?
                    "Command failed" : e.getMessage())
            );
        }
    }
}