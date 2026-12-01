package edu.university.clubs.controller;

import edu.university.clubs.dto.ClubPopularityResponse;
import edu.university.clubs.service.ReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/top-clubs")
    public List<ClubPopularityResponse> getTopClubs(@RequestParam(name = "limit", defaultValue = "5") int limit) {
        return reportService.mostPopularClubs(limit);
    }
}
