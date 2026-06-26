package wayfinder.service;

import wayfinder.data.Database;
import wayfinder.model.Experience;
import wayfinder.model.MedicalCondition;

import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

public class AiService {
    private static final String OLLAMA_URL    = "http://localhost:11434/api/generate";
    private static final String MODEL         = "llama3";
    private static final int    TIMEOUT_SECONDS = 7;

    private final Database   db = Database.getInstance();
    private final HttpClient httpClient;

    public AiService() {
        httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(TIMEOUT_SECONDS))
            .build();
    }

    public String generateAnswer(String conditionId, String questionText) {
        MedicalCondition condition = db.getConditionById(conditionId);
        if (condition == null) return "Condition not found in the system.";

        List<Experience> published = db.getExperiencesByCondition(conditionId, Experience.Status.PUBLISHED);
        if (published.isEmpty()) {
            return "There are currently no approved experiences for " + condition.getName()
                + ".\n\nPlease check back later as our community grows.";
        }

                try {
            String expText = published.stream()
                .map(e -> "Title: " + e.getTitle() + "\nRegion: " + e.getRegion()
                        + "\nExperience: " + e.getContent())
                .collect(Collectors.joining("\n\n---\n\n"));

            String prompt = """
                You are WayFinder AI Support, a compassionate assistant helping families
                navigate medical and developmental conditions. Answer based ONLY on the
                community experiences below. Be empathetic and concise (under 150 words).
                Always remind users to consult a qualified professional.

                Condition: %s
                Community Experiences:
                %s

                Question: %s
                """.formatted(condition.getName(), expText, questionText);

            HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(OLLAMA_URL))
                .timeout(Duration.ofSeconds(TIMEOUT_SECONDS))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                    "{\"model\":\"%s\",\"prompt\":%s,\"stream\":false}"
                        .formatted(MODEL, jsonString(prompt)),
                    StandardCharsets.UTF_8))
                .build();

            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            String result = parseResponse(resp.body());
            if (!result.isBlank()) return result;

        } catch (Exception ignored) {
        }
        return buildMockResponse(condition, published, questionText);
    }

    private String buildMockResponse(MedicalCondition condition,
                                     List<Experience> experiences,
                                     String question) {
        StringBuilder sb = new StringBuilder();
        sb.append("Based on ").append(experiences.size())
          .append(" approved experience").append(experiences.size() > 1 ? "s" : "")
          .append(" shared by the WayFinder community for ")
          .append(condition.getName()).append(":\n\n");

        int count = 0;
        for (Experience exp : experiences) {
            if (count >= 2) break;
            String content = exp.getContent();
            String snippet = content.length() > 120 ? content.substring(0, 120) + "…" : content;
            sb.append("• ").append(exp.getTitle()).append(" — ").append(snippet).append("\n");
            count++;
        }

        sb.append("\n");

        String qLower = question.toLowerCase();
        if (qLower.contains("riyadh") || qLower.contains("jeddah") ||
            qLower.contains("dammam") || qLower.contains("school") ||
            qLower.contains("doctor") || qLower.contains("hospital")) {
            sb.append("💡 Tip: Use the Search page and filter by your region ")
              .append("to find location-specific resources and experiences.\n\n");
        }

        sb.append("This is community guidance, not a medical diagnosis. ")
          .append("Please consult a qualified professional for treatment decisions.");

        return sb.toString();
    }

    private String jsonString(String s) {
        return "\"" + s.replace("\\", "\\\\")
                       .replace("\"", "\\\"")
                       .replace("\n", "\\n")
                       .replace("\r", "\\r")
                       .replace("\t", "\\t") + "\"";
    }

    private String parseResponse(String json) {
        int idx = json.indexOf("\"response\":");
        if (idx == -1) return "";
        int start = json.indexOf('"', idx + 11) + 1;
        int end   = json.indexOf('"', start);
        StringBuilder sb = new StringBuilder();
        while (end != -1 && json.charAt(end - 1) == '\\') {
            sb.append(json, start, end - 1).append('"');
            start = end + 1;
            end   = json.indexOf('"', start);
        }
        if (end == -1) return "";
        sb.append(json, start, end);
        return sb.toString()
                 .replace("\\n", "\n").replace("\\r", "\r")
                 .replace("\\t", "\t").replace("\\\"", "\"")
                 .replace("\\\\", "\\");
    }
}
