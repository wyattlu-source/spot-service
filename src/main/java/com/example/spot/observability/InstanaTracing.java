package com.example.spot.observability;

import com.instana.sdk.annotation.Span;
import com.instana.sdk.support.SpanSupport;

public final class InstanaTracing {
    public static final String SPOTS_HTTP_SPAN = "spot-service-list-spots";
    public static final String SPOT_DETAIL_HTTP_SPAN = "spot-service-get-spot";
    public static final String SPOT_DB_LIST_SPAN = "spot-service-db-findAll";
    public static final String SPOT_DB_LOOKUP_SPAN = "spot-service-db-findById";

    private InstanaTracing() {
    }

    public static void httpEntry(String spanName, String method, String path, int statusCode) {
        annotate(Span.Type.ENTRY, spanName, "tags.http.method", method);
        annotate(Span.Type.ENTRY, spanName, "tags.http.url", "service://spot-service" + path);
        annotate(Span.Type.ENTRY, spanName, "tags.http.status_code", Integer.toString(statusCode));
        annotate(Span.Type.ENTRY, spanName, "tags.service", "spot-service");
        annotate(Span.Type.ENTRY, spanName, "tags.endpoint", method + " " + path);
    }

    public static void mongoExit(String spanName, String collection, String operation) {
        annotate(Span.Type.EXIT, spanName, "tags.db.type", "mongodb");
        annotate(Span.Type.EXIT, spanName, "tags.db.collection", collection);
        annotate(Span.Type.EXIT, spanName, "tags.db.operation", operation);
        annotate(Span.Type.EXIT, spanName, "tags.service", "spot-service");
    }

    public static void method(Span.Type spanType, String spanName, String className, String methodName) {
        annotate(spanType, spanName, "tags.java.class", className);
        annotate(spanType, spanName, "tags.java.method", methodName);
    }

    public static void entry(String spanName, String key, String value) {
        annotate(Span.Type.ENTRY, spanName, key, value);
    }

    public static void error(Span.Type spanType, String spanName, Throwable throwable) {
        annotate(spanType, spanName, "tags.error", "true");
        annotate(spanType, spanName, "tags.error.message", throwable.getMessage());
        annotate(spanType, spanName, "tags.error.type", throwable.getClass().getName());
    }

    private static void annotate(Span.Type spanType, String spanName, String key, String value) {
        SpanSupport.annotate(key, value == null ? "unknown" : value);
    }
}
