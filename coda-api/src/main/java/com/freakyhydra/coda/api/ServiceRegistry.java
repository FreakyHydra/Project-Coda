package com.freakyhydra.coda.api;

import java.util.Optional;

public interface ServiceRegistry extends CodaService {
    <T extends CodaService> void register(Class<T> serviceClass, T service);
    <T extends CodaService> Optional<T> getService(Class<T> serviceClass);
    <T extends CodaService> T requireService(Class<T> serviceClass);
    boolean isRegistered(Class<? extends CodaService> serviceClass);
}
