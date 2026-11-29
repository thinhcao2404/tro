package com.qltro.billing_service.mapper;

import com.qltro.billing_service.dto.request.UtilityConfigRequest;
import com.qltro.billing_service.entity.UtilityConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UtilityMapper {
    @Mapping(target = "id", ignore = true)
    void utilityUtilityConfig(UtilityConfigRequest request,
                              @MappingTarget UtilityConfig utilityConfig);
}
