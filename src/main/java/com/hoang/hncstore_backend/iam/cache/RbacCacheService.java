package com.hoang.hncstore_backend.iam.cache;

import com.hoang.hncstore_backend.core.cache.redis.RedisService;
import com.hoang.hncstore_backend.iam.repository.PermissionRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RbacCacheService {
    private static final String PREFIX = "rbac:user:";
    private static final Duration TTL = Duration.ofMinutes(30);

    RedisService redisService;
    PermissionRepository permissionRepository;
    private final ObjectMapper objectMapper;

    public Set<String> setUserPermissions(UUID userId) {
        String key = PREFIX + userId + ":permissions";
        Set<String> permissions = permissionRepository.findAllPermissionNamesByUserId(userId);
        redisService.set(key, objectMapper.writeValueAsString(permissions), TTL);
        return permissions;
    }

    public Set<String> getUserPermissions(UUID userId) {
        String key = PREFIX + userId + ":permissions";
        String cached = redisService.get(key);
        if (cached == null || cached.isBlank()) {
            return setUserPermissions(userId);
        }

        return objectMapper.readValue(cached, new TypeReference<Set<String>>() {
        });

    }

    public void evictUserPermissions(UUID userId) {
        String key = PREFIX + userId + ":permissions";
        redisService.delete(key);
    }
}
