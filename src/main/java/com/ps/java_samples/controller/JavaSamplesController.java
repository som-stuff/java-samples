package com.ps.java_samples.controller;

import com.ps.java_samples.integration.TaskApiAdapter;
import com.ps.java_samples.model.Task;
import io.micrometer.context.ContextSnapshotFactory;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.stream.IntStream;

/**
 * A Spring Boot REST controller demonstrating the power of Java Virtual Threads.
 *
 */
@RestController
@Slf4j
public class JavaSamplesController {
    private static final int NUM_TASKS = 10000;

    private final TaskApiAdapter taskApiAdapter;
    private final Counter requestCounter;


    public JavaSamplesController(TaskApiAdapter taskApiAdapter,
                                 MeterRegistry meterRegistry) {
        this.taskApiAdapter = taskApiAdapter;
        this.requestCounter = Counter.builder("task.requests.total")
                .description("Total number of task requests received")
                .tag("endpoint", "/tasks/{id}")
                .register(meterRegistry);
    }

    @GetMapping("/tasks/virtual")
    public String runVirtualThread(@RequestParam("numTasks") Integer count) throws Exception {
        requestCounter.increment();
        Instant start = Instant.now();

        // Create a virtual thread per task executor
        ThreadFactory factory = Thread.ofVirtual().name("vt-", 0).factory();

        try (var executor = Executors.newThreadPerTaskExecutor(factory)) {
            // Create 1000 lightweight concurrent tasks
            List<Future<String>> futures = IntStream.range(0, count)
                .mapToObj(i -> executor.submit(() -> {
                    Thread.sleep(50);
                    log.info("Task " + i + " completed on " + Thread.currentThread());
                    return "Task " + i + " completed on " + Thread.currentThread();
                }))
                .toList();

            // Wait for all tasks to complete
            for (Future<String> f : futures) {
                f.get();
            }
        }

        long duration = java.time.Duration.between(start, Instant.now()).toMillis();
        log.info("Executed {} virtual-thread tasks in {}", count, duration);
        return String.format("Executed %d virtual-thread tasks in %d", count, duration);
    }

    @GetMapping("/tasks/remote")
    public String runRemote(@RequestParam("numTasks") Integer count) throws Exception {
        requestCounter.increment();
        Instant start = Instant.now();
        int failureCount = 0;

        // Create a virtual thread per task executor
        ThreadFactory factory = Thread.ofVirtual().name("vt-", 0).factory();

        try (var executor = Executors.newThreadPerTaskExecutor(factory)) {
            var snapshot = ContextSnapshotFactory.builder().build().captureAll();
            // Create 1000 lightweight concurrent tasks
            List<Future<Task>> futures = IntStream.range(0, count)
                    .mapToObj(i -> executor.submit(snapshot.wrap(() ->
                            taskApiAdapter.getTask(i)
                    )))
                    .toList();

            for (Future<Task> f : futures) {
                try {
                    f.get(); // blocks until completion
                } catch (Exception ex) {
                    log.error("Task execution failed", ex);
                    ++failureCount;
                }
            }
        }

        long duration = java.time.Duration.between(start, Instant.now()).toMillis();
        log.info("Executed {} virtual-thread tasks in {} with {} failures", count, duration, failureCount);
        return String.format("Executed %d virtual-thread tasks in %d with %d failures", count, duration, failureCount);
    }

    @GetMapping("/tasks/regular")
    public String runRegularThread() throws Exception {
        Instant start = Instant.now();
        requestCounter.increment();
        // Create a fixed thread pool for regular threads
        try (var executor = Executors.newFixedThreadPool(NUM_TASKS/10)) {
            // Create 1000 concurrent tasks using regular threads
            List<Future<String>> futures = IntStream.range(0, NUM_TASKS)
                    .mapToObj(i -> executor.submit(() -> {
                        Thread.sleep(50);

                        return "Task " + i + " completed on " + Thread.currentThread();
                    }))
                    .toList();

            // Wait for all tasks to complete
            for (Future<String> f : futures) {
                f.get();
            }
        }

        long duration = java.time.Duration.between(start, Instant.now()).toMillis();
        log.info("Executed 1000 regular-thread tasks in {}", duration);
        return String.format("Executed 1000 regular-thread tasks in %d", duration);
    }
}