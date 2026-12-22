package com.cropbridge.exception;

/** A rule was broken (bad quantity, offer gone, wrong state). The message is a message-bundle key. */
public class BusinessException extends RuntimeException {
    public BusinessException(String messageKey) {
        super(messageKey);
    }
}
