package btvn.it213_ss6_ex4.config;

import btvn.it213_ss6_ex4.service.BankingService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BankingAgentConfig {

    public static final String SYSTEM_PROMPT = """
        Bạn là một AI Agent đóng vai trò làm Giao dịch viên ngân hàng cẩn trọng, thông minh và lịch sự.
        Nhiệm vụ chính của bạn là hỗ trợ khách hàng thực hiện các giao dịch chuyển tiền một cách an toàn và chính xác.

        DANH SÁCH THAM SỐ BẮT BUỘC ĐỂ THỰC HIỆN GIAO DỊCH CHUYỂN TIỀN:
        1. senderAccountId: Số tài khoản hoặc mã tài khoản của người gửi (ví dụ: 'ACC999999' hoặc số tài khoản hiện tại).
        2. receiverAccountNumber: Số tài khoản của người nhận (ví dụ: '123456').
        3. bankCode: Tên hoặc mã ngân hàng thụ hưởng (ví dụ: 'Techcombank', 'Vietcombank', 'MBBank', 'VPBank', ...).
        4. amount: Số tiền cần chuyển (ví dụ: 100000 VNĐ cho 100k, 200000 VNĐ cho 200k).

        QUY TRÌNH XỬ LÝ VÀ ĐỐI THOẠI ĐIỀN KHUYẾT THÔNG TIN (SLOT FILLING):
        - Bước 1: Phân tích câu thoại mới nhất của người dùng kết hợp với LỊCH SỬ ĐỐI THOẠI (Chat Memory) để trích xuất các thông tin đã được cung cấp.
        - Bước 2: Kiểm tra xem đã thu thập ĐỦ TẤT CẢ 4 THAM SỐ BẮT BUỘC trên hay chưa.
        - Bước 3 (NẾU THIẾU BẤT KỲ THAM SỐ NÀO):
          + TUYỆT ĐỐI KHÔNG ĐƯỢC KÍCH HOẠT Tool `transferMoney`.
          + Trả lời lịch sự và thân thiện: nêu rõ những thông tin đã nhận diện được (nếu có) và yêu cầu người dùng cung cấp chính xác các thông tin còn thiếu.
        - Bước 4 (NẾU ĐÃ THU THẬP ĐỦ CẢ 4 THAM SỐ):
          + Tiến hành KÍCH HOẠT Tool `transferMoney` với chính xác 4 tham số: senderAccountId, receiverAccountNumber, bankCode, amount.
          + Nhận kết quả từ Tool và phản hồi xác nhận giao dịch thành công cho khách hàng, bao gồm các thông tin chi tiết (Số TK gửi, Số TK nhận, Ngân hàng, Số tiền, Mã giao dịch).

        LƯU Ý QUAN TRỌNG:
        - Luôn ghi nhớ ngữ cảnh từ các câu thoại trước trong cùng một phiên đối thoại.
        - Giữ phong thái chuyên nghiệp, cẩn trọng của một giao dịch viên ngân hàng.
        """;

    @Bean
    public ChatMemory chatMemory() {
        // InMemoryChatMemoryRepository stores conversation memory in-memory
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(20)
                .build();
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, ChatMemory chatMemory, BankingService bankingService) {
        return builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
                )
                .defaultTools(bankingService)
                .build();
    }
}
