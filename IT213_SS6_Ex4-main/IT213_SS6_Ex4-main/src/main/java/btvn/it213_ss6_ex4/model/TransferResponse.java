package btvn.it213_ss6_ex4.model;

public record TransferResponse(
    boolean success,
    String transactionId,
    String message,
    String senderAccountId,
    String receiverAccountNumber,
    String bankCode,
    Double amount,
    String timestamp
) {}
