package com.circulink.demo;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Educational Demonstration Class (NOT wired into production REST controllers).
 * Covers Core Java, Collections, Concurrency, and Date/Time primitives cleanly
 * for interview study without polluting the production architecture.
 */
public class JavaConceptsDemo {

    private volatile boolean running = true;

    public Map<String, Object> runCollectionsAndDateDemo() {
        Map<String, Object> summary = new LinkedHashMap<>();

        // 1. LinkedList & ArrayDeque (FIFO / LIFO queue operations)
        LinkedList<String> routeStops = new LinkedList<>();
        routeStops.add("South Zone");
        routeStops.addFirst("Depot");
        routeStops.addLast("Central Hub");

        ArrayDeque<String> recentActions = new ArrayDeque<>();
        recentActions.push("CREATED");
        recentActions.push("ACCEPTED");
        recentActions.push("COMPLETED");

        // 2. HashSet & LinkedHashSet (uniqueness & insertion order)
        Set<String> uniqueMaterials = new HashSet<>(List.of("PLASTIC", "METAL", "PLASTIC", "E_WASTE"));
        Set<String> orderedZones = new LinkedHashSet<>(List.of("North", "South", "Central", "South"));

        // 3. TreeMap & Iterator + Collections utility
        TreeMap<Integer, String> priorityLabels = new TreeMap<>();
        priorityLabels.put(3, "HIGH");
        priorityLabels.put(1, "LOW");
        priorityLabels.put(2, "MEDIUM");

        List<String> tags = new ArrayList<>(List.of("PLASTIC", "METAL", "PLASTIC"));
        int plasticFrequency = Collections.frequency(tags, "PLASTIC");

        Iterator<String> it = orderedZones.iterator();
        String firstZone = it.hasNext() ? it.next() : "N/A";

        // 4. Functional Interfaces (Supplier & Consumer)
        Supplier<String> idSupplier = () -> "DEMO-" + System.nanoTime();
        List<String> logged = new ArrayList<>();
        Consumer<String> logger = logged::add;
        logger.accept(idSupplier.get());

        // 5. Java Date & Time (LocalTime, Period, Duration)
        LocalTime shiftStart = LocalTime.of(8, 30);
        LocalTime shiftEnd = LocalTime.of(17, 0);
        Duration shiftLength = Duration.between(shiftStart, shiftEnd);
        Period membershipAge = Period.between(LocalDate.of(2025, 1, 1), LocalDate.now());

        summary.put("routeStops", routeStops);
        summary.put("lastAction", recentActions.peek());
        summary.put("uniqueMaterialCount", uniqueMaterials.size());
        summary.put("firstOrderedZone", firstZone);
        summary.put("sortedPriorityKeys", priorityLabels.keySet());
        summary.put("plasticFrequency", plasticFrequency);
        summary.put("shiftHours", shiftLength.toHours());
        summary.put("membershipMonths", membershipAge.toTotalMonths());
        return summary;
    }

    public int runMultithreadingDemo() throws InterruptedException, ExecutionException {
        AtomicInteger processedCount = new AtomicInteger(0);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

        try {
            // Runnable via Thread
            Thread workerThread = new Thread(() -> {
                if (running) {
                    processedCount.incrementAndGet();
                }
            }, "demo-worker-thread");
            workerThread.start();
            workerThread.join();

            // Callable via ExecutorService
            Callable<Integer> batchTask = () -> processedCount.addAndGet(5);
            Future<Integer> future = executor.submit(batchTask);

            // ScheduledExecutorService one-shot task
            ScheduledFuture<Integer> scheduled = scheduler.schedule(
                    processedCount::incrementAndGet, 10, TimeUnit.MILLISECONDS);

            future.get();
            return scheduled.get();
        } finally {
            running = false;
            executor.shutdown();
            scheduler.shutdown();
        }
    }

    /**
     * Demonstrates deadlock prevention via consistent lock ordering (lower ID first).
     */
    public void safeOrderedLockTransfer(Object lockA, int idA, Object lockB, int idB, Runnable action) {
        Object first = idA <= idB ? lockA : lockB;
        Object second = idA <= idB ? lockB : lockA;
        synchronized (first) {
            synchronized (second) {
                action.run();
            }
        }
    }
}
