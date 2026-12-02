package ru.netology;

import java.util.Random;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadLocalRandom;

public class Main {
    private static final int TEXTS_COUNT = 10_000;
    private static final int TEXT_LENGTH = 100_000;
    private static final String LETTERS = "abc";

    public static final BlockingQueue<String> queueA = new ArrayBlockingQueue<>(100);
    public static final BlockingQueue<String> queueB = new ArrayBlockingQueue<>(100);
    public static final BlockingQueue<String> queueC = new ArrayBlockingQueue<>(100);

    public static void main(String[] args) throws InterruptedException {
        Thread generator = new Thread(() -> {
            try {
                for (int i = 0; i < TEXTS_COUNT; i++) {
                    String text = generateText(LETTERS, TEXT_LENGTH);

                    queueA.put(text);
                    queueB.put(text);
                    queueC.put(text);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "generator");

        Thread analyzerA = createAnalyzer(queueA, 'a');
        Thread analyzerB = createAnalyzer(queueB, 'b');
        Thread analyzerC = createAnalyzer(queueC, 'c');

        generator.start();
        analyzerA.start();
        analyzerB.start();
        analyzerC.start();

        generator.join();
        analyzerA.join();
        analyzerB.join();
        analyzerC.join();
    }

    public static String generateText(String letters, int length) {
        Random random = ThreadLocalRandom.current();
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(letters.charAt(random.nextInt(letters.length())));
        }
        return sb.toString();
    }

    private static Thread createAnalyzer(BlockingQueue<String> queue, char symbol) {
        return new Thread(() -> {
            int maxCount = -1;
            String maxText = "";

            try {
                for (int i = 0; i < TEXTS_COUNT; i++) {
                    String text = queue.take();
                    int count = countSymbol(text, symbol);

                    if (count > maxCount) {
                        maxCount = count;
                        maxText = text;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            System.out.println("Символ '" + symbol + "': максимум = " + maxCount);
            System.out.println(maxText);
        }, "analyzer-" + symbol);
    }

    private static int countSymbol(String text, char symbol) {
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == symbol) {
                count++;
            }
        }
        return count;
    }
}


