package Scoops2Go.scoops2goapi.service;

import Scoops2Go.scoops2goapi.dto.CheckoutDTO;
import Scoops2Go.scoops2goapi.dto.OrderDTO;
import Scoops2Go.scoops2goapi.dto.PaymentDTO;
import Scoops2Go.scoops2goapi.dto.ProductDTO;
import Scoops2Go.scoops2goapi.dto.TreatDTO;
import Scoops2Go.scoops2goapi.infrastructure.OrderRepository;
import Scoops2Go.scoops2goapi.infrastructure.PaymentGateway;
import Scoops2Go.scoops2goapi.infrastructure.ProductRepository;
import Scoops2Go.scoops2goapi.model.Cone;
import Scoops2Go.scoops2goapi.model.Flavor;
import Scoops2Go.scoops2goapi.model.Order;
import Scoops2Go.scoops2goapi.model.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BasketAndCheckoutTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PaymentGateway paymentGateway;

    @InjectMocks
    private OrderService orderService;

    @Test
    @DisplayName("Checkout_TC_001 - June 1 should include 3.00 seasonal surcharge")
    void calcSurcharge_JuneFirstBoundaryDate_ReturnsThreePoundsSurcharge() {
        // Arrange
        Clock fixedClock = Clock.fixed(Instant.parse("2023-06-01T12:00:00Z"), ZoneId.of("UTC"));
        LocalDateTime orderTime = LocalDateTime.ofInstant(fixedClock.instant(), fixedClock.getZone());
        BigDecimal expected = new BigDecimal("3.00");

        // Act
        BigDecimal actual = orderService.calcSurcharge(orderTime);

        // Assert
        assertEquals(expected.doubleValue(), actual.doubleValue(), 0.01);
    }

    @Test
    @DisplayName("Checkout_TC_002 - Sep 7 should include 3.00 seasonal surcharge")
    void calcSurcharge_SeptemberSeventhBoundaryDate_ReturnsThreePoundsSurcharge() {
        // Arrange
        Clock fixedClock = Clock.fixed(Instant.parse("2023-09-07T12:00:00Z"), ZoneId.of("UTC"));
        LocalDateTime orderTime = LocalDateTime.ofInstant(fixedClock.instant(), fixedClock.getZone());
        BigDecimal expected = new BigDecimal("3.00");

        // Act
        BigDecimal actual = orderService.calcSurcharge(orderTime);

        // Assert
        assertEquals(expected.doubleValue(), actual.doubleValue(), 0.01);
    }

    @Test
    @DisplayName("Checkout_TC_003 - Appendix C equivalent input should return exact calculated time based on coordinates")
    void calculateDeliveryDuration_AppendixC_ReturnsExactCalculatedTime() {
        // Arrange
        // Appendix C coordinates:
        // Shop coordinates: latitude (ϕ1) = 0.9332368012864035, longitude (λ1) = -0.03907303503024745
        // Delivery coordinates: latitude (ϕ2) = 0.9330151706862456, longitude (λ2) = -0.03993602204988841
        // Expected distance: ~3.5647 km
        // Expected seconds: ~1339.77 s
        
        int basketItems = 3;  // p = 3 (3 treats)
        int productCount = 3; // Minimum 1 product per treat for this test
        int expectedMinutes = 22; // Expected minutes from Appendix C calculation

        // Act
        // Calling the actual method available in the service.
        // The current implementation calcEstDeliveryMinutes(int, int) does not accept coordinates.
        int actualMinutes = orderService.calcEstDeliveryMinutes(basketItems, productCount);

        // Print actual deviation for defect report evidence
        if (expectedMinutes != actualMinutes) {
            System.err.println("DEFECT EVIDENCE for [Checkout_Def_003] (Source: Checkout_TC_003):");
            System.err.println("Expected minutes based on Appendix C coordinates: " + expectedMinutes);
            System.err.println("Actual calculated minutes from system: " + actualMinutes);
            System.err.println("Deviation: " + Math.abs(expectedMinutes - actualMinutes) + " minutes.");
        }

        // Assert
        assertEquals(expectedMinutes, actualMinutes,
                "Delivery duration should be exactly 22 minutes based on Appendix C coordinate distance calculation.");
    }

    @Test
    @DisplayName("Checkout_TC_004 - Delivery duration rounding and floor limits")
    void calculateDeliveryDuration_RoundingAndFloorBoundaries_ReturnsCorrectMinutes() {
        // Arrange
        // Scenario 1: Expected duration ~929s -> 15.48 mins -> Rounds down to 15 mins
        // Since we can't inject seconds directly into calcEstDeliveryMinutes, we will pass values
        // that conceptually map to these durations in the specification, even if the current
        // implementation ignores them.
        int treatsScenario1 = 0;
        int productsScenario1 = 0;
        int expectedScenario1 = 15;

        // Scenario 2: Expected duration ~931s -> 15.51 mins -> Rounds up to 16 mins
        int treatsScenario2 = 1;
        int productsScenario2 = 1;
        int expectedScenario2 = 16;

        // Scenario 3: Expected duration ~100s -> Floor limit protects -> 15 mins
        int treatsScenario3 = -1; // Testing lower bounds
        int productsScenario3 = -1;
        int expectedScenario3 = 15;

        // Act
        int actualScenario1 = orderService.calcEstDeliveryMinutes(treatsScenario1, productsScenario1);
        int actualScenario2 = orderService.calcEstDeliveryMinutes(treatsScenario2, productsScenario2);
        int actualScenario3 = orderService.calcEstDeliveryMinutes(treatsScenario3, productsScenario3);

        // Print actual deviations for defect report evidence
        System.err.println("DEFECT EVIDENCE for [Checkout_Def_004] (Source: Checkout_TC_004):");
        System.err.println("Scenario 1 (Expected 929s -> 15 mins): Actual = " + actualScenario1 + " mins");
        System.err.println("Scenario 2 (Expected 931s -> 16 mins): Actual = " + actualScenario2 + " mins");
        System.err.println("Scenario 3 (Expected 100s -> 15 mins): Actual = " + actualScenario3 + " mins");

        // Assert
        assertAll("Rounding and Floor BVA Tests",
            () -> assertEquals(expectedScenario1, actualScenario1, "Scenario 1: Duration of ~929s should round down to 15 minutes"),
            () -> assertEquals(expectedScenario2, actualScenario2, "Scenario 2: Duration of ~931s should round up to 16 minutes"),
            () -> assertEquals(expectedScenario3, actualScenario3, "Scenario 3: Extremely short duration (~100s) should apply floor limit of 15 minutes")
        );
    }

    @Test
    @DisplayName("Checkout_TC_005 - 10th item accepted and 11th item rejected")
    void validateBasketSize_ItemLimitBoundary_RejectsEleventhItem() {
        // Arrange
        boolean tenthAccepted = false;
        boolean eleventhAccepted = false;

        // Act
        for (int itemCount = 1; itemCount <= 11; itemCount++) {
            boolean accepted = orderService.validateBasketSize(itemCount);
            if (itemCount == 10) tenthAccepted = accepted;
            if (itemCount == 11) eleventhAccepted = accepted;
        }

        // Assert
        assertTrue(tenthAccepted, "The 10th item should be accepted by REQ-FR-005.");
        assertFalse(eleventhAccepted, "The 11th item should be rejected by REQ-FR-005.");
    }

    @Test
    @DisplayName("Checkout_TC_006 - first add operation should generate non-null basket ID")
    void createOrder_FirstItemAdded_GeneratesNonNullOrderId() {
        // Arrange
        LocalDateTime now = LocalDateTime.of(LocalDate.now(), LocalTime.NOON);
        ProductDTO coneDto = new ProductDTO(1L, "Cone", new BigDecimal("2.00"), "cone", null, "CONE");
        ProductDTO flavorDto = new ProductDTO(2L, "Flavor", new BigDecimal("1.00"), "flavor", null, "FLAVOR");
        TreatDTO treat = new TreatDTO(List.of(coneDto, flavorDto));
        OrderDTO incoming = new OrderDTO(0L, now, BigDecimal.ZERO, BigDecimal.ZERO, 0, null, List.of(treat));

        Product cone = new Cone();
        cone.setPrice(new BigDecimal("2.00"));
        Product flavor = new Flavor();
        flavor.setPrice(new BigDecimal("1.00"));

        when(productRepository.findById(1L)).thenReturn(Optional.of(cone));
        when(productRepository.findById(2L)).thenReturn(Optional.of(flavor));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            Field idField = Order.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(o, 1L);
            return o;
        });

        // Act
        OrderDTO created = orderService.createOrder(incoming);

        // Assert
        assertNotNull(created);
        assertTrue(created.orderId() > 0, "Order ID should be generated after first add/save.");
    }

    @Test
    @DisplayName("Checkout_TC_007 - payment gateway should be triggered and return success")
    void checkoutOrder_PaymentRequested_ReturnsSuccessfulStatus() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        Order order = new Order(now, new BigDecimal("12.50"), new BigDecimal("2.50"), 20, null);
        when(orderRepository.findById(200L)).thenReturn(Optional.of(order));
        when(paymentGateway.processPayment(any(OrderDTO.class)))
                .thenReturn(new PaymentDTO(true, "txn-123", "ok"));

        // Act
        CheckoutDTO checkout = orderService.checkoutOrder(200L);

        // Assert
        assertTrue(checkout.paid(), "Payment should be successful for positive order total.");
        verify(paymentGateway).processPayment(any(OrderDTO.class));
    }

    @Test
    @DisplayName("Checkout_TC_008 - payment success flow should persist order metadata with checkout time")
    void checkoutOrder_PaymentSucceeded_PersistsOrderMetadataWithCheckoutTime() {
        // Arrange
        Clock fixedClock = Clock.fixed(Instant.parse("2024-01-15T10:30:00Z"), ZoneId.of("UTC"));
        LocalDateTime checkoutTime = LocalDateTime.ofInstant(fixedClock.instant(), fixedClock.getZone());
        Order order = new Order(checkoutTime, new BigDecimal("15.00"), new BigDecimal("2.50"), 20, null);
        when(orderRepository.findById(300L)).thenReturn(Optional.of(order));
        when(paymentGateway.processPayment(any(OrderDTO.class)))
                .thenReturn(new PaymentDTO(true, "txn-300", "ok"));

        // Act
        orderService.checkoutOrder(300L);

        // Assert
        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(orderCaptor.capture());
        assertEquals(checkoutTime, orderCaptor.getValue().getOrderTime(),
                "Persisted order metadata time should match checkout time.");
    }
}
