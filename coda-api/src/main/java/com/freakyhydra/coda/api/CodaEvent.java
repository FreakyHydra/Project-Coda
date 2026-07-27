package com.freakyhydra.coda.api;

public interface CodaEvent {
    String getEventName();
    boolean isCancelled();
    void setCancelled(boolean cancelled);
}
