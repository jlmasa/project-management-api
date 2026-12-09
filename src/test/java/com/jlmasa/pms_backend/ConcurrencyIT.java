package com.jlmasa.pms_backend;

import com.jlmasa.pms_backend.support.AbstractIntegrationTest;
import com.jlmasa.pms_backend.support.FixtureBuilder;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.concurrent.*;
import java.util.stream.IntStream;
import static org.assertj.core.api.Assertions.assertThat;

public class ConcurrencyIT extends AbstractIntegrationTest {

    private static final int THREAD_COUNT = 6;

    @Autowired
    FixtureBuilder fixtures;
    @Autowired com.jlmasa.pms_backend.messaging.service.MessageService messageService;
    @Autowired com.jlmasa.pms_backend.messaging.repository.MessageRepository messageRepository;
    @Autowired com.jlmasa.pms_backend.messaging.service.ConversationLifecycleService conversationLifecycleService;
    @Autowired com.jlmasa.pms_backend.messaging.repository.ConversationRepository conversationRepository;
    @Autowired com.jlmasa.pms_backend.assignment.service.AssignmentService assignmentService;

    private <T> List<T> runConcurrently(int count, Callable<T> action) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(count);
        CountDownLatch gate = new CountDownLatch(1);
        List<Future<T>> futures = IntStream.range(0, count).mapToObj(i -> pool.submit(() -> {
            gate.await();
            return action.call();
        })).toList();
        gate.countDown(); // the barrier — NEVER a Thread.sleep, per Step 13.5's rule
        List<T> results = new java.util.ArrayList<>();
        for (Future<T> f : futures) {
            try { results.add(f.get(5, TimeUnit.SECONDS)); } catch (Exception e) { results.add(null); }
        }
        pool.shutdown();
        return results;
    }
    @RepeatedTest(5)
    void concurrentSendAndTaskClose_noMessageStoredAfterClose() throws Exception {}

    @RepeatedTest(5)
    void concurrentReopenRequests_exactlyOneNewCycle() throws Exception {
        List<Boolean> outcomes = runConcurrently(THREAD_COUNT, () -> {
            try{
                conversationLifecycleService.startNextCycle(null, null, null,
                        java.util.Set.of());
                return true;
            }catch (RuntimeException ex){
                return false;
            }
        });
        long successCount = outcomes.stream().filter(Boolean::booleanValue).count();
        assertThat(successCount).isEqualTo(1);
    }
    @RepeatedTest(5)
    void concurrentReassignOfSameAssignment_oneWinsHistoryConsistent() throws Exception {

    }
    @RepeatedTest(5)
    void concurrentStopAndTaskCompletion_sessionEndedOnceWithOneEndReason() throws Exception {

    }


}
