package com.protectora.tinkuy.mappers;

import com.protectora.tinkuy.dto.FiltrosAnimalesAdminDto;
import com.protectora.tinkuy.models.FiltrosAnimalesAdmin;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AnimalesFiltrosAdminMapper {

    FiltrosAnimalesAdmin toModel(FiltrosAnimalesAdminDto filtrosDto);
}