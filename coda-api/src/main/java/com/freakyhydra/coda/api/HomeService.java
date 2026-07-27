package com.freakyhydra.coda.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HomeService extends CodaService {
    @Override
    default String getServiceName() {
        return "HomeService";
    }

    List<Home> getHomes(UUID playerUuid);

    Optional<Home> getHome(UUID playerUuid, String name);

    void setHome(UUID playerUuid, String name, String worldId, double x, double y, double z, float yaw, float pitch);

    void deleteHome(UUID playerUuid, String name);

    int getMaxHomes(UUID playerUuid);
}
