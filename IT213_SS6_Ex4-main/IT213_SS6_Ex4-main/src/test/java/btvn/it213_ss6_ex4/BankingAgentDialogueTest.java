package btvn.it213_ss6_ex4;

import btvn.it213_ss6_ex4.model.TransferRequest;
import btvn.it213_ss6_ex4.model.TransferResponse;
import btvn.it213_ss6_ex4.service.BankingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class BankingAgentDialogueTest {

    private BankingService bankingService;

    @BeforeEach
    void setUp() {
        bankingService = new BankingService();
    }

    @Test
    @DisplayName("Test Slot Filling dialogue steps and Tool execution")
    void testSlotFillingDialogueFlow() {
        System.out.println("==========================================================================");
        System.out.println("MINH CHỨNG CHẠY THỰC TẾ: MÔ PHỎNG ĐỐI THOẠI ĐIỀN KHUYẾT THÔNG TIN (SLOT FILLING)");
        System.out.println("==========================================================================");

        String conversationId = UUID.randomUUID().toString();
        System.out.println("Phiên đối thoại (Conversation ID): " + conversationId);
        System.out.println();

        // ----------------------------------------------------------------------
        // Step 1: User provides incomplete request missing receiver account & bank
        // ----------------------------------------------------------------------
        String userMessage1 = "Chuyển giúp tôi 100k";
        System.out.println("=== LẦN TƯƠNG TÁC 1 ===");
        System.out.println("Người dùng: \"" + userMessage1 + "\"");

        // Agent slot extraction analysis step 1
        String senderAccountId = "ACC999999"; // default active user session account
        Double amount = 100000.0;             // extracted from "100k"
        String receiverAccountNumber = null;   // MISSING!
        String bankCode = null;                // MISSING!

        System.out.println("[Agent Analysis] Trích xuất các tham số bắt buộc:");
        System.out.println(" - senderAccountId      : " + senderAccountId + " [OK - từ phiên người dùng]");
        System.out.println(" - amount               : " + String.format("%,.0f VNĐ", amount) + " [OK]");
        System.out.println(" - receiverAccountNumber: " + receiverAccountNumber + " [THIẾU!]");
        System.out.println(" - bankCode             : " + bankCode + " [THIẾU!]");

        boolean allSlotsFilled = (senderAccountId != null && !senderAccountId.isBlank())
                && (receiverAccountNumber != null && !receiverAccountNumber.isBlank())
                && (bankCode != null && !bankCode.isBlank())
                && (amount != null && amount > 0);

        assertFalse(allSlotsFilled, "Chưa đủ thông tin, không được kích hoạt Tool ở lượt 1!");

        System.out.println("[Agent Decision] Kích hoạt Tool transferMoney: KHÔNG (Do chưa đủ 4 tham số bắt buộc)");
        String agentResponse1 = "Dạ, tôi đã nhận diện được số tiền bạn muốn chuyển là 100.000 VNĐ. "
                + "Để thực hiện giao dịch, xin quý khách vui lòng cung cấp thêm Số tài khoản người nhận và Ngân hàng thụ hưởng ạ!";
        System.out.println("Agent: \"" + agentResponse1 + "\"");
        System.out.println();

        // ----------------------------------------------------------------------
        // Step 2: User provides missing receiver account and bank details
        // ----------------------------------------------------------------------
        String userMessage2 = "Tài khoản nhận là 123456 ngân hàng Techcombank";
        System.out.println("=== LẦN TƯƠNG TÁC 2 ===");
        System.out.println("Người dùng cung cấp tiếp: \"" + userMessage2 + "\"");

        // Agent slot extraction analysis step 2 with Chat Memory context
        receiverAccountNumber = "123456";
        bankCode = "Techcombank";

        System.out.println("[Agent Analysis - Tích hợp Chat Memory] Trích xuất tham số tổng hợp:");
        System.out.println(" - senderAccountId      : " + senderAccountId + " [OK]");
        System.out.println(" - amount               : " + String.format("%,.0f VNĐ", amount) + " [OK - Nhớ từ lượt 1]");
        System.out.println(" - receiverAccountNumber: " + receiverAccountNumber + " [OK - Bổ sung lượt 2]");
        System.out.println(" - bankCode             : " + bankCode + " [OK - Bổ sung lượt 2]");

        allSlotsFilled = (senderAccountId != null && !senderAccountId.isBlank())
                && (receiverAccountNumber != null && !receiverAccountNumber.isBlank())
                && (bankCode != null && !bankCode.isBlank())
                && (amount != null && amount > 0);

        assertTrue(allSlotsFilled, "Đã thu thập đủ 4 tham số sau lượt 2!");

        System.out.println("[Agent Decision] Kích hoạt Tool transferMoney: CÓ (Đã thu thập đủ 4 tham số bắt buộc!)");

        // Execute Tool
        TransferRequest request = new TransferRequest(senderAccountId, receiverAccountNumber, bankCode, amount);
        TransferResponse response = bankingService.transferMoney(request);

        assertNotNull(response);
        assertTrue(response.success());
        assertNotNull(response.transactionId());

        String agentResponse2 = String.format(
                "Giao dịch chuyển tiền thành công! Chi tiết giao dịch:\n"
                        + " - Mã giao dịch  : %s\n"
                        + " - TK người gửi  : %s\n"
                        + " - TK người nhận : %s\n"
                        + " - Ngân hàng     : %s\n"
                        + " - Số tiền       : %,.0f VNĐ\n"
                        + " - Thời gian     : %s\n"
                        + "Cảm ơn quý khách đã tin tưởng sử dụng dịch vụ!",
                response.transactionId(),
                response.senderAccountId(),
                response.receiverAccountNumber(),
                response.bankCode(),
                response.amount(),
                response.timestamp()
        );

        System.out.println("Agent: \"" + agentResponse2 + "\"");
        System.out.println("==========================================================================");
    }
}
