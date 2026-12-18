package com.roadresq.servicerequest.billing;

import com.roadresq.servicerequest.entity.RequestBill;
import com.roadresq.servicerequest.entity.RequestDetails;
import com.roadresq.servicerequest.entity.ServiceRequest;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * The one place that decides how a bill is worked out:
 *
 *   total = base price + visiting charge + labour charge
 *         + (per-km rate x distance the provider travelled) + extra charges
 *
 * The prices are the ones the customer saw when the request was made (the snapshot in
 * request_details), the distance is measured when the provider accepted, and only the
 * extra charges are entered by the provider.
 */
@Component
public class BillCalculator {

	public RequestBill calculate(ServiceRequest request, BigDecimal extraCharges, String notes) {
		RequestDetails details = request.getDetails();

		BigDecimal distanceKm = BigDecimal.valueOf(
				request.getProviderDistanceKm() == null ? 0.0 : request.getProviderDistanceKm())
				.setScale(2, RoundingMode.HALF_UP);
		BigDecimal distanceAmount = details.getPerKmCharge().multiply(distanceKm).setScale(2, RoundingMode.HALF_UP);
		BigDecimal extra = (extraCharges == null ? BigDecimal.ZERO : extraCharges).setScale(2, RoundingMode.HALF_UP);

		BigDecimal total = details.getBasePrice()
				.add(details.getVisitingCharge())
				.add(details.getLabourCharge())
				.add(distanceAmount)
				.add(extra)
				.setScale(2, RoundingMode.HALF_UP);

		RequestBill bill = new RequestBill();
		bill.setRequestId(request.getId());
		bill.setBaseAmount(details.getBasePrice());
		bill.setVisitingAmount(details.getVisitingCharge());
		bill.setLabourAmount(details.getLabourCharge());
		bill.setDistanceKm(distanceKm);
		bill.setDistanceAmount(distanceAmount);
		bill.setExtraAmount(extra);
		bill.setNotes(notes);
		bill.setTotalAmount(total);
		return bill;
	}
}
