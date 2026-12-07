package ma.enset.transferservice.entities;

import jakarta.persistence.*;
import ma.enset.transferservice.enums.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transfers")
public class Transfer {

    @Id
    private String id;

    private String beneficiaryId;
    private String sourceRib;

    @Column(precision = 19, scale = 2)
    private BigDecimal amount;

    private String description;
    private Instant date;

    @Enumerated(EnumType.STRING)
    private TransferType type;

    @Enumerated(EnumType.STRING)
    private TransferStatus status;

    public Transfer() {}

    public Transfer(String id, String beneficiaryId,
                    String sourceRib, BigDecimal amount,
                    String description, Instant date,
                    TransferType type, TransferStatus status) {
        this.id = id;
        this.beneficiaryId = beneficiaryId;
        this.sourceRib = sourceRib;
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.type = type;
        this.status = status;
    }

    public String getId() { return id; }
    public String getBeneficiaryId() { return beneficiaryId; }
    public String getSourceRib() { return sourceRib; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
    @com.fasterxml.jackson.annotation.JsonFormat(shape = com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING)
    public Instant getDate() { return date; }
    public TransferType getType() { return type; }
    public TransferStatus getStatus() { return status; }

    public void setStatus(TransferStatus status) {
        this.status = status;
    }
}