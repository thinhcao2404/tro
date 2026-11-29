package com.qltro.identity_service.mapper;

import com.qltro.identity_service.dto.request.CreateTenantAccountRequest;
import com.qltro.identity_service.dto.response.AuthResponse;
import com.qltro.identity_service.entity.SysAccount;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface IdentifyMapper {
    SysAccount toSysAccount(CreateTenantAccountRequest request);
    @Mapping(source = "id",target = "accountId")
    AuthResponse toAuthResponse(SysAccount sysAccount);
}
