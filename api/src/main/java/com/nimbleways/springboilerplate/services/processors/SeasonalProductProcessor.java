package com.nimbleways.springboilerplate.services.processors;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;

@Component
public class SeasonalProductProcessor implements ProductProcessor {
    private final ProductRepository pr;
    private final NotificationService ns;

    @Autowired
    public SeasonalProductProcessor(ProductRepository pr, NotificationService ns) {
        this.pr = pr;
        this.ns = ns;
    }

    @Override
    public ProductType getType() { return ProductType.SEASONAL; }

    private LocalDate toLocalDate(Instant i) {
        return i == null ? null : i.atZone(ZoneId.systemDefault()).toLocalDate();
    }

    @Override
    public void process(Product p) {
        LocalDate now = LocalDate.now();
        LocalDate seasonStart = toLocalDate(p.getSeasonStartDate());
        LocalDate seasonEnd = toLocalDate(p.getSeasonEndDate());

        boolean isInSeason = seasonStart != null && seasonEnd != null &&
                             !now.isBefore(seasonStart) && !now.isAfter(seasonEnd);

        if (isInSeason && p.getAvailable() != null && p.getAvailable() > 0) {
            p.setAvailable(p.getAvailable() - 1);
            pr.save(p);
        } else {
            // Handle out of season or out of stock logic
            if (seasonEnd != null && now.plusDays(p.getLeadTime() == null ? 0 : p.getLeadTime()).isAfter(seasonEnd)) {
                ns.sendOutOfStockNotification(p.getName());
                p.setAvailable(0);
                pr.save(p);
            } else if (seasonStart != null && seasonStart.isAfter(now)) {
                ns.sendOutOfStockNotification(p.getName());
                p.setAvailable(0);
                pr.save(p);
            } else {
                // announce delay
                ns.sendDelayNotification(p.getLeadTime(), p.getName());
                if (p.getLeadTime() != null) {
                    // keep lead time as-is; save if necessary
                    pr.save(p);
                }
            }
        }
    }
}
