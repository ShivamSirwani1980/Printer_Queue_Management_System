package com.printerqueue.queue;

import com.printerqueue.model.PrintJob;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;


public class PrintQueue {

    /** Default starting capacity of the internal circular array. */
    private static final int DEFAULT_CAPACITY = 8;

    private PrintJob[] jobs;   // the underlying circular array
    private int front;         // index of the front (first) element
    private int rear;          // index of the next FREE slot (where the next enqueue will go)
    private int currentSize;   // number of elements currently stored

    public PrintQueue() {
        this(DEFAULT_CAPACITY);
    }

    public PrintQueue(int initialCapacity) {
        if (initialCapacity < 1) {
            initialCapacity = DEFAULT_CAPACITY;
        }
        this.jobs = new PrintJob[initialCapacity];
        this.front = 0;
        this.rear = 0;
        this.currentSize = 0;
    }

    /**
     * ENQUEUE -- adds a job at the REAR of the queue.
     * Algorithm:
     *   1. If the array is full, resize (double) it first.
     *   2. Place the job at the 'rear' index.
     *   3. Advance 'rear' circularly ( (rear + 1) % capacity ).
     *   4. Increase currentSize.
     * Time Complexity: O(1) amortized.
     */
    public void enqueue(PrintJob job) {
        if (job == null) {
            throw new IllegalArgumentException("Cannot enqueue a null print job.");
        }
        if (isFull()) {
            resize(jobs.length * 2);
        }
        jobs[rear] = job;
        rear = (rear + 1) % jobs.length;
        currentSize++;
    }

    /**
     * DEQUEUE -- removes and returns the job at the FRONT of the queue.
     * Algorithm:
     *   1. If the queue is empty -> queue UNDERFLOW. Throw an exception
     *      (the GUI layer catches this and shows a friendly message
     *      instead of crashing).
     *   2. Otherwise, read the job at 'front'.
     *   3. Clear that slot (avoid memory leak / stale reference).
     *   4. Advance 'front' circularly.
     *   5. Decrease currentSize.
     * Time Complexity: O(1)
     */
    public PrintJob dequeue() {
        if (isEmpty()) {
            throw new NoSuchElementException("Queue underflow: no pending print jobs to process.");
        }
        PrintJob job = jobs[front];
        jobs[front] = null; // avoid holding a stale reference
        front = (front + 1) % jobs.length;
        currentSize--;
        return job;
    }

    /**
     * PEEK -- returns the job at the FRONT WITHOUT removing it.
     * Time Complexity: O(1)
     */
    public PrintJob peek() {
        if (isEmpty()) {
            return null;
        }
        return jobs[front];
    }

    /**
     * ISEMPTY -- true if there are no pending jobs.
     * Time Complexity: O(1)
     */
    public boolean isEmpty() {
        return currentSize == 0;
    }

    /** True if the internal array has no free slot left (triggers a resize on enqueue). */
    private boolean isFull() {
        return currentSize == jobs.length;
    }

    /**
     * SIZE -- number of jobs currently pending in the queue.
     * Time Complexity: O(1)
     */
    public int size() {
        return currentSize;
    }

    /** Capacity of the underlying array (for educational display, not the job count). */
    public int capacity() {
        return jobs.length;
    }

    /**
     * CLEAR -- removes every pending job from the queue.
     * Time Complexity: O(n) (we null out references so memory can be reclaimed)
     */
    public void clear() {
        for (int i = 0; i < jobs.length; i++) {
            jobs[i] = null;
        }
        front = 0;
        rear = 0;
        currentSize = 0;
    }

    /**
     * REMOVE JOB -- removes a single pending job identified by its jobId,
     * while preserving the relative FIFO order of all remaining jobs.
     *
     * A plain circular array queue does not normally support removal from
     * the middle (that is what makes it O(1) for enqueue/dequeue in the
     * first place). To support job cancellation -- a real requirement of
     * a printer queue manager -- we rebuild the queue in front-to-rear
     * order, skipping the cancelled job. This is an explicit, documented
     * O(n) operation, separate from the O(1) core queue operations.
     *
     * Time Complexity: O(n)
     *
     * @return true if a job with the given id was found and removed.
     */
    public boolean removeJob(String jobId) {
        if (jobId == null || isEmpty()) {
            return false;
        }
        List<PrintJob> remaining = new ArrayList<>(currentSize);
        boolean removed = false;
        int count = currentSize;
        int index = front;
        for (int i = 0; i < count; i++) {
            PrintJob job = jobs[index];
            if (!removed && job.getJobId().equals(jobId)) {
                removed = true; // skip this one -- effectively removes it
            } else {
                remaining.add(job);
            }
            index = (index + 1) % jobs.length;
        }
        if (removed) {
            rebuildFrom(remaining);
        }
        return removed;
    }

    /** Rebuilds the internal circular array from an ordered list (front-to-rear). */
    private void rebuildFrom(List<PrintJob> orderedJobs) {
        int newCapacity = Math.max(DEFAULT_CAPACITY, orderedJobs.size());
        jobs = new PrintJob[newCapacity];
        front = 0;
        currentSize = 0;
        for (PrintJob job : orderedJobs) {
            jobs[currentSize] = job;
            currentSize++;
        }
        rear = currentSize % jobs.length;
    }

    /** Grows the internal array to newCapacity, preserving front-to-rear order. */
    private void resize(int newCapacity) {
        PrintJob[] newArray = new PrintJob[newCapacity];
        for (int i = 0; i < currentSize; i++) {
            newArray[i] = jobs[(front + i) % jobs.length];
        }
        jobs = newArray;
        front = 0;
        rear = currentSize;
    }

    /**
     * Returns an ordered (front-to-rear) snapshot of all pending jobs, for
     * display in the GUI (table / visualization). This does NOT remove
     * anything from the queue -- it is a read-only view, equivalent to
     * calling peek() repeatedly without dequeuing.
     * Time Complexity: O(n)
     */
    public List<PrintJob> toList() {
        List<PrintJob> list = new ArrayList<>(currentSize);
        int index = front;
        for (int i = 0; i < currentSize; i++) {
            list.add(jobs[index]);
            index = (index + 1) % jobs.length;
        }
        return list;
    }

    /**
     * Searches the pending queue for a job whose id or document name
     * contains the given text (case-insensitive). Read-only.
     * Time Complexity: O(n)
     */
    public List<PrintJob> search(String text) {
        List<PrintJob> results = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) {
            return toList();
        }
        String needle = text.trim().toLowerCase();
        for (PrintJob job : toList()) {
            if (job.getJobId().toLowerCase().contains(needle)
                    || job.getDocumentName().toLowerCase().contains(needle)) {
                results.add(job);
            }
        }
        return results;
    }
}
