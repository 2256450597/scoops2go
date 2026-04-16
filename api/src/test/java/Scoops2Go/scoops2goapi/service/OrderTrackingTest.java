package Scoops2Go.scoops2goapi.service;

import Scoops2Go.scoops2goapi.dto.OrderDTO;
import Scoops2Go.scoops2goapi.exception.ResourceNotFoundException;
import Scoops2Go.scoops2goapi.infrastructure.OrderRepository;
import Scoops2Go.scoops2goapi.infrastructure.PaymentGateway;
import Scoops2Go.scoops2goapi.infrastructure.ProductRepository;
import Scoops2Go.scoops2goapi.model.Order;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OrderTrackingTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PaymentGateway paymentGateway;

    @InjectMocks
    private OrderService orderService;

    @Test
    @DisplayName("OrderTracking_TC_001 - valid order id should return corresponding order dto")
    void getOrderById_ValidId_ReturnsOrderDTO() {
        // Arrange
        Order order = mock(Order.class);
        LocalDateTime now = LocalDateTime.now();
        when(order.getId()).thenReturn(100L);
        when(order.getOrderTime()).thenReturn(now);
        when(order.getOrderTotal()).thenReturn(new BigDecimal("10.00"));
        when(order.getDeliveryCost()).thenReturn(new BigDecimal("2.50"));
        when(order.getEstDeliveryMinutes()).thenReturn(20);
        when(order.getPromotion()).thenReturn(null);
        when(order.getTreats()).thenReturn(List.of());
        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));

        // Act
        OrderDTO result = orderService.getOrderById(100L);

        // Assert
        assertNotNull(result);
        assertEquals(100L, result.orderId());
    }

    @Test
    @DisplayName("OrderTracking_TC_002 - non-existent order id should throw resource not found")
    void getOrderById_NonExistentId_ThrowsResourceNotFoundException() {
        // Arrange
        when(orderRepository.findById(9999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> orderService.getOrderById(9999L));
    }

    @Test
    @DisplayName("OrderTracking_TC_003 - negative order id should be rejected before repository query")
    void getOrderById_NegativeId_ThrowsIllegalArgumentException() {
        // Arrange
        Long invalidId = -1L;

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> orderService.getOrderById(invalidId));
    }

    @Test
    @DisplayName("OrderTracking_TC_004 - null order id should be rejected")
    void getOrderById_NullId_ThrowsIllegalArgumentException() {
        // Arrange
        Long nullId = null;

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> orderService.getOrderById(nullId));
    }

    @Test
    @DisplayName("OrderTracking_TC_005 - standard estimated delivery time should add 20 minutes")
    void calcEstimatedDeliveryTime_StandardDuration_ReturnsExpectedTime() {
        // Arrange
        LocalDateTime orderTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(12, 0, 0));
        int durationMinutes = 20;

        // Act
        LocalDateTime result = orderService.calcEstimatedDeliveryTime(orderTime, durationMinutes);

        // Assert
        assertEquals(LocalDateTime.of(LocalDate.now(), LocalTime.of(12, 20, 0)), result);
    }

    @Test
    @DisplayName("OrderTracking_TC_006 - near-midnight delivery should roll over to next day")
    void calcEstimatedDeliveryTime_MidnightRollover_ReturnsNextDayTime() {
        // Arrange
        LocalDate today = LocalDate.now();
        LocalDateTime orderTime = LocalDateTime.of(today, LocalTime.of(23, 50, 0));
        int durationMinutes = 15;
        LocalDateTime expected = LocalDateTime.of(today.plusDays(1), LocalTime.of(0, 5, 0));

        // Act
        LocalDateTime result = orderService.calcEstimatedDeliveryTime(orderTime, durationMinutes);

        // Assert
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("OrderTracking_TC_007 - null order time should throw business exception instead of npe")
    void calcEstimatedDeliveryTime_NullOrderTime_ThrowsIllegalArgumentException() {
        // Arrange
        LocalDateTime orderTime = null;
        int durationMinutes = 20;

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> orderService.calcEstimatedDeliveryTime(orderTime, durationMinutes));
    }
}
