package com.qltro.billing_service.mapper;
import com.qltro.billing_service.dto.response.InvoiceDetailResponse;
import com.qltro.billing_service.entity.BillInvoice;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BillingMapper {
    InvoiceDetailResponse invoicetoInvoiceDetailResponse(BillInvoice invoice);
}
