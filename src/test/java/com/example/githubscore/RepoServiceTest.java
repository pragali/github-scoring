package com.example.githubscore;

import com.example.githubscore.model.Repository;
import com.example.githubscore.service.PopularityScorer;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class RepoServiceTest {

    @Test
    void testPopularityScoreRecentRepoHigher() {
        Repository oldRepo = new Repository();
        oldRepo.setStars(100);
        oldRepo.setForks(50);
        oldRepo.setUpdatedAt(OffsetDateTime.now().minusDays(400).toString());

        Repository newRepo = new Repository();
        newRepo.setStars(100);
        newRepo.setForks(50);
        newRepo.setUpdatedAt(OffsetDateTime.now().minusDays(10).toString());

        PopularityScorer scorer = new PopularityScorer();
        scorer.applyScore(oldRepo);
        scorer.applyScore(newRepo);

        assertTrue(newRepo.getPopularityScore() > oldRepo.getPopularityScore());
    }

    @Test
    void testPopularityScoreStarsMatterMore() {
        Repository lessStarred = new Repository();
        lessStarred.setStars(50);
        lessStarred.setForks(20);
        lessStarred.setUpdatedAt(OffsetDateTime.now().minusDays(5).toString());

        Repository moreStarred = new Repository();
        moreStarred.setStars(200);
        moreStarred.setForks(20);
        moreStarred.setUpdatedAt(OffsetDateTime.now().minusDays(5).toString());

        PopularityScorer scorer = new PopularityScorer();
        scorer.applyScore(lessStarred);
        scorer.applyScore(moreStarred);

        assertTrue(moreStarred.getPopularityScore() > lessStarred.getPopularityScore());
    }
}
