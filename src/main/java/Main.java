import adapter.FileOrderSource;
import adapter.HashLineParser;
import adapter.OrderSource;
import adapter.PipeLineParser;
import discount.DiscountStrategy;
import discount.SequentialDiscountStrategy;
import model.Order;
import service.CompanyTotalsCalculator;
import service.OrderLoader;
import writer.FileReportWriter;
import writer.ReportWriter;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        BigDecimal initialDiscountPercent = new BigDecimal("50");
        BigDecimal stepPercent = new BigDecimal("5");
        BigDecimal pricePerKg = new BigDecimal("10");

        List<OrderSource> sources = List.of(
                new FileOrderSource(Path.of("discount_day.txt"), new PipeLineParser()),
                new FileOrderSource(Path.of("discount_day_without_ext"), new HashLineParser())     );

        OrderLoader orderLoader = new OrderLoader();
        List<Order> sortedOrders = orderLoader.loadSortedOrders(sources);

        DiscountStrategy discountStrategy = new SequentialDiscountStrategy(initialDiscountPercent, stepPercent);
        CompanyTotalsCalculator calculator = new CompanyTotalsCalculator(discountStrategy, pricePerKg);
        Map<String, BigDecimal> companyTotals = calculator.calculate(sortedOrders);

        Path outputFile = Path.of("file.txt");
        ReportWriter<String, BigDecimal> writer = new FileReportWriter(outputFile);
        writer.write(companyTotals);

        System.out.println("Готово! Результат записан в: " + outputFile.toAbsolutePath());
    }
}

