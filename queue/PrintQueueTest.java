package com.printerqueue.queue;

import com.printerqueue.model.PrintJob;

import java.util.List;
import java.util.NoSuchElementException;


public class PrintQueueTest {

    private static int passCount = 0;
    private static int failCount = 0;

    public static void main(String[] args) {
        testEnqueueSingleJob();
        testEnqueueMultipleJobsPreservesFifoOrder();
        testPeekDoesNotRemove();
        testDequeueReturnsFrontInFifoOrder();
        testDequeueOnEmptyQueueThrows();
        testIsEmptyTransitions();
        testSizeTracksCorrectly();
        testRemoveJobFromMiddlePreservesOrder();
        testRemoveJobNotFoundReturnsFalse();
        testClearEmptiesQueue();
        testResizeBeyondInitialCapacity();
        testCircularWrapAround();

        System.out.println();
        System.out.println("============================================");
        System.out.println("RESULTS: " + passCount + " passed, " + failCount + " failed");
        System.out.println("============================================");
        if (failCount > 0) {
            System.exit(1);
        }
    }

    private static PrintJob job(String id, String name) {
        return new PrintJob(id, name, 2, 1, PrintJob.ColorMode.BLACK_AND_WHITE, PrintJob.DuplexMode.SINGLE_SIDED);
    }

    private static void check(String testName, boolean condition, String detail) {
        if (condition) {
            passCount++;
            System.out.println("[PASS] " + testName);
        } else {
            failCount++;
            System.out.println("[FAIL] " + testName + " -- " + detail);
        }
    }

    private static void testEnqueueSingleJob() {
        PrintQueue q = new PrintQueue();
        q.enqueue(job("JOB-1", "A.pdf"));
        check("testEnqueueSingleJob", q.size() == 1 && !q.isEmpty(),
                "expected size 1, got " + q.size());
    }

    private static void testEnqueueMultipleJobsPreservesFifoOrder() {
        PrintQueue q = new PrintQueue();
        q.enqueue(job("JOB-1", "Assignment.pdf"));
        q.enqueue(job("JOB-2", "Notes.docx"));
        q.enqueue(job("JOB-3", "Project_Report.pdf"));
        List<PrintJob> list = q.toList();
        boolean ok = list.size() == 3
                && list.get(0).getJobId().equals("JOB-1")
                && list.get(1).getJobId().equals("JOB-2")
                && list.get(2).getJobId().equals("JOB-3");
        check("testEnqueueMultipleJobsPreservesFifoOrder", ok, "order was " + list);
    }

    private static void testPeekDoesNotRemove() {
        PrintQueue q = new PrintQueue();
        q.enqueue(job("JOB-1", "A.pdf"));
        PrintJob peeked = q.peek();
        check("testPeekDoesNotRemove",
                peeked != null && peeked.getJobId().equals("JOB-1") && q.size() == 1,
                "peek should not change size; size=" + q.size());
    }

    private static void testDequeueReturnsFrontInFifoOrder() {
        PrintQueue q = new PrintQueue();
        q.enqueue(job("JOB-1", "Assignment.pdf"));
        q.enqueue(job("JOB-2", "Notes.docx"));
        q.enqueue(job("JOB-3", "Project_Report.pdf"));
        String first = q.dequeue().getJobId();
        String second = q.dequeue().getJobId();
        String third = q.dequeue().getJobId();
        boolean ok = first.equals("JOB-1") && second.equals("JOB-2") && third.equals("JOB-3") && q.isEmpty();
        check("testDequeueReturnsFrontInFifoOrder", ok, first + "," + second + "," + third);
    }

    private static void testDequeueOnEmptyQueueThrows() {
        PrintQueue q = new PrintQueue();
        boolean threw = false;
        try {
            q.dequeue();
        } catch (NoSuchElementException ex) {
            threw = true;
        }
        check("testDequeueOnEmptyQueueThrows", threw, "expected NoSuchElementException on underflow");
    }

    private static void testIsEmptyTransitions() {
        PrintQueue q = new PrintQueue();
        boolean emptyAtStart = q.isEmpty();
        q.enqueue(job("JOB-1", "A.pdf"));
        boolean notEmptyAfterEnqueue = !q.isEmpty();
        q.dequeue();
        boolean emptyAfterDequeue = q.isEmpty();
        check("testIsEmptyTransitions", emptyAtStart && notEmptyAfterEnqueue && emptyAfterDequeue,
                "emptyAtStart=" + emptyAtStart + " notEmptyAfterEnqueue=" + notEmptyAfterEnqueue
                        + " emptyAfterDequeue=" + emptyAfterDequeue);
    }

    private static void testSizeTracksCorrectly() {
        PrintQueue q = new PrintQueue();
        q.enqueue(job("JOB-1", "A.pdf"));
        q.enqueue(job("JOB-2", "B.pdf"));
        q.enqueue(job("JOB-3", "C.pdf"));
        boolean sizeAfterThree = q.size() == 3;
        q.dequeue();
        boolean sizeAfterOneDequeue = q.size() == 2;
        check("testSizeTracksCorrectly", sizeAfterThree && sizeAfterOneDequeue,
                "size()=" + q.size());
    }

    private static void testRemoveJobFromMiddlePreservesOrder() {
        PrintQueue q = new PrintQueue();
        q.enqueue(job("JOB-1", "A.pdf"));
        q.enqueue(job("JOB-2", "B.pdf"));
        q.enqueue(job("JOB-3", "C.pdf"));
        boolean removed = q.removeJob("JOB-2");
        List<PrintJob> list = q.toList();
        boolean ok = removed && list.size() == 2
                && list.get(0).getJobId().equals("JOB-1")
                && list.get(1).getJobId().equals("JOB-3");
        check("testRemoveJobFromMiddlePreservesOrder", ok, "list=" + list);
    }

    private static void testRemoveJobNotFoundReturnsFalse() {
        PrintQueue q = new PrintQueue();
        q.enqueue(job("JOB-1", "A.pdf"));
        boolean removed = q.removeJob("JOB-999");
        check("testRemoveJobNotFoundReturnsFalse", !removed && q.size() == 1,
                "removeJob should return false for an id that does not exist");
    }

    private static void testClearEmptiesQueue() {
        PrintQueue q = new PrintQueue();
        q.enqueue(job("JOB-1", "A.pdf"));
        q.enqueue(job("JOB-2", "B.pdf"));
        q.clear();
        check("testClearEmptiesQueue", q.isEmpty() && q.size() == 0, "size after clear=" + q.size());
    }

    private static void testResizeBeyondInitialCapacity() {
        PrintQueue q = new PrintQueue(2); // small starting capacity to force a resize
        for (int i = 1; i <= 10; i++) {
            q.enqueue(job("JOB-" + i, "Doc" + i + ".pdf"));
        }
        List<PrintJob> list = q.toList();
        boolean orderOk = true;
        for (int i = 0; i < 10; i++) {
            if (!list.get(i).getJobId().equals("JOB-" + (i + 1))) {
                orderOk = false;
                break;
            }
        }
        check("testResizeBeyondInitialCapacity", q.size() == 10 && orderOk,
                "size=" + q.size() + " list=" + list);
    }

    private static void testCircularWrapAround() {
        // Force the internal front/rear indices to wrap around the array
        // by repeatedly enqueuing and dequeuing on a small fixed-size queue.
        PrintQueue q = new PrintQueue(4);
        q.enqueue(job("JOB-1", "A"));
        q.enqueue(job("JOB-2", "B"));
        q.dequeue(); // front advances past index 0
        q.dequeue(); // front advances past index 1
        q.enqueue(job("JOB-3", "C")); // rear should wrap to index 0
        q.enqueue(job("JOB-4", "D")); // rear should wrap to index 1
        List<PrintJob> list = q.toList();
        boolean ok = list.size() == 2
                && list.get(0).getJobId().equals("JOB-3")
                && list.get(1).getJobId().equals("JOB-4");
        check("testCircularWrapAround", ok, "list=" + list);
    }
}
