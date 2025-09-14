package java_chatbot;
import java.util.*;

public class NLPUtils {
    private static final Set<String> STOPWORDS = new HashSet<>(Arrays.asList(
        "the","is","a","an","and","or","in","on","at","for","of","to","how","what","why","i","you","me","my","your","please"
    ));

    public static String normalize(String s) {
        if (s == null) return "";
        s = s.toLowerCase(Locale.ROOT);
        s = s.replaceAll("https?://\\S+"," ");
        s = s.replaceAll("\\S+@\\S+"," ");
        s = s.replaceAll("[^a-z0-9\\s]"," ");
        s = s.replaceAll("\\s+"," ").trim();
        return s;
    }

    public static List<String> keywordsList(String normalized) {
        List<String> out = new ArrayList<>();
        if (normalized == null || normalized.isEmpty()) return out;
        for (String t : normalized.split("\\s+")) {
            if (t.length() <= 1) continue;
            if (!STOPWORDS.contains(t)) out.add(t);
        }
        return out;
    }
}
