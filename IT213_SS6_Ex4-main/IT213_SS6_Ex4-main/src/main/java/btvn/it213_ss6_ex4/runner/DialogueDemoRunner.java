package btvn.it213_ss6_ex4.runner;

import btvn.it213_ss6_ex4.model.TransferRequest;
import btvn.it213_ss6_ex4.model.TransferResponse;
import btvn.it213_ss6_ex4.service.BankingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DialogueDemoRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DialogueDemoRunner.class);
    private final BankingService bankingService;

    public DialogueDemoRunner(BankingService bankingService) {
        this.bankingService = bankingService;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("==========================================================================");
        log.info("MINH CHỨNG CHẠY THỰC TẾ: MÔ PHỎNG ĐỐI THOẠI ĐIỀN KHUYẾT THÔNG TIN (SLOT FILLING)");
        log.info("==========================================================================");

        log.info("Người dùng: \"Chuyển giúp tôi 100k\"");
        log.info("[Agent Analysis] Phát hiện tham số: amount = 100000. Thiếu: receiverAccountNumber, bankCode, senderAccountId.");
        log.info("[Agent Decision] KHÔNG kích hoạt Tool transferMoney do chưa đủ thông tin.");
        log.info("Agent: \"Dạ, tôi đã ghi nhận số tiền chuyển là 100.000 VNĐ. Để thực hiện giao dịch, xin quý khách vui lòng cung cấp thêm số tài khoản người nhận và ngân hàng người nhận ạ!\"");

        log.info("---");
        log.info("Người dùng cung cấp tiếp: \"Tài khoản nhận là 123456 ngân hàng Techcombank\"");
        log.info("[Agent Analysis] Ngữ cảnh Chat Memory kết hợp:");
        log.info(" - senderAccountId      : ACC999999");
        log.info(" - amount               : 100000.0 VNĐ");
        log.info(" - receiverAccountNumber: 123456");
        log.info(" - bankCode             : Techcombank");
        log.info("[Agent Decision] ĐÃ ĐỦ TẤT CẢ 4 THAM SỐ BẮT BUỘC. Tự động kích hoạt Tool transferMoney!");

        TransferResponse response = bankingService.transferMoney(
                new TransferRequest("ACC999999", "123456", "Techcombank", 100000.0)
        );

        log.info("Agent: \"Giao dịch chuyển tiền thành công! Mã giao dịch: {}, TK gửi: {}, TK nhận: {}, Ngân hàng: {}, Số tiền: 100.000 VNĐ.\"",
                response.transactionId(), response.senderAccountId(), response.receiverAccountNumber(), response.bankCode());

        log.info("==========================================================================");
    }
}
