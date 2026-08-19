package btvn.it213_ss6_ex4.service;

import btvn.it213_ss6_ex4.model.TransferRequest;
import btvn.it213_ss6_ex4.model.TransferResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class BankingService {

    private static final Logger log = LoggerFactory.getLogger(BankingService.class);

    @Tool(
        name = "transferMoney",
        description = "Thực hiện giao dịch chuyển tiền giữa các tài khoản ngân hàng. CHỈ KÍCH HOẠT KHI ĐÃ CÓ ĐỦ 4 THAM SỐ BẮT BUỘC: senderAccountId, receiverAccountNumber, bankCode, amount."
    )
    public TransferResponse transferMoney(TransferRequest request) {
        log.info("[TOOL EXECUTED] transferMoney called with parameters: senderAccountId={}, receiverAccountNumber={}, bankCode={}, amount={}",
                request.senderAccountId(), request.receiverAccountNumber(), request.bankCode(), request.amount());

        // Validate mandatory parameters
        if (request.senderAccountId() == null || request.senderAccountId().isBlank() ||
            request.receiverAccountNumber() == null || request.receiverAccountNumber().isBlank() ||
            request.bankCode() == null || request.bankCode().isBlank() ||
            request.amount() == null || request.amount() <= 0) {
            
            log.error("[TOOL ERROR] Tool invoked with incomplete or invalid parameters: {}", request);
            return new TransferResponse(
                false,
                null,
                "Lỗi: Thông tin chuyển tiền chưa đầy đủ hoặc không hợp lệ!",
                request.senderAccountId(),
                request.receiverAccountNumber(),
                request.bankCode(),
                request.amount(),
                LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            );
        }

        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        log.info("[TOOL SUCCESS] Transaction {} completed successfully.", transactionId);

        return new TransferResponse(
            true,
            transactionId,
            "Chuyển tiền thành công!",
            request.senderAccountId(),
            request.receiverAccountNumber(),
            request.bankCode(),
            request.amount(),
            timestamp
        );
    }
}
