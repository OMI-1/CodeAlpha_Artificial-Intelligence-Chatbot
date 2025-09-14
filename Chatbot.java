package java_chatbot;

import java.io.*;
import java.util.*;

public class Chatbot {
    private final Map<String, String> qa = new LinkedHashMap<>();
    private final List<String> fallbacks = Arrays.asList(
        "Sorry, I didn't get that. Could you rephrase?",
        "I'm not sure about that. Try asking differently.",
        "I don't know that yet — you can teach me with: teach:question -> answer"
    );
    private final File knowledgeFile;

    public Chatbot() {
        knowledgeFile = new File("knowledge.txt");
        loadDefaults();
        loadKnowledgeFromFile();
    }

    private void loadDefaults() {
        qa.put("hello", "Hello! How can I help you today?");
        qa.put("hi", "Hi there! What would you like to know?");
        qa.put("how are you", "I'm a bot — always ready to help!");
        qa.put("what is ai", "AI stands for Artificial Intelligence — systems that mimic human cognition.");
        qa.put("what is machine learning", "Machine learning is a field of AI where systems learn from data.");
        qa.put("how to build chatbot", "Start with intents, sample utterances, and a knowledge store. You can be rule-based or ML-based.");
        qa.put("bye", "Goodbye! Have a great day.");
        qa.put("thanks", "You're welcome!");
    }

    public synchronized void teach(String question, String answer) {
        if (question == null || answer == null) return;
        String q = question.trim().toLowerCase();
        qa.put(q, answer.trim());
        persistSingle(q, answer.trim());
    }

    private void persistSingle(String q, String a) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(knowledgeFile, true))) {
            String safeQ = q.replace("|", " ");
            String safeA = a.replace("|", " ");
            pw.println(safeQ + "|" + safeA);
        } catch (IOException e) {
            System.err.println("Failed to persist knowledge: " + e.getMessage());
        }
    }

    private void loadKnowledgeFromFile() {
        if (!knowledgeFile.exists()) return;
        try (Scanner sc = new Scanner(knowledgeFile)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                String[] parts = line.split("\\|", 2);
                if (parts.length == 2) {
                    qa.put(parts[0].trim().toLowerCase(), parts[1].trim());
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to load knowledge: " + e.getMessage());
        }
    }

    public String respond(String input) {
        if (input == null) return randomFallback();
        String norm = NLPUtils.normalize(input);
        if (norm.isEmpty()) return randomFallback();

        // 1) Exact match
        if (qa.containsKey(norm)) return qa.get(norm);

        // 2) Substring match
        for (String key : qa.keySet()) {
            if (norm.contains(key)) return qa.get(key);
        }

        // 3) Keyword scoring (best overlap)
        List<String> inKeys = NLPUtils.keywordsList(norm);
        String best = null; int bestScore = 0;
        for (String key : qa.keySet()) {
            int score = intersectionSize(inKeys, NLPUtils.keywordsList(key));
            if (score > bestScore) { bestScore = score; best = key; }
        }
        if (best != null && bestScore > 0) return qa.get(best);

        // 4) Simple pattern: "what is X"
        if (norm.startsWith("what is ")) {
            String subj = norm.substring(8).trim();
            if (!subj.isEmpty()) return "Short definition: " + capitalize(subj) + " — I'm learning more definitions.";
        }

        // fallback
        return randomFallback();
    }

    private int intersectionSize(List<String> a, List<String> b) {
        Set<String> sa = new HashSet<>(a);
        int c = 0;
        for (String s : b) if (sa.contains(s)) c++;
        return c;
    }

    private String randomFallback() {
        return fallbacks.get(new Random().nextInt(fallbacks.size()));
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0,1).toUpperCase() + s.substring(1);
    }
}
