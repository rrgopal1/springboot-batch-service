package com.rr.stockfeed.repository;

import com.rr.stockfeed.entity.StockData;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

/**
 * Spring Data repository for {@link StockData} entities.
 *
 * <p>Extends {@link CrudRepository} to inherit standard CRUD operations.
 * The {@code findByStockTicker} method is backed by the named query
 * {@code StockData.findByStockTicker} defined on the entity.
 */
public interface StockDataRepository extends CrudRepository<StockData, Long> {

    /**
     * Finds all trading records for the given stock ticker symbol.
     *
     * @param stockTicker the ticker symbol to search for (e.g. "AA")
     * @return list of matching {@link StockData} records, never {@code null}
     */
    List<StockData> findByStockTicker(String stockTicker);
}
