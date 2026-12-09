package com.example.sceneit.business.services.discovery;

public class DiscoveryQueueRetrievalException extends RuntimeException {
    public DiscoveryQueueRetrievalException(String message) {
        super(message);
    }
    public DiscoveryQueueRetrievalException(String message, Throwable cause) {
        super(message, cause);
    }
}
