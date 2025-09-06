package com.example.githubscore.client;


import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.githubscore.model.GitHubResponse;
import com.example.githubscore.model.Repository;

import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class GitHubClient {

    private final WebClient webClient;

    private static final int MAX_PAGES = 10;
    private static final int PAGE_SIZE = 100;

    private final Map<String, String> etagCache = new ConcurrentHashMap<>();

    public List<Repository> fetchRepositories(String language, String createdAfter) {
        List<Repository> allRepos = new ArrayList<>();

        for (int page = 1; page <= MAX_PAGES; page++) {
            final int currentPage = page; // ✅ effectively final
            final String urlKey = "language:" + language + "+created:>" + createdAfter + "&page=" + currentPage;

            final String etagHeader = etagCache.get(urlKey);

            ClientResponse response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search/repositories")
                            .queryParam("q", "language:" + language + "+created:>" + createdAfter)
                            .queryParam("per_page", PAGE_SIZE)
                            .queryParam("page", currentPage)
                            .build())
                    .headers(headers -> {
                        if (etagHeader != null) {
                            headers.set(HttpHeaders.IF_NONE_MATCH, etagHeader);
                        }
                    })
                    .exchange()
                    .subscribeOn(Schedulers.boundedElastic()) // ✅ offload blocking
                    .block();

            if (response == null) break;

            int status = response.statusCode().value();

            if (status == 304) {
                continue; // Not modified
            }

            if (status == 403 || status == 429) {
                String retryAfter = response.headers().asHttpHeaders().getFirst("Retry-After");
                String reset = response.headers().asHttpHeaders().getFirst("X-RateLimit-Reset");
                Duration wait = Duration.ofSeconds(60);
                try {
                    if (retryAfter != null) {
                        wait = Duration.ofSeconds(Long.parseLong(retryAfter));
                    } else if (reset != null) {
                        long resetEpoch = Long.parseLong(reset);
                        long now = Instant.now().getEpochSecond();
                        wait = Duration.ofSeconds(Math.max(5, resetEpoch - now));
                    }
                    Thread.sleep(wait.toMillis());
                } catch (InterruptedException ignored) {}
                page--;
                continue;
            }

            if (status >= 200 && status < 300) {
                String newEtag = response.headers().asHttpHeaders().getFirst(HttpHeaders.ETAG);
                if (newEtag != null) {
                    etagCache.put(urlKey, newEtag);
                }
                GitHubResponse body = response.bodyToMono(GitHubResponse.class)
                        .subscribeOn(Schedulers.boundedElastic()) // ✅ safe blocking
                        .block();
                if (body == null || body.getItems() == null || body.getItems().isEmpty()) break;
                allRepos.addAll(body.getItems());
            } else {
                String error = response.bodyToMono(String.class)
                        .subscribeOn(Schedulers.boundedElastic())
                        .blockOptional()
                        .orElse("Error");
                throw new RuntimeException("GitHub API error: " + status + " " + error);
            }
        }

        return allRepos;
    }
}
