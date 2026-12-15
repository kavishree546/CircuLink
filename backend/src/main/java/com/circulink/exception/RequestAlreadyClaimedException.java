package com.circulink.exception;

import org.springframework.http.HttpStatus;

public class RequestAlreadyClaimedException extends AppException {

    public RequestAlreadyClaimedException(Long requestId) {
        super("Pickup request #" + requestId + " has already been claimed or is no longer PENDING.",
                HttpStatus.CONFLICT, "REQUEST_ALREADY_CLAIMED");
    }
}
