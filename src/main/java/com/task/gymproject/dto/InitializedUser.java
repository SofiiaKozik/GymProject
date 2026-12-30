package com.task.gymproject.dto;

import com.task.gymproject.entity.UserEntity;

public record InitializedUser(UserEntity userEntity, String rawPassword) {
}