package btvn.it213_ss6_ex4.model;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public record TransferRequest(
    @JsonPropertyDescription("Mã hoặc số tài khoản của người chuyển tiền (bắt buộc). Ví dụ: 'ACC999999' hoặc '10101010'")
    String senderAccountId,

    @JsonPropertyDescription("Số tài khoản của người nhận tiền (bắt buộc). Ví dụ: '123456'")
    String receiverAccountNumber,

    @JsonPropertyDescription("Tên hoặc mã ngân hàng thụ hưởng (bắt buộc). Ví dụ: 'Techcombank', 'Vietcombank', 'MBBank'")
    String bankCode,

    @JsonPropertyDescription("Số tiền chuyển tính theo VNĐ (bắt buộc). Ví dụ: 100000.0 cho 100k, 200000.0 cho 200k")
    Double amount
) {}
