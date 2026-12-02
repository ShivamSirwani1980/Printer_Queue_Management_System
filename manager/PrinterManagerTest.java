package com.printerqueue.manager;

import com.printerqueue.model.PrintJob;

import java.util.List;


public class PrinterManagerTest {

    private static int pass = 0, fail = 0;

    private static void check(String name, boolean ok, String detail) {
        if (ok) { pass++; System.out.println("[PASS] " + name); }
        else    { fail++; System.out.println("[FAIL] " + name + " -- " + detail); }
    }

    private static boolean rejects(PrinterManager m, String name, int pages, int copies) {
        int before = m.getPendingQueue().size();
        try {
            m.submitJob(name, pages, copies, PrintJob.ColorMode.COLOR, PrintJob.DuplexMode.SINGLE_SIDED);
            return false;
        } catch (IllegalArgumentException ex) {
            return m.getPendingQueue().size() == before; // nothing was added
        }
    }

    public static void main(String[] args) {
        PrinterManager m = new PrinterManager();

        check("blank document name rejected", rejects(m, "   ", 1, 1), "blank name was accepted");
        check("zero pages rejected", rejects(m, "A.pdf", 0, 1), "0 pages accepted");
        check("negative copies rejected", rejects(m, "A.pdf", 1, -3), "-3 copies accepted");

        PrintJob a = m.submitJob("Assignment.pdf", 2, 1, PrintJob.ColorMode.BLACK_AND_WHITE, PrintJob.DuplexMode.SINGLE_SIDED);
        PrintJob b = m.submitJob("Notes.docx", 3, 2, PrintJob.ColorMode.COLOR, PrintJob.DuplexMode.DOUBLE_SIDED);
        PrintJob c = m.submitJob("Notes.docx", 1, 1, PrintJob.ColorMode.COLOR, PrintJob.DuplexMode.SINGLE_SIDED); // duplicate name
        check("job ids are unique (even for duplicate names)",
                !a.getJobId().equals(b.getJobId()) && !b.getJobId().equals(c.getJobId()) && !a.getJobId().equals(c.getJobId()),
                a.getJobId() + "," + b.getJobId() + "," + c.getJobId());
        check("jobs added at rear in submission order",
                m.getPendingQueue().toList().get(0) == a && m.getPendingQueue().toList().get(2) == c, "order wrong");
        check("next job to print (peek) is the oldest", m.peekNext() == a && m.getPendingQueue().size() == 3, "peek changed queue");

        m.processNextJob();
        List<PrintJob> h = m.getHistory();
        check("processing takes the FRONT job first (FIFO)",
                h.size() == 1 && h.get(0) == a && a.getStatus() == PrintJob.Status.COMPLETED && m.getPendingQueue().size() == 2,
                "history=" + h);

        PrintJob job = m.getPendingQueue().toList().get(1); // cancel the REAR job (c)
        boolean removed = m.getPendingQueue().removeJob(job.getJobId());
        m.recordCancellation(job);
        check("cancelled job leaves queue, order of rest kept, recorded as CANCELLED",
                removed && m.getPendingQueue().size() == 1 && m.getPendingQueue().peek() == b
                        && job.getStatus() == PrintJob.Status.CANCELLED && m.getHistory().get(0) == job,
                "state wrong");

        m.processNextJob();
        check("queue returns to valid empty state", m.getPendingQueue().isEmpty() && m.peekNext() == null, "not empty");
        m.processNextJob(); // empty -> must not throw
        check("processing an empty queue is handled safely (no crash)", m.getHistory().size() == 3, "history=" + m.getHistory().size());

        m.clearHistory();
        check("clear history empties history only", m.getHistory().isEmpty(), "history not empty");

        System.out.println();
        System.out.println("RESULTS: " + pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
        System.exit(0);
    }
}
