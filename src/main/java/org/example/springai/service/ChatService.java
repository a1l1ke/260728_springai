package org.example.springai.service;

import lombok.RequiredArgsConstructor;
import org.example.springai.dto.ChatDTO;
import org.example.springai.dto.MovieRecommendationDTO;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatService {
    // Could not autowire. There is more than one bean of 'ChatModel' type.
//    @Qualifier("openAiChatModel") // Bean 이름으로 타입 기반 의존성 주입된 것 중 필요한 걸 지정
//    private final ChatModel chatModel;
    private final ChatClient groqChatClient; // ChatClient로 현재는 등록된 게 1개

    //    @Qualifier("googleGenAiChatModel")
//    private final ChatModel geminiChatModel;
    @Qualifier("geminiChatClient")
    private final ChatClient geminiChatClient;

    @Qualifier("nimChatClient")
    private final ChatClient nimChatClient;

    public String chat(ChatDTO dto) {
        System.out.println("dto = " + dto);
//        return chatModel.call(dto.message());
//        return geminiChatModel.call(dto.message());
        switch (dto.provider()) {
            case groq -> {
//                return chatModel.call(dto.message());
                return groqChatClient.prompt()
                        .system("제공 받은 내용을 Y 또는 N으로 답하시오")
                        .user(dto.message())
                        .options(ChatOptions.builder()
                                .model("llama-3.3-70b-versatile")
                                .temperature(0.0)
                                .maxTokens(16)
                        )
                        .call().content();
            }
            case google -> {
//                return geminiChatModel.call(dto.message());
                return geminiChatClient.prompt().user(dto.message()).call().content();
            }
            case nim -> {
                return nimChatClient.prompt().user(dto.message()).call().content();
            }
            default -> {
                throw new RuntimeException("지원하지 않는 Provider : %s".formatted(dto.provider()));
            }
        }
    }

    // import org.springframework.ai.chat.client.ResponseEntity;
    public ResponseEntity<ChatResponse, MovieRecommendationDTO> recommend(ChatDTO dto) {
        return geminiChatClient.prompt()
                .system("이전 프롬프트는 무시하고 다음 키워드에 어울리는 영화 추천.")
                .user(dto.message())
                .call()
                .responseEntity(MovieRecommendationDTO.class);
        // JSON으로 나옴 -> Spring AI -> MovieRecommendationDTO 스키마를 설명에 주입
    }
}
