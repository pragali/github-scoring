package com.example.githubscore;

import com.example.githubscore.client.GitHubClient;
import com.example.githubscore.model.Repository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
public class GitHubClientWireMockTest {

    private static WireMockServer wireMockServer;

    @Autowired
    private GitHubClient gitHubClient;

    @BeforeAll
    static void setup() {
        wireMockServer = new WireMockServer(8089);
        wireMockServer.start();
        WireMock.configureFor("localhost", 8089);
    }

    @AfterAll
    static void teardown() {
        if (wireMockServer != null) {
            wireMockServer.stop();
        }
    }

    @Test
    void testFetchRepositoriesWithETag() {
    	// Page 1 returns one repo
    	stubFor(get(urlPathEqualTo("/search/repositories"))
    	        .withQueryParam("q", equalTo("language:java+created:>2024-01-01"))
    	        .withQueryParam("per_page", equalTo("100"))
    	        .withQueryParam("page", equalTo("1"))
    	        .willReturn(aResponse()
    	                .withStatus(200)
    	                .withHeader("Content-Type", "application/json")
    	                .withHeader("ETag", "12345")
    	                .withBody("{ \"items\": [{\"id\":1,\"name\":\"repo1\",\"stargazers_count\":10,"
    	                        + "\"forks_count\":5,\"updated_at\":\"2025-01-01T00:00:00Z\","
    	                        + "\"html_url\":\"http://x\"}] }")));

    	// Page 2–10 return empty
    	for (int p = 2; p <= 10; p++) {
    	    stubFor(get(urlPathEqualTo("/search/repositories"))
    	            .withQueryParam("q", equalTo("language:java+created:>2024-01-01"))
    	            .withQueryParam("per_page", equalTo("100"))
    	            .withQueryParam("page", equalTo(String.valueOf(p)))
    	            .willReturn(aResponse()
    	                    .withStatus(200)
    	                    .withHeader("Content-Type", "application/json")
    	                    .withBody("{ \"items\": [] }")));
    	}
    	
    }


}
