package Scoops2Go.scoops2goapi.service;

import Scoops2Go.scoops2goapi.exception.InvalidPromotionException;
import Scoops2Go.scoops2goapi.infrastructure.OrderRepository;
import Scoops2Go.scoops2goapi.infrastructure.PaymentGateway;
import Scoops2Go.scoops2goapi.infrastructure.ProductRepository;
import Scoops2Go.scoops2goapi.model.Order;
import Scoops2Go.scoops2goapi.model.Treat;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
public class OffersAndPromotionsTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PaymentGateway paymentGateway;

    @InjectMocks
    private OrderService orderService;

    @Test
    @DisplayName("Promotion_TC_001 - MegaMelt100 at 100.00 should be rejected")
    void applyPromotion_MegaMelt100AtExactThreshold_ThrowsInvalidPromotionException() {
        // Arrange
        Order order = new Order(LocalDateTime.now(), new BigDecimal("100.00"), BigDecimal.ZERO, 0, null);

        // Act & Assert
        assertThrows(InvalidPromotionException.class, () -> orderService.applyPromotion(order, "MegaMelt100"));
    }

    @Test
    @DisplayName("Promotion_TC_002 - TripleTreat3 with 4 items should be rejected")
    void applyPromotion_TripleTreat3WithFourItems_ThrowsInvalidPromotionException() {
        // Arrange
        Order order = new Order(LocalDateTime.now(), new BigDecimal("20.00"), BigDecimal.ZERO, 0, null);
        order.setTreats(buildTreats(4));

        // Act & Assert
        assertThrows(InvalidPromotionException.class, () -> orderService.applyPromotion(order, "TripleTreat3"));
    }

    @Test
    @DisplayName("Promotion_TC_003 - Frozen40 with 3 items and 40.00 should be rejected")
    void applyPromotion_Frozen40WithThreeItemsAtForty_ThrowsInvalidPromotionException() {
        // Arrange
        Order order = new Order(LocalDateTime.now(), new BigDecimal("40.00"), BigDecimal.ZERO, 0, null);
        order.setTreats(buildTreats(3));

        // Act & Assert
        assertThrows(InvalidPromotionException.class, () -> orderService.applyPromotion(order, "Frozen40"));
    }

    @Test
    @DisplayName("Promotion_TC_004 - Frozen40 with 4 items and 39.99 should be rejected")
    void applyPromotion_Frozen40WithFourItemsAtThirtyNineNinetyNine_ThrowsInvalidPromotionException() {
        // Arrange
        Order order = new Order(LocalDateTime.now(), new BigDecimal("39.99"), BigDecimal.ZERO, 0, null);
        order.setTreats(buildTreats(4));

        // Act & Assert
        assertThrows(InvalidPromotionException.class, () -> orderService.applyPromotion(order, "Frozen40"));
    }

    @Test
    @DisplayName("Promotion_TC_005 - applying MegaMelt100 twice should reject second attempt")
    void applyPromotion_DuplicateMegaMelt100OnSameOrder_ThrowsInvalidPromotionException() {
        // Arrange
        Order order = new Order(LocalDateTime.now(), new BigDecimal("150.00"), BigDecimal.ZERO, 0, null);

        // Act
        orderService.applyPromotion(order, "MegaMelt100");

        // Assert
        assertThrows(InvalidPromotionException.class, () -> orderService.applyPromotion(order, "MegaMelt100"));
    }

    @Test
    @DisplayName("Promotion_TC_006 - LuckyForSome at 13.00 should apply 13 percent discount")
    void applyPromotion_LuckyForSomeAtThirteen_UpdatesOrderTotalToElevenPointThirtyOne() {
        // Arrange
        Order order = new Order(LocalDateTime.now(), new BigDecimal("13.00"), BigDecimal.ZERO, 0, null);

        // Act
        orderService.applyPromotion(order, "LuckyForSome");

        // Assert
        assertEquals(11.31, order.getOrderTotal().doubleValue(), 0.01);
    }

    @Test
    @DisplayName("Promotion_TC_007 - LuckyForSome at 12.99 should be rejected")
    void applyPromotion_LuckyForSomeBelowThreshold_ThrowsInvalidPromotionException() {
        // Arrange
        Order order = new Order(LocalDateTime.now(), new BigDecimal("12.99"), BigDecimal.ZERO, 0, null);

        // Act & Assert
        assertThrows(InvalidPromotionException.class, () -> orderService.applyPromotion(order, "LuckyForSome"));
    }

    @Test
    @DisplayName("Promotion_TC_008 - ScoopThereItIs on 0.50 should floor at zero")
    void applyPromotion_ScoopThereItIsOnLowTotal_FloorsToZero() {
        // Arrange
        Order order = new Order(LocalDateTime.now(), new BigDecimal("0.50"), BigDecimal.ZERO, 0, null);

        // Act
        orderService.applyPromotion(order, "ScoopThereItIs!");

        // Assert
        assertEquals(0.00, order.getOrderTotal().doubleValue(), 0.01);
    }

    private List<Treat> buildTreats(int count) {
        List<Treat> treats = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            treats.add(new Treat());
        }
        return treats;
    }
}
