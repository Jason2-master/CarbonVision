package kh.carbonvision.usagestats.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/usage-stats")
public class UsageStatsController {

    @GetMapping
    public String usageStatsPage() {
        return "views/usagestats/UsageStats";
    }
}