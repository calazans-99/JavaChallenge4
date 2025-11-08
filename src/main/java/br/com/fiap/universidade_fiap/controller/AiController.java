package br.com.fiap.universidade_fiap.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AiController {

    private final ChatClient chatClient;

    public AiController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/ai")
    public String aiPage(Model model) {
        // Evita NPE nos th:if da view na 1ª carga
        model.addAttribute("question", null);
        model.addAttribute("response", null);
        model.addAttribute("error", null);
        return "ai/ai"; // templates/ai/ai.html
    }

    @PostMapping("/ai")
    public String askAi(@RequestParam("question") String question, Model model) {
        String q = question == null ? "" : question.trim();

        if (q.isEmpty()) {
            model.addAttribute("error", "Digite uma pergunta antes de enviar.");
            model.addAttribute("question", null);
            model.addAttribute("response", null);
            return "ai/ai";
        }

        try {
            String response = chatClient
                    .prompt()
                    .user(q)
                    .call()
                    .content();

            model.addAttribute("question", q);
            model.addAttribute("response", response);
            model.addAttribute("error", null);
        } catch (Exception e) {
            // Erros comuns: variável OPENAI_API_KEY ausente, timeout, rede, etc.
            model.addAttribute("question", q);
            model.addAttribute("response", null);
            model.addAttribute("error",
                    "Não foi possível obter resposta no momento. Verifique a chave OPENAI_API_KEY e a conexão.");
        }

        return "ai/ai"; // templates/ai/ai.html
    }
}
