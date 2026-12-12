package org.example.cratoflowbackend.helper;

import org.example.cratoflowbackend.dto.request.VendorFilterRequest;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class VendorFilterHelper {

    public Criteria buildCriteria(VendorFilterRequest filter) {

        Criteria criteria = new Criteria();

        applyFilter(criteria, "netTerm", filter.getNetTerm());

        applyFilter(criteria, "vendorType", filter.getVendorType());

        applyFilter(criteria, "paymentMode", filter.getPaymentMode());

        applyFilter(criteria, "vendorStatus", filter.getVendorStatus());

        return criteria;
    }

    private void applyFilter(
            Criteria criteria,
            String field,
            List<String> values
    ) {

        if (values != null && !values.isEmpty()) {

            criteria.and(field).in(values);
        }
    }
}
