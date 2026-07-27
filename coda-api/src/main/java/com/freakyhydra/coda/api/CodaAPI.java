package com.freakyhydra.coda.api;

public final class CodaAPI {
    private static CodaAPI instance;
    private final ServiceRegistry serviceRegistry;
    private final ApiVersion apiVersion;

    private CodaAPI(ServiceRegistry serviceRegistry) {
        this.serviceRegistry = serviceRegistry;
        this.apiVersion = ApiVersion.CURRENT;
    }

    public static synchronized void initialize(ServiceRegistry registry) {
        if (instance != null) {
            throw new IllegalStateException("CodaAPI is already initialized");
        }
        instance = new CodaAPI(registry);
    }

    public static CodaAPI getInstance() {
        if (instance == null) {
            throw new IllegalStateException("CodaAPI has not been initialized");
        }
        return instance;
    }

    public ServiceRegistry getServiceRegistry() {
        return serviceRegistry;
    }

    public ApiVersion getApiVersion() {
        return apiVersion;
    }
}
