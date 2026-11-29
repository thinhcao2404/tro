package com.qltro.property_service.mapper;

import com.qltro.property_service.dto.request.RoomRequest;
import com.qltro.property_service.entity.Room;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PropertyMapper {
    Room toRoom(RoomRequest request);
    void updateRoomFromRequest(
            RoomRequest request,
            @MappingTarget Room room
    );
}
