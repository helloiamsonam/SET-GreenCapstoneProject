package com.setgreen.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Envelope used by every endpoint: {"httpStatusCode": 202, "message": "...", "result": ...}.
 *
 * @param <T> type of the result
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResponseBody<T> {
    private int httpStatusCode;
    private String message;
    private T result;
}
