package com.marketplace.web;

import com.marketplace.model.Role;
import com.marketplace.security.SessionManager;
import com.marketplace.service.StatisticsService;
import io.javalin.http.Context;

import java.util.Map;

/**
 * REST controller for platform analytics and SDG-8 Decent Work dashboard metrics.
 */
public class StatsController {

    private final StatisticsService statisticsService;

    public StatsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    public StatsController() {
        this(new StatisticsService());
    }

    public void getStats(Context ctx) {
        // Can be viewed by Admin or anyone on the home landing / viva presentation
        Map<String, Object> stats = statisticsService.getPlatformStatistics();
        ctx.json(stats);
    }
}
