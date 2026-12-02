package com.printerqueue.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public class PrintJob {

    /** Lifecycle status of a print job. */
    public enum Status {
        PENDING,    // waiting in the queue
        PRINTING,   // currently being processed (front of queue, being printed)
        COMPLETED,  // finished printing successfully, moved to history
        CANCELLED   // removed by the user before it was printed
    }

    public enum ColorMode {
        COLOR("Color"), BLACK_AND_WHITE("Black & White");

        private final String label;
        ColorMode(String label) { this.label = label; }

        @Override
        public String toString() { return label; }   // shown in the GUI dropdown
    }

    public enum DuplexMode {
        SINGLE_SIDED("Single-sided"), DOUBLE_SIDED("Double-sided");

        private final String label;
        DuplexMode(String label) { this.label = label; }

        @Override
        public String toString() { return label; }   // shown in the GUI dropdown
    }

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");

    private final String jobId;
    private final String documentName;
    private final int pages;
    private final int copies;
    private final ColorMode colorMode;
    private final DuplexMode duplexMode;
    private final LocalDateTime submissionTime;

    private Status status;
    private LocalDateTime completionTime;

    public PrintJob(String jobId, String documentName, int pages, int copies,
                     ColorMode colorMode, DuplexMode duplexMode) {
        this.jobId = jobId;
        this.documentName = documentName;
        this.pages = pages;
        this.copies = copies;
        this.colorMode = colorMode;
        this.duplexMode = duplexMode;
        this.submissionTime = LocalDateTime.now();
        this.status = Status.PENDING;
    }

    public String getJobId() {
        return jobId;
    }

    public String getDocumentName() {
        return documentName;
    }

    public int getPages() {
        return pages;
    }

    public int getCopies() {
        return copies;
    }

    public ColorMode getColorMode() {
        return colorMode;
    }

    public DuplexMode getDuplexMode() {
        return duplexMode;
    }

    public LocalDateTime getSubmissionTime() {
        return submissionTime;
    }

    /** Compact time (e.g. 27-Oct 14:05:09) used in narrow table columns. */
    public String getSubmissionTimeShort() {
        return submissionTime.format(DateTimeFormatter.ofPattern("dd-MMM HH:mm:ss"));
    }

    public String getSubmissionTimeFormatted() {
        return submissionTime.format(TIME_FORMAT);
    }

    public LocalDateTime getCompletionTime() {
        return completionTime;
    }

    public String getCompletionTimeFormatted() {
        return completionTime == null ? "-" : completionTime.format(TIME_FORMAT);
    }

    public void markCompleted() {
        this.status = Status.COMPLETED;
        this.completionTime = LocalDateTime.now();
    }

    public void markCancelled() {
        this.status = Status.CANCELLED;
        this.completionTime = LocalDateTime.now();
    }

    public void markPrinting() {
        this.status = Status.PRINTING;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    /** Total sheets this job will consume (pages * copies), used for display only. */
    public int getTotalSheets() {
        return pages * copies;
    }

    @Override
    public String toString() {
        return "[" + jobId + "] " + documentName + " (" + pages + "p x " + copies + "c)";
    }
}
