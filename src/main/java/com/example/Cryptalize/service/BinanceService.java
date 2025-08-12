package com.example.Cryptalize.service;

import com.example.Cryptalize.model.Kline;
import com.example.Cryptalize.repository.KlineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.List;

@Service
public class BinanceService {
    @Autowired
    private KlineRepository klineRepository;
    private final String BINANCE_API = "https://api.binance.com/api/v3/klines";
    public void fetchAndSaveKlines(String symbol, String interval, int limit) {
        String url = BINANCE_API + "?symbol=" + symbol + "&interval=" + interval
                + "&limit=" + limit;
        RestTemplate restTemplate = new RestTemplate();
        List<List<Object>> response = restTemplate.getForObject(url, List.class);

        if(response == null) return;

        for(List<Object> item : response) {
            Kline kline = new Kline();
            kline.setSymbol(symbol);
            kline.setKlineInterval(interval);
            kline.setOpenTime(Instant.ofEpochMilli(((Number) item.get(0)).longValue()));
            kline.setOpenPrice(Double.parseDouble((String) item.get(1)));
            kline.setHighPrice(Double.parseDouble((String) item.get(2)));
            kline.setLowPrice(Double.parseDouble((String) item.get(3)));
            kline.setClosePrice(Double.parseDouble((String) item.get(4)));
            kline.setVolume(Double.parseDouble((String) item.get(5)));
            kline.setCloseTime(Instant.ofEpochMilli(((Number) item.get(6)).longValue()));

            if(!klineRepository.existsBySymbolAndKlineIntervalAndOpenTime(symbol, interval, kline.getOpenTime()))
            {
                klineRepository.save(kline);
            }
        }
    }

    public List<Kline> getKlines(String symbol, String interval, Instant from, Instant to) {
        return klineRepository.findBySymbolAndKlineIntervalAndOpenTimeBetweenOrderByOpenTimeAsc(
                symbol.toUpperCase(), interval, from, to
        );
    }

    public int fetchAndSaveKlinesRange(String symbol, String interval, Instant from, Instant to) {
        String upperSymbol = symbol.toUpperCase();
        RestTemplate restTemplate = new RestTemplate();

        long start = from.toEpochMilli();
        long end = to.toEpochMilli();
        int saved = 0;

        while(start < end) {
            String url = BINANCE_API + "?symbol=" + upperSymbol + "&interval=" + interval
                    + "&startTime=" + start + "&endTime=" + end + "&limit=1000";

            List<List<Object>> response = restTemplate.getForObject(url, List.class);
            if(response == null || response.isEmpty()) break;

            long lastOpen = start;

            for(List<Object> item : response) {
                long openMS = ((Number) item.get(0)).longValue();
                lastOpen = openMS;

                Kline kline = new Kline();
                kline.setSymbol(upperSymbol);
                kline.setKlineInterval(interval);
                kline.setOpenTime(Instant.ofEpochMilli(openMS));
                kline.setOpenPrice(Double.parseDouble((String) item.get(1)));
                kline.setHighPrice(Double.parseDouble((String) item.get(2)));
                kline.setLowPrice(Double.parseDouble((String) item.get(3)));
                kline.setClosePrice(Double.parseDouble((String) item.get(4)));
                kline.setVolume(Double.parseDouble((String) item.get(5)));
                kline.setCloseTime(Instant.ofEpochMilli(((Number) item.get(6)).longValue()));

                if(!klineRepository.existsBySymbolAndKlineIntervalAndOpenTime(upperSymbol, interval, kline.getOpenTime())) {
                    klineRepository.save(kline);
                    saved++;
                }

                long nextStart = lastOpen + 1;
                if(nextStart <= start) break;
                start = nextStart;

                if(response.size() < 1000) break;

            }

        }

        return saved;

    }

}
