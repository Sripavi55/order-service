package com.kce.shopverse.order.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.kce.shopverse.order.model.OrderAnalytics;
import com.kce.shopverse.order.service.AnalyticsService;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin("*")
public class AnalyticsController {

    @Autowired
    private AnalyticsService service;

    @GetMapping("/orders")
    public OrderAnalytics getAnalytics() {
        return service.getAnalytics();
    }
    
}
