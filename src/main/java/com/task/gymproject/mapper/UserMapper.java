package com.task.gymproject.mapper;

import com.task.gymproject.dto.User;
import com.task.gymproject.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "active", source = "isActive")
    User toUser(final UserEntity userEntity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "isActive", source = "active")
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "failedLoginAttempts", ignore = true)
    @Mapping(target = "lockedUntil", ignore = true)
    UserEntity toUserEntity(final User user);
}
