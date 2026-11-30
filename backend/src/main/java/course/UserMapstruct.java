package course;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapstruct {
    UserDto toDto(UserPo user);

    @Mapping(target = "username", source = "name")
    @Mapping(target = "name", source = "displayName")
    UserListItem toListItem(UserPo user);
}
