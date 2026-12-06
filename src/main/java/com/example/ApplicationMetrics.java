package com.example;

import java.util.concurrent.atomic.LongAdder;

public final class ApplicationMetrics {
    private static final LongAdder SUBMISSIONS_SUCCESS = new LongAdder();
    private static final LongAdder SUBMISSIONS_FAILED = new LongAdder();
    private static final LongAdder INVALID_INPUT = new LongAdder();
    private static final LongAdder REQUEST_DURATION_COUNT = new LongAdder();
    private static final LongAdder REQUEST_DURATION_NANOS = new LongAdder();

    private ApplicationMetrics() {
    }

    public static void recordInvalidInput() {
        INVALID_INPUT.increment();
    }

    public static void recordSubmissionSuccess(long durationNanos) {
        SUBMISSIONS_SUCCESS.increment();
        recordDuration(durationNanos);
    }

    public static void recordSubmissionFailure(long durationNanos) {
        SUBMISSIONS_FAILED.increment();
        recordDuration(durationNanos);
    }

    private static void recordDuration(long durationNanos) {
        REQUEST_DURATION_COUNT.increment();
        REQUEST_DURATION_NANOS.add(Math.max(0L, durationNanos));
    }

    public static String prometheusText() {
        StringBuilder metrics = new StringBuilder(512);
        metrics.append("# HELP app_form_submissions_total Form submission outcomes.\n")
                .append("# TYPE app_form_submissions_total counter\n")
                .append("app_form_submissions_total{outcome=\"success\"} ").append(SUBMISSIONS_SUCCESS.sum()).append('\n')
                .append("app_form_submissions_total{outcome=\"failure\"} ").append(SUBMISSIONS_FAILED.sum()).append('\n')
                .append("# HELP app_invalid_input_total Form submissions with missing or blank usernames.\n")
                .append("# TYPE app_invalid_input_total counter\n")
                .append("app_invalid_input_total ").append(INVALID_INPUT.sum()).append('\n')
                .append("# HELP app_request_duration_seconds Time spent forwarding form submissions.\n")
                .append("# TYPE app_request_duration_seconds summary\n")
                .append("app_request_duration_seconds_count ").append(REQUEST_DURATION_COUNT.sum()).append('\n')
                .append("app_request_duration_seconds_sum ")
                .append(REQUEST_DURATION_NANOS.sum() / 1_000_000_000.0).append('\n');
        return metrics.toString();
    }
}
