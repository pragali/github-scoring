package com.example.githubscore.controller;

import com.example.githubscore.model.Repository;
import com.example.githubscore.service.RepoExportService;
import com.example.githubscore.service.RepoService;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/repos")
@RequiredArgsConstructor
public class RepoController {

    private final RepoService repoService;
    private final RepoExportService repoExportService;

    @GetMapping
    public Mono<List<Repository>> getRepos(
            @RequestParam String language,
            @RequestParam(name = "created_after") String createdAfter
    ) {
        return Mono.fromCallable(() -> repoService.getScoredRepositories(language, createdAfter))
                   .subscribeOn(Schedulers.boundedElastic());
    }
    
    @GetMapping("/export")
    public Mono<String> exportRepos(
            @RequestParam String language,
            @RequestParam(name = "created_after") String createdAfter
    ) {
        return Mono.fromCallable(() -> {
                    List<Repository> repos = repoService.getScoredRepositories(language, createdAfter);
                    repoExportService.exportToFile(repos);
                    return "Exported to " + System.getProperty("user.dir") + "/repos.json";
                })
                .subscribeOn(Schedulers.boundedElastic());
    }



}
