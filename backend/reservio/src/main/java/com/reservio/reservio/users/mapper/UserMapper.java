package com.reservio.reservio.users.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.reservio.reservio.auth.dto.LoginRequest;
import com.reservio.reservio.auth.dto.RegisterRequest;
import com.reservio.reservio.users.dto.UserCreate;
import com.reservio.reservio.users.dto.UserGet;
import com.reservio.reservio.users.dto.UserUpdate;
import com.reservio.reservio.users.entity.User;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    @Mapping(target = "role", source = "role")
    UserGet toDto(User user);

    User toEntity(RegisterRequest dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", constant = "USER")
    User toEntityCreate(UserCreate dto);

    LoginRequest toGetUser(User dto);

    UserUpdate toUpdateUser(User dto);
}
