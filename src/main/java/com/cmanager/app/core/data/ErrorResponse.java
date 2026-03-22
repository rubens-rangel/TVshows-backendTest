package com.cmanager.app.core.data;

import java.time.LocalDateTime;

public class ErrorResponse {
    private final String message;
    private final String path;
    private final Integer status;
    private final String error;
    private final LocalDateTime timestamp;

    private ErrorResponse(Builder builder) {
        this.message = builder.message;
        this.path = builder.path;
        this.status = builder.status;
        this.error = builder.error;
        this.timestamp = LocalDateTime.now();
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getMessage() {
        return message;
    }

    public String getPath() {
        return path;
    }

    public Integer getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public static final class Builder {
        private String message;
        private String path;
        private Integer status;
        private String error;

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder path(String path) {
            this.path = path;
            return this;
        }

        public Builder status(Integer status) {
            this.status = status;
            return this;
        }

        public Builder error(String error) {
            this.error = error;
            return this;
        }

        public ErrorResponse build() {
            return new ErrorResponse(this);
        }
    }
}
