package com.example.githubscore.service;

import com.example.githubscore.client.GitHubClient;

import lombok.extern.slf4j.Slf4j;
import com.example.githubscore.model.Repository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RepoService {

    private final GitHubClient gitHubClient;
    private final PopularityScorer scorer;

    public List<Repository> getScoredRepositories(String language, String createdAfter) {
    	log.info("Fetching repos for language={} created_after={}", language, createdAfter);
        List<Repository> repos = gitHubClient.fetchRepositories(language, createdAfter);
        log.info("Fetched {} repos", repos.size());
        repos.forEach(scorer::applyScore);
        
        double avgScore = repos.stream().mapToDouble(Repository::getPopularityScore).average().orElse(0);
        log.info("Calculated scores. Avg score={}, Top score={}", avgScore,
                 repos.stream().mapToDouble(Repository::getPopularityScore).max().orElse(0));

        return repos.stream()
                .sorted(Comparator.comparingDouble(Repository::getPopularityScore).reversed())
                .toList();
    }
}
