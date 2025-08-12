package com.example.Cryptalize.controller;

import com.example.Cryptalize.model.Kline;
import com.example.Cryptalize.service.BinanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/klines")
@CrossOrigin
public class KlineController {

    @Autowired
    private BinanceService binanceService;

    @PostMapping("/fetch")
    public String fetchKlines(@RequestParam String symbol,
                              @RequestParam String interval,
                              @RequestParam(defaultValue = "100") int limit) {
        binanceService.fetchAndSaveKlines(symbol.toUpperCase(), interval, limit);
        return "fetch and saved" + limit + "klines";
    }

    @GetMapping("/query")
    public List<List<Number>> queryKlines(@RequestParam String symbol,
                                          @RequestParam String interval,
                                          @RequestParam long from,
                                          @RequestParam long to) {
        List<Kline> klines = binanceService.getKlines(
                symbol,
                interval,
                Instant.ofEpochMilli(from),
                Instant.ofEpochMilli(to)
        );

        // return [t,o,h,l,c,v]
        return klines.stream()
                .map(
                        k -> Arrays.<Number>asList(
                                k.getOpenTime().toEpochMilli(),
                                k.getOpenPrice(),
                                k.getHighPrice(),
                                k.getLowPrice(),
                                k.getClosePrice(),
                                k.getVolume()

                        )
                )
                .collect(Collectors.toList());
    }

    @PostMapping("/fetch-range")
    public String fetchKlinesRange(@RequestParam String symbol,
                                   @RequestParam String interval,
                                   @RequestParam long from,
                                   @RequestParam long to) {
        int saved = binanceService.fetchAndSaveKlinesRange(
                symbol, interval, Instant.ofEpochMilli(from), Instant.ofEpochMilli(to)
        );
        return "fetch and saved " + saved + " klines";
    }

}
