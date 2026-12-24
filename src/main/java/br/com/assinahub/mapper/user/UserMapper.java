package br.com.assinahub.mapper.user;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import br.com.assinahub.dto.user.UserResponse;
import br.com.assinahub.model.user.User;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    UserResponse toResponse(User user);
}
