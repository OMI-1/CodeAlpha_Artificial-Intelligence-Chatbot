package java_chatbot;

import java.util.Scanner;

public class ChatbotApp {
    public static void main(String[] args) {
        Chatbot bot = new Chatbot();
        Scanner sc = new Scanner(System.in);

        System.out.println("Console Chatbot. 'exit' to quit. Teach with: teach:question -> answer");

        while (true) {
            System.out.print("You: ");
            String line = sc.nextLine().trim();
            if (line.equalsIgnoreCase("exit")) break;

            if (line.toLowerCase().startsWith("teach:")) {
                String rem = line.substring(6).trim();
                String[] parts = rem.split("->",2);
                if (parts.length < 2 || parts[0].trim().isEmpty() || parts[1].trim().isEmpty()) {
                    System.out.println("Bot: Teach format incorrect. Use: teach:question -> answer");
                    continue;
                }
                bot.teach(NLPUtils.normalize(parts[0].trim()), parts[1].trim());
                System.out.println("Bot: Learned!");
                continue;
            }

            String reply = bot.respond(line);
            System.out.println("Bot: " + reply);
        }

        sc.close();
        System.out.println("Goodbye!");
    }
}
