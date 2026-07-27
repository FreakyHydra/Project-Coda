package com.freakyhydra.coda.homes;

import com.freakyhydra.coda.api.CodaAPI;
import com.freakyhydra.coda.api.Home;
import com.freakyhydra.coda.api.HomeService;
import com.freakyhydra.coda.api.PermissionService;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class HomeServiceImpl implements HomeService {

    private final CodaHomesPlugin plugin;
    private final HomeManager homeManager;

    public HomeServiceImpl(CodaHomesPlugin plugin, HomeManager homeManager) {
        this.plugin = plugin;
        this.homeManager = homeManager;
    }

    @Override
    public List<Home> getHomes(UUID playerUuid) {
        return homeManager.getHomes(playerUuid);
    }

    @Override
    public Optional<Home> getHome(UUID playerUuid, String name) {
        return homeManager.getHome(playerUuid, name);
    }

    @Override
    public void setHome(UUID playerUuid, String name, String worldId, double x, double y, double z, float yaw, float pitch) {
        Home home = new Home(name, playerUuid, worldId, x, y, z, yaw, pitch);
        homeManager.setHome(playerUuid, name, home);
    }

    @Override
    public void deleteHome(UUID playerUuid, String name) {
        homeManager.deleteHome(playerUuid, name);
    }

    @Override
    public int getMaxHomes(UUID playerUuid) {
        Optional<PermissionService> permissionService = CodaAPI.getInstance().getServiceRegistry().getService(PermissionService.class);
        if (permissionService.isEmpty()) {
            return 1;
        }

        // Check for specific max homes permissions like coda.homes.max.5
        // This is a common pattern for home plugins.
        // We'll search for the highest number.
        int max = 1;
        List<String> permissions = permissionService.get().getEffectivePermissions(playerUuid);
        for (String perm : permissions) {
            if (perm.startsWith("coda.homes.max.")) {
                try {
                    int val = Integer.parseInt(perm.substring("coda.homes.max.".length()));
                    if (val > max) {
                        max = val;
                    }
                } catch (NumberFormatException ignored) {}
            }
        }

        if (permissionService.get().hasPermission(playerUuid, "coda.homes.unlimited")) {
            return Integer.MAX_VALUE;
        }

        return max;
    }
}
