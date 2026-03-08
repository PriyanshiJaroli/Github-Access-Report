package com.cloudeagle.githubaccessreport.client;

import com.cloudeagle.githubaccessreport.model.Repository;
import com.cloudeagle.githubaccessreport.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
@RequiredArgsConstructor
public class GitHubClient {

    private final WebClient gitHubWebClient;

    public Flux<Repository> getAllRepositories(String org) {
        return Flux.deferContextual(ctx -> {
            AtomicInteger page = new AtomicInteger(1);
            return fetchRepositoriesPage(org, page.get())
                    .expand(list -> {
                        if (list.size() == 100) {
                            return fetchRepositoriesPage(org, page.incrementAndGet());
                        }
                        return Mono.empty();
                    });
        }).flatMap(Flux::fromIterable);
    }

    private Mono<java.util.List<Repository>> fetchRepositoriesPage(String org, int page) {
        log.info("Fetching repositories for org: {} page: {}", org, page);
        return gitHubWebClient.get()
                .uri("/orgs/{org}/repos?per_page=100&page={page}", org, page)
                .retrieve()
                .bodyToFlux(Repository.class)
                .collectList();
    }

    public Flux<User> getAllCollaborators(String owner, String repo) {
        return Flux.deferContextual(ctx -> {
            AtomicInteger page = new AtomicInteger(1);
            return fetchCollaboratorsPage(owner, repo, page.get())
                    .expand(list -> {
                        if (list.size() == 100) {
                            return fetchCollaboratorsPage(owner, repo, page.incrementAndGet());
                        }
                        return Mono.empty();
                    });
        }).flatMap(Flux::fromIterable);
    }

    private Mono<java.util.List<User>> fetchCollaboratorsPage(String owner, String repo, int page) {
        log.debug("Fetching collaborators for repo: {}/{} page: {}", owner, repo, page);
        return gitHubWebClient.get()
                .uri("/repos/{owner}/{repo}/collaborators?per_page=100&page={page}", owner, repo, page)
                .retrieve()
                .bodyToFlux(User.class)
                .collectList()
                .onErrorResume(org.springframework.web.reactive.function.client.WebClientResponseException.class, ex -> {
                    if (ex.getStatusCode().value() == 401) {
                        // Let Unauthorized bubble up to be handled by GlobalExceptionHandler
                        return Mono.<java.util.List<User>>error(ex);
                    }
                    
                    if (ex.getStatusCode().value() == 403) {
                        String rateLimitRemaining = ex.getHeaders() != null ? ex.getHeaders().getFirst("X-RateLimit-Remaining") : null;
                        if ("0".equals(rateLimitRemaining)) {
                            // Let Rate Limit error bubble up
                            return Mono.<java.util.List<User>>error(ex);
                        }
                        log.warn("Cannot fetch collaborators for repository {}/{} (Forbidden: likely missing push access). Skipping.", owner, repo);
                        return Mono.just(java.util.Collections.<User>emptyList());
                    }
                    
                    if (ex.getStatusCode().value() == 404) {
                        log.warn("Cannot fetch collaborators for repository {}/{} (Not Found). Skipping.", owner, repo);
                        return Mono.just(java.util.Collections.<User>emptyList());
                    }
                    
                    return Mono.<java.util.List<User>>error(ex);
                });
    }
}
