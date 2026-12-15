package com.returnloop.backend.seed;

import com.returnloop.backend.domain.Product;
import com.returnloop.backend.domain.ReturnRecord;
import com.returnloop.backend.repository.ProductRepository;
import com.returnloop.backend.repository.ReturnRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads the synthetic demo dataset (see resources/data/README.md) into an
 * empty database on startup, so the application has realistic-looking data
 * to run against without requiring a real product catalogue. Disable with
 * {@code returnloop.seed-demo-data=false}.
 */
@Component
@ConditionalOnProperty(name = "returnloop.seed-demo-data", havingValue = "true", matchIfMissing = true)
public class DemoDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);
    private static final String SEED_FILE = "data/returnloop_returns_seed.csv";

    private final ProductRepository productRepository;
    private final ReturnRepository returnRepository;

    public DemoDataSeeder(ProductRepository productRepository, ReturnRepository returnRepository) {
        this.productRepository = productRepository;
        this.returnRepository = returnRepository;
    }

    @Override
    @Transactional
    public void run(String... args) throws IOException {
        if (returnRepository.count() > 0) {
            log.info("Returns table is not empty; skipping demo data seeding.");
            return;
        }

        List<CSVRecord> rows;
        try (var reader = new InputStreamReader(
                new ClassPathResource(SEED_FILE).getInputStream(), StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).build()
                     .parse(reader)) {
            rows = parser.getRecords();
        }

        Map<String, Product> productsByCode = seedProducts(rows);
        seedReturns(rows, productsByCode);

        log.info("Seeded {} products and {} returns from demo dataset.", productsByCode.size(), rows.size());
    }

    private Map<String, Product> seedProducts(List<CSVRecord> rows) {
        Map<String, Product> productsByCode = new LinkedHashMap<>();
        for (CSVRecord row : rows) {
            productsByCode.computeIfAbsent(row.get("product_id"), productCode -> new Product(
                    productCode,
                    row.get("sku"),
                    row.get("product_name"),
                    row.get("category"),
                    row.get("brand"),
                    row.get("supplier_id"),
                    new BigDecimal(row.get("unit_cost_eur")),
                    new BigDecimal(row.get("retail_price_eur"))));
        }
        return Map.copyOf(productRepository.saveAll(productsByCode.values()).stream()
                .collect(java.util.stream.Collectors.toMap(Product::getProductCode, p -> p)));
    }

    private void seedReturns(List<CSVRecord> rows, Map<String, Product> productsByCode) {
        List<ReturnRecord> records = rows.stream().map(row -> new ReturnRecord(
                row.get("return_id"),
                row.get("order_id"),
                row.get("customer_id"),
                productsByCode.get(row.get("product_id")),
                Integer.valueOf(row.get("quantity")),
                row.get("return_reason"),
                row.get("sales_channel"),
                LocalDate.parse(row.get("request_date")),
                parseOptionalDate(row.get("received_date")),
                row.get("return_status"),
                new BigDecimal(row.get("requested_refund_eur")),
                row.get("currency"),
                row.get("condition_grade"),
                row.get("packaging_condition"),
                row.get("functional_test"),
                row.get("recommended_route"),
                row.get("approved_route"),
                row.get("approval_status"),
                new BigDecimal(row.get("recovery_value_eur")))
        ).toList();
        returnRepository.saveAll(records);
    }

    private LocalDate parseOptionalDate(String value) {
        return (value == null || value.isBlank()) ? null : LocalDate.parse(value);
    }
}
