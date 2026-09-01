package com.parcelmanagement.booking.service;

import com.parcelmanagement.booking.client.TrackingServiceClient;
import com.parcelmanagement.booking.dto.*;
import com.parcelmanagement.booking.exception.BadRequestException;
import com.parcelmanagement.booking.exception.ResourceNotFoundException;
import com.parcelmanagement.booking.model.*;
import com.parcelmanagement.booking.repository.BookingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingServiceImpl implements BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingServiceImpl.class);
    private static final int BOOKING_ID_LENGTH = 12;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final BookingRepository bookingRepository;
    private final PricingService pricingService;
    private final TrackingServiceClient trackingServiceClient;

    public BookingServiceImpl(BookingRepository bookingRepository,
                              PricingService pricingService,
                              TrackingServiceClient trackingServiceClient) {
        this.bookingRepository = bookingRepository;
        this.pricingService = pricingService;
        this.trackingServiceClient = trackingServiceClient;
    }

    @Override
    @Transactional
    public BookingResponse createBooking(BookingRequest request, String userId, String role, String authorizationHeader) {
        if (request.getPickupDate() != null && request.getDropoffDate() != null) {
            if (request.getDropoffDate().isBefore(request.getPickupDate())) {
                throw new BadRequestException("Dropoff date cannot be earlier than pickup date.");
            }
        }

        // Generate unique 12-digit booking ID
        String bookingId = generateUniqueBookingId();

        // Determine booker role
        BookerRole bookerRole = BookerRole.valueOf(role);

        // Build the Booking aggregate
        Booking booking = new Booking();
        booking.setBookingId(bookingId);
        booking.setBookedByUserId(userId);
        booking.setBookedByRole(bookerRole);
        booking.setStatus(BookingStatus.BOOKED); // Operational state machine starts at BOOKED
        booking.setBookingDate(LocalDateTime.now());

        // For CUSTOMER: customerUserId = the logged-in user
        // For OFFICER: customerUserId from the request (or walk-in identifier)
        String effectiveCustomerId;
        if (bookerRole == BookerRole.CUSTOMER) {
            booking.setCustomerUserId(userId);
            effectiveCustomerId = userId;
        } else {
            booking.setCustomerUserId(request.getCustomerUserId() != null ? request.getCustomerUserId() : "WALK_IN");
            effectiveCustomerId = booking.getCustomerUserId();
        }

        // Sender Info
        SenderInfo senderInfo = new SenderInfo();
        senderInfo.setName(request.getSender().getName());
        senderInfo.setAddress(request.getSender().getAddress());
        senderInfo.setContactDetails(request.getSender().getContactDetails());
        booking.setSenderInfo(senderInfo);

        // Receiver Info
        ReceiverInfo receiverInfo = new ReceiverInfo();
        receiverInfo.setName(request.getReceiver().getName());
        receiverInfo.setAddress(request.getReceiver().getAddress());
        receiverInfo.setPinCode(request.getReceiver().getPinCode());
        receiverInfo.setContactDetails(request.getReceiver().getContactDetails());
        booking.setReceiverInfo(receiverInfo);

        // Parcel Details
        ParcelDetails parcelDetails = new ParcelDetails();
        parcelDetails.setSize(request.getParcelSize());
        parcelDetails.setWeight(request.getParcelWeight());
        parcelDetails.setContentsDescription(request.getContentsDescription());
        booking.setParcelDetails(parcelDetails);

        // Shipping Option
        ShippingOption shippingOption = new ShippingOption();
        shippingOption.setDeliverySpeed(request.getDeliverySpeed());
        shippingOption.setPackagingPreference(request.getPackagingPreference());
        shippingOption.setPickupDate(request.getPickupDate());
        shippingOption.setPickupTime(request.getPickupTime());
        shippingOption.setDropoffDate(request.getDropoffDate());
        shippingOption.setDropoffTime(request.getDropoffTime());
        booking.setShippingOption(shippingOption);

        // Additional Services
        AdditionalService additionalService = new AdditionalService();
        additionalService.setInsuranceOptedIn(
                request.getInsuranceOptedIn() != null ? request.getInsuranceOptedIn() : false);
        additionalService.setTrackingOptedIn(
                request.getTrackingOptedIn() != null ? request.getTrackingOptedIn() : false);
        booking.setAdditionalService(additionalService);

        // Calculate Price (authoritative backend calculation)
        BookingPrice price = pricingService.calculatePrice(
                request.getParcelSize(),
                request.getParcelWeight(),
                request.getDeliverySpeed(),
                request.getPackagingPreference(),
                additionalService.getInsuranceOptedIn(),
                additionalService.getTrackingOptedIn()
        );
        booking.setBookingPrice(price);

        // Persist the booking aggregate
        Booking savedBooking = bookingRepository.save(booking);
        log.info("Booking created: bookingId={}, customerId={}, role={}, totalCost={}",
                bookingId, effectiveCustomerId, role, price.getTotalCost());

        // Synchronously initialize tracking in tracking-service
        trackingServiceClient.initializeTracking(
                bookingId,
                effectiveCustomerId,
                receiverInfo.getName(),
                booking.getBookingDate(),
                userId,
                role,
                authorizationHeader
        );

        return mapToResponse(savedBooking);
    }

    @Override
    @Transactional
    public BookingResponse updateStatus(String bookingId, String status, String officerUserId) {
        Booking booking = bookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));

        BookingStatus newStatus;
        try {
            newStatus = BookingStatus.valueOf(status);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Unknown booking status: " + status);
        }

        booking.setStatus(newStatus);
        Booking saved = bookingRepository.save(booking);
        log.info("Booking status updated: bookingId={}, status={}, officer={}", bookingId, newStatus, officerUserId);
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse getBookingByBookingId(String bookingId, String userId, String role) {
        Booking booking = bookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));

        // Ownership enforcement: Customer can only access own bookings (IDOR prevention)
        if ("CUSTOMER".equals(role)) {
            if (!userId.equals(booking.getBookedByUserId()) && !userId.equals(booking.getCustomerUserId())) {
                throw new AccessDeniedException("You do not have permission to access this booking");
            }
        }

        return mapToResponse(booking);
    }

    @Override
    public BookingPrice calculatePrice(PriceCalculationRequest request) {
        return pricingService.calculatePrice(
                request.getParcelSize(),
                request.getParcelWeight(),
                request.getDeliverySpeed(),
                request.getPackagingPreference(),
                request.getInsuranceOptedIn() != null ? request.getInsuranceOptedIn() : false,
                request.getTrackingOptedIn() != null ? request.getTrackingOptedIn() : false
        );
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceResponse getInvoice(String bookingId, String userId, String role) {
        Booking booking = bookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));

        // Ownership enforcement
        if ("CUSTOMER".equals(role)) {
            if (!userId.equals(booking.getBookedByUserId()) && !userId.equals(booking.getCustomerUserId())) {
                throw new AccessDeniedException("You do not have permission to access this invoice");
            }
        }

        InvoiceResponse invoice = new InvoiceResponse();
        invoice.setBookingId(booking.getBookingId());

        if (booking.getReceiverInfo() != null) {
            invoice.setReceiverName(booking.getReceiverInfo().getName());
            invoice.setReceiverAddress(booking.getReceiverInfo().getAddress());
            invoice.setReceiverPin(booking.getReceiverInfo().getPinCode());
            invoice.setReceiverMobile(booking.getReceiverInfo().getContactDetails());
        }

        if (booking.getParcelDetails() != null) {
            invoice.setParcelWeight(booking.getParcelDetails().getWeight());
            invoice.setParcelContentsDescription(booking.getParcelDetails().getContentsDescription());
        }

        if (booking.getShippingOption() != null) {
            invoice.setParcelDeliveryType(booking.getShippingOption().getDeliverySpeed().name());
            invoice.setParcelPackingPreference(booking.getShippingOption().getPackagingPreference().name());
            invoice.setParcelPickupTime(booking.getShippingOption().getPickupTime());
            invoice.setParcelDropoffTime(booking.getShippingOption().getDropoffTime());
        }

        if (booking.getBookingPrice() != null) {
            invoice.setParcelServiceCost(booking.getBookingPrice().getTotalCost());
        }

        invoice.setParcelPaymentTime(booking.getBookingDate());

        return invoice;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<BookingHistoryRow> getCustomerHistory(String userId, Pageable pageable) {
        Page<Booking> page = bookingRepository.findCustomerBookingHistory(userId, pageable);
        return mapToPagedHistoryResponse(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<BookingHistoryRow> getOfficerHistory(String customerId,
                                                               LocalDateTime startDate,
                                                               LocalDateTime endDate,
                                                               Pageable pageable) {
        if (startDate == null || endDate == null) {
            throw new BadRequestException("Start date and end date are required for officer history search");
        }
        if (startDate.isAfter(endDate)) {
            throw new BadRequestException("Start date must be before or equal to end date");
        }
        Page<Booking> page = bookingRepository.findOfficerBookingHistory(customerId, startDate, endDate, pageable);
        return mapToPagedHistoryResponse(page);
    }

    // --- Private Helpers ---

    private String generateUniqueBookingId() {
        String bookingId;
        int attempts = 0;
        do {
            bookingId = generateRandomNumericString(BOOKING_ID_LENGTH);
            attempts++;
            if (attempts > 100) {
                throw new RuntimeException("Failed to generate unique booking ID after 100 attempts");
            }
        } while (bookingRepository.existsByBookingId(bookingId));
        return bookingId;
    }

    private String generateRandomNumericString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(SECURE_RANDOM.nextInt(10));
        }
        return sb.toString();
    }

    private BookingResponse mapToResponse(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setBookingId(booking.getBookingId());
        response.setBookedByUserId(booking.getBookedByUserId());
        response.setBookedByRole(booking.getBookedByRole());
        response.setCustomerUserId(booking.getCustomerUserId());
        response.setStatus(booking.getStatus());
        response.setBookingDate(booking.getBookingDate());
        response.setCreatedAt(booking.getCreatedAt());

        if (booking.getSenderInfo() != null) {
            response.setSenderName(booking.getSenderInfo().getName());
            response.setSenderAddress(booking.getSenderInfo().getAddress());
            response.setSenderContactDetails(booking.getSenderInfo().getContactDetails());
        }

        if (booking.getReceiverInfo() != null) {
            response.setReceiverName(booking.getReceiverInfo().getName());
            response.setReceiverAddress(booking.getReceiverInfo().getAddress());
            response.setReceiverPinCode(booking.getReceiverInfo().getPinCode());
            response.setReceiverContactDetails(booking.getReceiverInfo().getContactDetails());
        }

        if (booking.getParcelDetails() != null) {
            response.setParcelSize(booking.getParcelDetails().getSize());
            response.setParcelWeight(booking.getParcelDetails().getWeight());
            response.setContentsDescription(booking.getParcelDetails().getContentsDescription());
        }

        if (booking.getShippingOption() != null) {
            response.setDeliverySpeed(booking.getShippingOption().getDeliverySpeed());
            response.setPackagingPreference(booking.getShippingOption().getPackagingPreference());
            response.setPickupDate(booking.getShippingOption().getPickupDate());
            response.setPickupTime(booking.getShippingOption().getPickupTime());
            response.setDropoffDate(booking.getShippingOption().getDropoffDate());
            response.setDropoffTime(booking.getShippingOption().getDropoffTime());
        }

        if (booking.getBookingPrice() != null) {
            BookingResponse.PriceBreakdown pb = new BookingResponse.PriceBreakdown();
            pb.setBaseCost(booking.getBookingPrice().getBaseCost());
            pb.setSizeCost(booking.getBookingPrice().getSizeCost());
            pb.setWeightCost(booking.getBookingPrice().getWeightCost());
            pb.setShippingCost(booking.getBookingPrice().getShippingCost());
            pb.setPackagingCost(booking.getBookingPrice().getPackagingCost());
            pb.setInsuranceCost(booking.getBookingPrice().getInsuranceCost());
            pb.setTrackingCost(booking.getBookingPrice().getTrackingCost());
            pb.setTotalCost(booking.getBookingPrice().getTotalCost());
            response.setPriceBreakdown(pb);
        }

        if (booking.getAdditionalService() != null) {
            response.setInsuranceOptedIn(booking.getAdditionalService().getInsuranceOptedIn());
            response.setTrackingOptedIn(booking.getAdditionalService().getTrackingOptedIn());
        }

        return response;
    }

    private PagedResponse<BookingHistoryRow> mapToPagedHistoryResponse(Page<Booking> page) {
        List<BookingHistoryRow> rows = page.getContent().stream()
                .map(this::mapToHistoryRow)
                .collect(Collectors.toList());

        return new PagedResponse<>(
                rows,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    private BookingHistoryRow mapToHistoryRow(Booking booking) {
        BookingHistoryRow row = new BookingHistoryRow();
        row.setCustomerId(booking.getCustomerUserId() != null ?
                booking.getCustomerUserId() : booking.getBookedByUserId());
        row.setBookingId(booking.getBookingId());
        row.setBookingDate(booking.getBookingDate());

        if (booking.getReceiverInfo() != null) {
            row.setReceiverName(booking.getReceiverInfo().getName());
            row.setDeliveredAddress(booking.getReceiverInfo().getAddress());
        }

        if (booking.getBookingPrice() != null) {
            row.setAmount(booking.getBookingPrice().getTotalCost());
        }

        row.setStatus(booking.getStatus().name());
        return row;
    }
}
