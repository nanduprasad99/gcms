package com.nandu.gcms.service.impl;

import com.nandu.gcms.dto.response.DashboardResponse;
import com.nandu.gcms.enums.BookingStatus;
import com.nandu.gcms.enums.CylinderStatus;
import com.nandu.gcms.enums.ReturnStatus;
import com.nandu.gcms.repository.BookingRepository;
import com.nandu.gcms.repository.CustomerRepository;
import com.nandu.gcms.repository.CylinderRepository;
import com.nandu.gcms.repository.CylinderReturnRepository;
import com.nandu.gcms.service.DashboardService;
import org.springframework.stereotype.Service;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final CustomerRepository customerRepository;
    private final CylinderRepository cylinderRepository;
    private final BookingRepository bookingRepository;
    private final CylinderReturnRepository cylinderReturnRepository;

    public DashboardServiceImpl(
            CustomerRepository customerRepository,
            CylinderRepository cylinderRepository,
            BookingRepository bookingRepository,
            CylinderReturnRepository cylinderReturnRepository) {

        this.customerRepository = customerRepository;
        this.cylinderRepository = cylinderRepository;
        this.bookingRepository = bookingRepository;
        this.cylinderReturnRepository = cylinderReturnRepository;
    }

    @Override
    public DashboardResponse getDashboard() {

        DashboardResponse response = new DashboardResponse();

        // Customers
        response.setTotalCustomers(
                customerRepository.count()
        );

        response.setActiveCustomers(
                customerRepository.countByActiveTrue()
        );

        // Cylinders
        response.setTotalCylinders(
                cylinderRepository.count()
        );

        response.setCylindersInStock(
                cylinderRepository.countByStatusAndActiveTrue(
                        CylinderStatus.IN_STOCK)
        );

        response.setAssignedCylinders(
                cylinderRepository.countByStatusAndActiveTrue(
                        CylinderStatus.ASSIGNED)
        );

        response.setCylindersWithCustomers(
                cylinderRepository.countByStatusAndActiveTrue(
                        CylinderStatus.WITH_CUSTOMER)
        );

        // Bookings
        response.setTotalBookings(
                bookingRepository.count()
        );

        response.setPendingBookings(
                bookingRepository.countByStatus(
                        BookingStatus.PENDING)
        );

        response.setDeliveredBookings(
                bookingRepository.countByStatus(
                        BookingStatus.DELIVERED)
        );

        // Returns
        response.setPendingReturns(
                cylinderReturnRepository.countByStatus(
                        ReturnStatus.PENDING)
        );

        response.setApprovedReturns(
                cylinderReturnRepository.countByStatus(
                        ReturnStatus.APPROVED)
        );

        return response;
    }
}