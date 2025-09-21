package DeliveryRobot;

import java.util.*;
import java.util.concurrent.ExecutionException;

public class Main {

    public static final Map<Integer, Integer> sizeToFreq = new HashMap<>();

    public static void main(String[] args) throws InterruptedException, ExecutionException {

        List<Thread> threads = new ArrayList<>();
        long startTs = System.currentTimeMillis(); // start time

        Runnable runnable = () -> {
            String route = generateRoute("RLRFR", 100);
            int count = 0;
            for (int i = 0; i < route.length(); i++) {
                if (route.charAt(i) == 'R') {
                    count++;
                }
            }
            System.out.println("Маршрут: " + route + " | R: " + count);

            synchronized (sizeToFreq) {
                sizeToFreq.merge(count, 1, Integer::sum);
            }
        };

        int numberOfRoutes = 1000; // количество маршрутов
        for (int i = 0; i < numberOfRoutes; i++) {
            Thread thread = new Thread(runnable);
            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join(); // зависаем, ждём когда поток объект которого лежит в thread завершится
        }

        long endTs = System.currentTimeMillis(); // end time

        System.out.println("Time: " + (endTs - startTs) + "ms");

        analyzeResults();
    }

    public static String generateRoute(String letters, int length) {
        Random random = new Random();
        StringBuilder route = new StringBuilder();
        for (int i = 0; i < length; i++) {
            route.append(letters.charAt(random.nextInt(letters.length())));
        }
        return route.toString();
    }

    public static void analyzeResults() {
        List<Map.Entry<Integer, Integer>> entries;
        synchronized (sizeToFreq) {
            entries = new ArrayList<>(sizeToFreq.entrySet());
        }
        entries.sort((a, b) -> {
            int compare = Integer.compare(b.getValue(), a.getValue());
            return (compare != 0) ? compare : Integer.compare(a.getKey(), b.getKey());
        });

        if (entries.isEmpty()) {
            System.out.println("Количество повторений отсутствует.");
            return;
        }

        Map.Entry<Integer, Integer> top = entries.get(0);
        System.out.printf("Самое частое количество повторений %d (встретилось %d раз)",
                top.getKey(), top.getValue());

        System.out.println();

        System.out.println("Другие размеры:");
        for (int i = 1; i < entries.size(); i++) {
            Map.Entry<Integer, Integer> e = entries.get(i);
            System.out.printf("- %d (%d раз)", e.getKey(), e.getValue());
            System.out.println();
        }
    }
}
