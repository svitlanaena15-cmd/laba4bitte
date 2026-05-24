import java.io.*;
import java.util.Scanner;

public class CommentRemover {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== ЛАБОРАТОРНА РОБОТА №4 ===");
        System.out.println("Видалення коментарів з Java-файлу\n");

        //vведення шляху до вхідного файлу
        System.out.print("Введіть шлях до Java-файлу (наприклад: /Users/ваше_ім'я/file.java): ");
        String inputFilePath = scanner.nextLine();

        //введення шляху для вихідного файлу
        System.out.print("Введіть шлях для збереження результату (наприклад: /шлях/cleaned.java): ");
        String outputFilePath = scanner.nextLine();

        try {
            System.out.println("\n[INFO] Початок обробки файлу...");
            System.out.println("[INFO] Вхідний файл: " + inputFilePath);

            String code = readFile(inputFilePath);
            System.out.println("[INFO] Файл успішно прочитано. Розмір: " + code.length() + " символів");

            String cleanedCode = removeComments(code);
            System.out.println("[INFO] Коментарі успішно видалено.");

            writeFile(outputFilePath, cleanedCode);
            System.out.println("[SUCCESS] Результат збережено у файл: " + outputFilePath);

            System.out.println("\n=== ГОТОВО! ===");

        } catch (IOException e) {
            System.out.println("[ERROR] Помилка роботи з файлом: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[ERROR] Невідома помилка: " + e.getMessage());
        }

        scanner.close();
    }

    //читання файлу
    private static String readFile(String filePath) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    //запис у файл
    private static void writeFile(String filePath, String content) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(content);
        }
    }

    //видалення коментарів // та /* */
    private static String removeComments(String code) {
        StringBuilder result = new StringBuilder();
        boolean inBlockComment = false;
        boolean inString = false;
        char prevChar = ' ';

        for (int i = 0; i < code.length(); i++) {
            char currentChar = code.charAt(i);

            //обробка рядкових літералів (щоб не видаляти // або /* всередині "")
            if (currentChar == '"' && prevChar != '\\') {
                inString = !inString;
            }

            if (!inString) {
                //початок блокового коментаря /* 
                if (currentChar == '/' && i + 1 < code.length() && code.charAt(i + 1) == '*') {
                    inBlockComment = true;
                    i++; // тута пропускаємо *
                    continue;
                }

                //кінець блокового коментаря */
                if (currentChar == '*' && i + 1 < code.length() && code.charAt(i + 1) == '/') {
                    inBlockComment = false;
                    i++; //туто попускаємо /
                    continue;
                }

                //однорядковий коментар //
                if (currentChar == '/' && i + 1 < code.length() && code.charAt(i + 1) == '/') {
                    //пропускаємо до кінця рядка
                    while (i < code.length() && code.charAt(i) != '\n') {
                        i++;
                    }
                    if (i < code.length()) {
                        result.append('\n');
                    }
                    continue;
                }
            }

            if (!inBlockComment) {
                result.append(currentChar);
            }

            prevChar = currentChar;
        }

        return result.toString();
    }
}