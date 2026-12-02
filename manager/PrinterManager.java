package com.printerqueue.manager;

import com.printerqueue.model.PrintJob;
import com.printerqueue.queue.PrintQueue;

import javax.swing.Timer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicInteger;


public class PrinterManager {

    public enum PrinterStatus {
        IDLE, PRINTING, PAUSED
    }

    /** Simulated milliseconds of "printing time" per page. Kept small so demos are quick. */
    private static final int MS_PER_PAGE = 120;
    /** Minimum simulated duration for any job, so even 1-page jobs are visible on screen. */
    private static final int MIN_DURATION_MS = 900;
    /** How often the progress bar / timer tick fires. */
    private static final int TICK_MS = 100;

    private final PrintQueue pendingQueue = new PrintQueue();
    private final List<PrintJob> history = new ArrayList<>();
    private final AtomicInteger jobCounter = new AtomicInteger(1);

    private PrinterStatus status = PrinterStatus.IDLE;
    private PrintJob currentlyPrinting;
    private Timer printTimer;          // the single Swing timer driving the simulation
    private int elapsedMs;
    private int totalDurationMs;
    private int totalSheetsForCurrentJob;  // pages * copies for the job currently printing
    private int currentSheetNumber;        // which sheet is being printed right now (1-based)

    private PrinterListener listener;

    public void setListener(PrinterListener listener) {
        this.listener = listener;
    }

    public PrintQueue getPendingQueue() {
        return pendingQueue;
    }

    public List<PrintJob> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public PrinterStatus getStatus() {
        return status;
    }

    public PrintJob getCurrentlyPrinting() {
        return currentlyPrinting;
    }

    /** Generates a unique, human-readable job id such as "JOB-0001". */
    public String generateJobId() {
        return String.format("JOB-%04d", jobCounter.getAndIncrement());
    }

    // ---------------------------------------------------------------
    // Submitting jobs (calls PrintQueue.enqueue -- rear insertion)
    // ---------------------------------------------------------------

    public PrintJob submitJob(String documentName, int pages, int copies,
                               PrintJob.ColorMode colorMode, PrintJob.DuplexMode duplexMode) {
        if (documentName == null || documentName.trim().isEmpty()) {
            throw new IllegalArgumentException("Document name cannot be blank.");
        }
        if (pages <= 0) {
            throw new IllegalArgumentException("Number of pages must be greater than zero.");
        }
        if (copies <= 0) {
            throw new IllegalArgumentException("Number of copies must be greater than zero.");
        }
        PrintJob job = new PrintJob(generateJobId(), documentName.trim(), pages, copies, colorMode, duplexMode);
        pendingQueue.enqueue(job); // <-- core Queue operation: insert at REAR
        fireQueueChanged();
        return job;
    }

    // ---------------------------------------------------------------
    // Cancelling / clearing
    // ---------------------------------------------------------------

    public boolean cancelJob(String jobId) {
        boolean removed = pendingQueue.removeJob(jobId);
        if (removed) {
            fireQueueChanged();
        }
        return removed;
    }

    /** Records an already-removed job as CANCELLED in the history table. */
    public void recordCancellation(PrintJob job) {
        job.markCancelled();
        history.add(0, job);
        fireHistoryChanged();
    }

    public void clearPendingQueue() {
        pendingQueue.clear();
        fireQueueChanged();
    }

    public void clearHistory() {
        history.clear();
        fireHistoryChanged();
    }

    // ---------------------------------------------------------------
    // Printer simulation controls
    // ---------------------------------------------------------------

    /** Starts printing the job at the FRONT of the queue (peek, not dequeue yet). */
    public void startPrinting() {
        if (status == PrinterStatus.PRINTING) {
            return; // already running -- never start a second timer
        }
        if (pendingQueue.isEmpty() && currentlyPrinting == null) {
            fireMessage("The queue is empty. Nothing to print.");
            return;
        }
        if (currentlyPrinting == null) {
            // Take the next job off the FRONT of the queue (FIFO)
            currentlyPrinting = pendingQueue.dequeue();
            currentlyPrinting.markPrinting();
            elapsedMs = 0;
            totalSheetsForCurrentJob = currentlyPrinting.getTotalSheets();
            totalDurationMs = Math.max(MIN_DURATION_MS, totalSheetsForCurrentJob * MS_PER_PAGE);
            currentSheetNumber = totalSheetsForCurrentJob > 0 ? 1 : 0;
        }
        status = PrinterStatus.PRINTING;
        fireStatusChanged();
        runTimer();
    }

    public void pausePrinting() {
        if (status != PrinterStatus.PRINTING) {
            return;
        }
        status = PrinterStatus.PAUSED;
        if (printTimer != null) {
            printTimer.stop();
        }
        fireStatusChanged();
    }

    public void resumePrinting() {
        if (status != PrinterStatus.PAUSED || currentlyPrinting == null) {
            return;
        }
        status = PrinterStatus.PRINTING;
        fireStatusChanged();
        runTimer();
    }

    /** Immediately finishes whatever is printing (or starts+finishes the next job) and moves to history. */
    public void processNextJob() {
        if (currentlyPrinting == null) {
            if (pendingQueue.isEmpty()) {
                fireMessage("The queue is empty. Nothing to process.");
                return;
            }
            currentlyPrinting = pendingQueue.dequeue();
        }
        if (printTimer != null) {
            printTimer.stop();
        }
        completeCurrentJob();
    }

    /** Stops any simulation, clears the "currently printing" job, and returns the printer to IDLE. */
    public void resetPrinter() {
        if (printTimer != null) {
            printTimer.stop();
        }
        if (currentlyPrinting != null) {
            // Put the interrupted job back into history as cancelled, it does
            // not silently disappear.
            currentlyPrinting.markCancelled();
            history.add(0, currentlyPrinting);
            currentlyPrinting = null;
            fireHistoryChanged();
        }
        status = PrinterStatus.IDLE;
        elapsedMs = 0;
        totalDurationMs = 0;
        totalSheetsForCurrentJob = 0;
        currentSheetNumber = 0;
        fireStatusChanged();
    }

    /** 0..100 progress of the job currently printing, or 0 if idle. */
    public int getProgressPercent() {
        if (totalDurationMs <= 0) {
            return 0;
        }
        return Math.min(100, (int) ((elapsedMs * 100L) / totalDurationMs));
    }

    /** Which sheet (1-based) is being printed right now, or 0 if nothing is printing. */
    public int getCurrentSheetNumber() {
        return currentSheetNumber;
    }

    /** Total sheets (pages x copies) the job currently printing will produce, or 0 if idle. */
    public int getTotalSheetsForCurrentJob() {
        return totalSheetsForCurrentJob;
    }

    private void runTimer() {
        if (printTimer != null) {
            printTimer.stop();
        }
        printTimer = new Timer(TICK_MS, e -> {
            elapsedMs += TICK_MS;
            if (totalSheetsForCurrentJob > 0) {
                // Work out which sheet we're on from the elapsed fraction of total time,
                // e.g. 45% through a 10-sheet job means we're on sheet 5.
                int sheet = (int) Math.ceil((elapsedMs / (double) totalDurationMs) * totalSheetsForCurrentJob);
                currentSheetNumber = Math.min(totalSheetsForCurrentJob, Math.max(1, sheet));
            }
            fireProgress();
            if (elapsedMs >= totalDurationMs) {
                printTimer.stop();
                completeCurrentJob();
            }
        });
        printTimer.setRepeats(true);
        printTimer.start();
    }

    private void completeCurrentJob() {
        if (currentlyPrinting == null) {
            return;
        }
        currentlyPrinting.markCompleted();
        history.add(0, currentlyPrinting); // most recent first
        currentlyPrinting = null;
        elapsedMs = 0;
        totalDurationMs = 0;
        totalSheetsForCurrentJob = 0;
        currentSheetNumber = 0;
        status = PrinterStatus.IDLE;
        fireHistoryChanged();
        fireStatusChanged();
    }

    // ---------------------------------------------------------------
    // Listener plumbing
    // ---------------------------------------------------------------

    private void fireQueueChanged() {
        if (listener != null) listener.onQueueChanged();
    }

    private void fireHistoryChanged() {
        if (listener != null) listener.onHistoryChanged();
    }

    private void fireStatusChanged() {
        if (listener != null) listener.onStatusChanged();
    }

    private void fireProgress() {
        if (listener != null) listener.onProgress(getProgressPercent());
    }

    private void fireMessage(String message) {
        if (listener != null) listener.onMessage(message);
    }

    /** Callback interface so the GUI can react to manager events without polling. */
    public interface PrinterListener {
        void onQueueChanged();
        void onHistoryChanged();
        void onStatusChanged();
        void onProgress(int percent);
        void onMessage(String message);
    }

    /** Thrown-safe peek helper used by the GUI to show "Next job" without side effects. */
    public PrintJob peekNext() {
        try {
            return pendingQueue.peek();
        } catch (NoSuchElementException ex) {
            return null;
        }
    }
}
