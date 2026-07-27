package com.freakyhydra.coda.core;

import com.freakyhydra.coda.api.CodaService;
import com.freakyhydra.coda.api.ServiceRegistry;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class ServiceRegistryImpl implements ServiceRegistry {

    private final Map<Class<? extends CodaService>, CodaService> services = new ConcurrentHashMap<>();

    @Override
    public <T extends CodaService> void register(Class<T> serviceClass, T service) {
        if (services.putIfAbsent(serviceClass, service) != null) {
            throw new IllegalStateException("Service already registered: " + serviceClass.getName());
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends CodaService> Optional<T> getService(Class<T> serviceClass) {
        return Optional.ofNullable((T) services.get(serviceClass));
    }

    @Override
    public String getServiceName() {
        return "ServiceRegistry";
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends CodaService> T requireService(Class<T> serviceClass) {
        T service = (T) services.get(serviceClass);
        if (service == null) {
            throw new IllegalStateException("Required service not found: " + serviceClass.getName());
        }
        return service;
    }

    @Override
    public boolean isRegistered(Class<? extends CodaService> serviceClass) {
        return services.containsKey(serviceClass);
    }
}
