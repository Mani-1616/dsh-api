package com.dsh.api.exception;

public class OrganisationException extends BadRequestException {
    
    public OrganisationException(String message) {
        super(message);
    }
    
    public OrganisationException(String message, Throwable cause) {
        super(message, cause);
    }
}
