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

        return gitHubClient.getAllRepositories(organization)
                .flatMap(repo -> gitHubClient.getAllCollaborators(organization, repo.name())
                        .map(user -> Map.entry(user.login(), repo.name())), 10)
                .collectMultimap(Map.Entry::getKey, Map.Entry::getValue)
                .map(userAccessMap -> {
                    List<AccessReportResponse.UserAccess> reportList = userAccessMap.entrySet().stream()
                            .map(entry -> new AccessReportResponse.UserAccess(entry.getKey(), new ArrayList<>(entry.getValue())))
                            .collect(Collectors.toList());
                    return new AccessReportResponse(organization, reportList);
                });
    }
}
