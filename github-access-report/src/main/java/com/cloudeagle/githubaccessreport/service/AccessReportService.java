package com.cloudeagle.githubaccessreport.service;

import com.cloudeagle.githubaccessreport.client.GitHubClient;
import com.cloudeagle.githubaccessreport.model.AccessReportResponse;
import com.cloudeagle.githubaccessreport.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccessReportService {

    private final GitHubClient gitHubClient;

    public Mono<AccessReportResponse> generateAccessReport(String organization) {
        log.info("Generating access report for organization: {}", organization);

        // Map to store User Login -> List of Repository Names
        Map<String, List<String>> userAccessMap = new ConcurrentHashMap<>();

        return gitHubClient.getAllRepositories(organization)
                .flatMap(repo -> {
                    log.debug("Processing repository: {}", repo.name());
                    return gitHubClient.getAllCollaborators(organization, repo.name())
                            .doOnNext(user -> {
                                userAccessMap.computeIfAbsent(user.login(), k -> new ArrayList<>())
                                        .add(repo.name());
                            });
                }, 10) // Concurrency limit to avoid overwhelming GitHub API rate limits
                .then(Mono.fromCallable(() -> {
                    List<AccessReportResponse.UserAccess> reportList = userAccessMap.entrySet().stream()
                            .map(entry -> new AccessReportResponse.UserAccess(entry.getKey(), entry.getValue()))
                            .collect(Collectors.toList());
                    return new AccessReportResponse(organization, reportList);
                }).subscribeOn(Schedulers.boundedElastic()));
    }
}
