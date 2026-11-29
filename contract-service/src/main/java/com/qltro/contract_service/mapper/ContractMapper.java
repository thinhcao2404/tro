package com.qltro.contract_service.mapper;

import com.qltro.contract_service.dto.request.ContractCreateRequest;
import com.qltro.contract_service.dto.response.ContractResponse;
import com.qltro.contract_service.entity.ContractAgreement;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ContractMapper {
    ContractResponse contractToContractResponse(ContractAgreement contract);
    ContractAgreement contractToContractAgreement(ContractCreateRequest contract);
    List<ContractResponse> contractListToContractResponseList(List<ContractAgreement> contracts);
}
