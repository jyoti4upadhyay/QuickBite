package com.quickbite.auth.service;

import com.quickbite.auth.dto.response.UserResponse;
import com.quickbite.auth.entity.User;
import org.mapstruct.*;

/**
 * MapStruct mapper – generates bytecode at compile time.
 * Zero reflection overhead at runtime.
 */
@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface UserMapper {

    /**
     * Full entity → response DTO projection (no passwordHash).
     */
    @Mapping(target = "id",           source = "id")
    @Mapping(target = "fullName",     source = "fullName")
    @Mapping(target = "email",        source = "email")
    @Mapping(target = "phone",        source = "phone")
    @Mapping(target = "role",         source = "role")
    @Mapping(target = "provider",     source = "provider")
    @Mapping(target = "profilePicUrl",source = "profilePicUrl")
    @Mapping(target = "isActive",     source = "isActive")
    @Mapping(target = "lastLoginAt",  source = "lastLoginAt")
    @Mapping(target = "createdAt",    source = "createdAt")
    @Mapping(target = "updatedAt",    source = "updatedAt")
    UserResponse toResponse(User user);

    /**
     * Partial update: applies only non-null fields from the source map.
     * Ignores id, email, role, provider (immutable after registration).
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id",            ignore = true)
    @Mapping(target = "email",         ignore = true)
    @Mapping(target = "role",          ignore = true)
    @Mapping(target = "provider",      ignore = true)
    @Mapping(target = "providerId",    ignore = true)
    @Mapping(target = "passwordHash",  ignore = true)
    @Mapping(target = "isActive",      ignore = true)
    @Mapping(target = "isLocked",      ignore = true)
    @Mapping(target = "failedLoginAttempts", ignore = true)
    @Mapping(target = "lockExpiresAt", ignore = true)
    @Mapping(target = "lastLoginAt",   ignore = true)
    @Mapping(target = "createdAt",     ignore = true)
    @Mapping(target = "updatedAt",     ignore = true)
    void updateUserFromSource(User source, @MappingTarget User target);
}