package com.example.Cryptalize.repository;

import com.example.Cryptalize.model.Kline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
@Repository
public interface KlineRepository extends JpaRepository<Kline, Long> {
    List<Kline> findBySymbolAndKlineIntervalAndOpenTimeBetweenOrderByOpenTimeAsc(
            String symbol, String klineInterval, Instant from, Instant to);

    boolean existsBySymbolAndKlineIntervalAndOpenTime(String symbol, String klineInterval, Instant openTime);
}
