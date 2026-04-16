package Scoops2Go.scoops2goapi.service;

import Scoops2Go.scoops2goapi.dto.ProductDTO;
import Scoops2Go.scoops2goapi.exception.InvalidTreatException;
import Scoops2Go.scoops2goapi.infrastructure.OrderRepository;
import Scoops2Go.scoops2goapi.infrastructure.PaymentGateway;
import Scoops2Go.scoops2goapi.infrastructure.ProductRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
public class TreatCreationTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PaymentGateway paymentGateway;

    @InjectMocks
    private OrderService orderService;

    @ParameterizedTest
    @CsvSource({
            "1,1,0", // TC_TC_001
            "1,3,5"  // TC_TC_002
    })
    @DisplayName("TreatCreation_TC_001/002 - valid min and max combinations should pass")
    void validateTreatProducts_ValidBoundaryCombinations_DoesNotThrow(int coneCount, int scoopCount, int toppingCount) {
        // Arrange
        List<ProductDTO> products = buildTreatProducts(coneCount, scoopCount, toppingCount, false);

        // Act & Assert
        assertDoesNotThrow(() -> orderService.validateTreatProducts(products));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 4}) // TC_TC_003 / TC_TC_004
    @DisplayName("TreatCreation_TC_003/004 - scoop count outside [1..3] should throw")
    void validateTreatProducts_InvalidScoopCount_ThrowsInvalidTreatException(int scoopCount) {
        // Arrange
        List<ProductDTO> products = buildTreatProducts(1, scoopCount, 0, false);

        // Act & Assert
        assertThrows(InvalidTreatException.class, () -> orderService.validateTreatProducts(products));
    }

    @Test
    @DisplayName("TreatCreation_TC_005 - more than five toppings should throw")
    void validateTreatProducts_ToppingsAboveBoundary_ThrowsInvalidTreatException() {
        // Arrange
        List<ProductDTO> products = buildTreatProducts(1, 1, 6, false);

        // Act & Assert
        assertThrows(InvalidTreatException.class, () -> orderService.validateTreatProducts(products));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 2}) // TC_TC_006 / TC_TC_007
    @DisplayName("TreatCreation_TC_006/007 - cone count not equal to one should throw")
    void validateTreatProducts_InvalidConeCount_ThrowsInvalidTreatException(int coneCount) {
        // Arrange
        List<ProductDTO> products = buildTreatProducts(coneCount, 1, 0, false);

        // Act & Assert
        assertThrows(InvalidTreatException.class, () -> orderService.validateTreatProducts(products));
    }

    @Test
    @DisplayName("TreatCreation_TC_008 - repeated toppings should be allowed")
    void validateTreatProducts_RepeatedToppings_DoesNotThrow() {
        // Arrange
        List<ProductDTO> products = buildTreatProducts(1, 2, 3, true);

        // Act & Assert
        assertDoesNotThrow(() -> orderService.validateTreatProducts(products));
    }

    private List<ProductDTO> buildTreatProducts(int coneCount, int scoopCount, int toppingCount, boolean repeatSameTopping) {
        List<ProductDTO> products = new ArrayList<>();

        for (int i = 0; i < coneCount; i++) {
            products.add(product(100L + i, "Cone-" + i, "CONE"));
        }
        for (int i = 0; i < scoopCount; i++) {
            products.add(product(200L + i, "Flavor-" + i, "FLAVOR"));
        }
        for (int i = 0; i < toppingCount; i++) {
            long id = repeatSameTopping ? 300L : 300L + i;
            String name = repeatSameTopping ? "Topping-Repeat" : "Topping-" + i;
            products.add(product(id, name, "TOPPING"));
        }

        return products;
    }

    private ProductDTO product(Long id, String name, String type) {
        return new ProductDTO(id, name, BigDecimal.ONE, "test", null, type);
    }
}
