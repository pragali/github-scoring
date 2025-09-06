package com.example.githubscore.model;

import lombok.Data;
import java.util.List;

@Data
public class GitHubResponse {
    private int total_count;
    private boolean incomplete_results;
    private List<Repository> items;
}
