package com.roadresq.servicerequest.mapper;

import com.roadresq.servicerequest.dto.BillResponseDto;
import com.roadresq.servicerequest.entity.RequestBill;
import com.roadresq.servicerequest.entity.RequestDetails;
import org.springframework.stereotype.Component;

@Component
public class BillMapper {

	public BillResponseDto toBillDto(RequestBill bill, RequestDetails details) {
		return BillResponseDto.builder()
				.requestId(bill.getRequestId())
				.serviceName(details.getServiceName())
				.baseAmount(bill.getBaseAmount())
				.visitingAmount(bill.getVisitingAmount())
				.labourAmount(bill.getLabourAmount())
				.distanceKm(bill.getDistanceKm())
				.perKmRate(details.getPerKmCharge())
				.distanceAmount(bill.getDistanceAmount())
				.extraAmount(bill.getExtraAmount())
				.notes(bill.getNotes())
				.totalAmount(bill.getTotalAmount())
				.paymentStatus(bill.getPaymentStatus().name())
				.createdAt(bill.getCreatedAt())
				.paidAt(bill.getPaidAt())
				.build();
	}
}
