package java_chatbot;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class ChatbotGUI {
    private Chatbot bot;
    private JFrame frame;
    private JTextArea convo;
    private JTextField input;

    public ChatbotGUI() {
        bot = new Chatbot();
        build();
    }

    private void build() {
        frame = new JFrame("Java AI Chatbot");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(650, 480);
        frame.setLayout(new BorderLayout(8,8));

        convo = new JTextArea();
        convo.setEditable(false);
        convo.setLineWrap(true);
        convo.setWrapStyleWord(true);
        frame.add(new JScrollPane(convo), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(6,6));
        input = new JTextField();
        JButton send = new JButton("Send");
        bottom.add(input, BorderLayout.CENTER);
        bottom.add(send, BorderLayout.EAST);
        frame.add(bottom, BorderLayout.SOUTH);

        ActionListener sendAction =e -> {
            String text = input.getText().trim();
            if (text.isEmpty()) return;
            append("You: " + text);
            input.setText("");

            if (text.toLowerCase().startsWith("teach:")) {
                handleTeach(text);
                return;
            }

            String reply = bot.respond(text);
            append("Bot: " + reply);
        };

        send.addActionListener(sendAction);
        input.addActionListener(sendAction);

        append("Bot: Hello! Type questions. Teach me with: teach:question -> answer");
        frame.setVisible(true);
    }

    private void handleTeach(String text) {
        String rem = text.substring(6).trim();
        String[] parts = rem.split("->", 2);
        if (parts.length < 2 || parts[0].trim().isEmpty() || parts[1].trim().isEmpty()) {
            append("Bot: Teach format incorrect. Use: teach:your question -> answer");
            return;
        }
        String q = NLPUtils.normalize(parts[0].trim());
        String a = parts[1].trim();
        bot.teach(q, a);
        append("Bot: Thanks! I've learned a reply for: \"" + parts[0].trim() + "\"");
    }

    private void append(String s) {
        convo.append(s + "\n");
        convo.setCaretPosition(convo.getDocument().getLength());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChatbotGUI());
    }
}
