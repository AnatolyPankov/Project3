package discount;

import java.math.BigDecimal;

public interface DiscountStrategy {
    BigDecimal getDiscountFraction(int orderIndex);
}
