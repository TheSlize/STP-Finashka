package ru.circus.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ru.circus.service.StatisticsService;

@Controller
public class PageController {

    private final StatisticsService statisticsService;

    public PageController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/performances";
    }

    @GetMapping("/statistics")
    public String statistics(Model model) {
        model.addAttribute("stats", statisticsService.collect());
        return "statistics";
    }

    @GetMapping("/author")
    public String author() {
        return "author";
    }
}
