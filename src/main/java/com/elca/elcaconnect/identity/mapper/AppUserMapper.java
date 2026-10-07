package com.elca.elcaconnect.identity.mapper;

import com.elca.elcaconnect.common.mapper.CentralMapperConfig;
import com.elca.elcaconnect.identity.dto.AppUserResponse;
import com.elca.elcaconnect.identity.dto.UpdateProfileRequest;
import com.elca.elcaconnect.identity.entity.AppUser;
import org.mapstruct.*;

@Mapper(config = CentralMapperConfig.class)
public interface AppUserMapper {
    AppUserResponse toResponse(AppUser appUser);

    @BeanMapping(ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(
            target = "firstName",
            source = "firstName",
            qualifiedByName = "trim"
    )
    @Mapping(
            target = "lastName",
            source = "lastName",
            qualifiedByName = "trim"
    )
    @Mapping(
            target = "phoneNumber",
            source = "phoneNumber",
            qualifiedByName = "trim"
    )
    void updateProfile(UpdateProfileRequest request, @MappingTarget AppUser appUser);

    @Named("trim")
    default String trim(String value) {
        return value == null ? null : value.trim();
    }
}
