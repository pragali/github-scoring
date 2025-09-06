package com.example.githubscore.service;

import com.example.githubscore.model.Repository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;

@Component
public class PopularityScorer {

    public void applyScore(Repository repo) {
        int stars = repo.getStars();
        int forks = repo.getForks();

        long daysSinceUpdate = 365;
        try {
            OffsetDateTime lastUpdate = OffsetDateTime.parse(repo.getUpdatedAt());
            daysSinceUpdate = ChronoUnit.DAYS.between(lastUpdate.toLocalDate(), LocalDate.now());
        } catch (Exception ignored) {}

        double recencyFactor = Math.max(0, (365.0 - daysSinceUpdate) / 365.0);
        double score = (stars * 0.6) + (forks * 0.3) + (recencyFactor * 100 * 0.1);
        repo.setPopularityScore(score);
    }
}
