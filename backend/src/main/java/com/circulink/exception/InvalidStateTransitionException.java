package com.circulink.exception;

import com.circulink.enums.RequestStatus;
import org.springframework.http.HttpStatus;

public class InvalidStateTransitionException extends AppException {

    public InvalidStateTransitionException(RequestStatus from, RequestStatus to) {
        super("Invalid pickup state transition from " + from + " to " + to,
                HttpStatus.BAD_REQUEST, "INVALID_STATE_TRANSITION");
    }

    public InvalidStateTransitionException(String message) {
        super(message, HttpStatus.BAD_REQUEST, "INVALID_STATE_TRANSITION");
    }
}
