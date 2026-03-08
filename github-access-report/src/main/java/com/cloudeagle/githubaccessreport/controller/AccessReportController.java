package com.cloudeagle.githubaccessreport.controller;

import com.cloudeagle.githubaccessreport.model.AccessReportResponse;
import com.cloudeagle.githubaccessreport.service.AccessReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class AccessReportController {

    private final AccessReportService accessReportService;

    @GetMapping("/access")
    public Mono<AccessReportResponse> getAccessReport(@RequestParam String org) {
        return accessReportService.generateAccessReport(org);
    }
}
