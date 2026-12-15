package com.circulink.exception;

/**
 * Checked exception demonstrating Java checked-exception handling and propagation
 * during CSV file export operations.
 */
public class ReportExportException extends Exception {

    public ReportExportException(String message, Throwable cause) {
        super(message, cause);
    }

    public ReportExportException(String message) {
        super(message);
    }
}
