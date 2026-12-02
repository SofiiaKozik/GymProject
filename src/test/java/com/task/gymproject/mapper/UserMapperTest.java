package com.task.gymproject.mapper;

import com.task.gymproject.dto.User;
import com.task.gymproject.entity.UserEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class UserMapperTest {

    private final UserMapper userMapper = Mappers.getMapper(UserMapper.class);

    @Test
    void toUser_shouldMapAllFields() {
        final var id = UUID.randomUUID();
        final var userEntity = new UserEntity();
        userEntity.setId(id);
        userEntity.setFirstName("John");
        userEntity.setLastName("Smith");
        userEntity.setUsername("john.smith");
        userEntity.setPassword("password123");
        userEntity.setIsActive(true);
        final var user = userMapper.toUser(userEntity);

        assertNotNull(user);
        assertEquals(id, user.getId());
        assertEquals("John", user.getFirstName());
        assertEquals("Smith", user.getLastName());
        assertEquals("john.smith", user.getUsername());
        assertEquals("password123", user.getPassword());
        assertTrue(user.getActive());
    }

    @Test
    void toUser_shouldMapInactiveUser() {
        final var userEntity = new UserEntity();
        userEntity.setIsActive(false);
        final var user = userMapper.toUser(userEntity);

        assertNotNull(user);
        assertFalse(user.getActive());
    }

    @Test
    void toUserEntity_shouldMapAllFieldsAndIgnoreId() {
        final var user = new User();
        user.setId(UUID.randomUUID());
        user.setFirstName("John");
        user.setLastName("Smith");
        user.setUsername("john.smith");
        user.setPassword("password123");
        user.setActive(true);
        final var userEntity = userMapper.toUserEntity(user);

        assertNotNull(userEntity);
        assertNull(userEntity.getId());
        assertEquals("John", userEntity.getFirstName());
        assertEquals("Smith", userEntity.getLastName());
        assertEquals("john.smith", userEntity.getUsername());
        assertEquals("password123", userEntity.getPassword());
        assertTrue(userEntity.getIsActive());
    }

    @Test
    void toUserEntity_shouldMapInactiveUser() {
        final var user = new User();
        user.setActive(false);
        final var userEntity = userMapper.toUserEntity(user);

        assertNotNull(userEntity);
        assertFalse(userEntity.getIsActive());
    }

    @Test
    void toUser_shouldReturnNullWhenSourceIsNull() {
        assertNull(userMapper.toUser(null));
    }

    @Test
    void toUserEntity_shouldReturnNullWhenSourceIsNull() {
        assertNull(userMapper.toUserEntity(null));
    }
}
