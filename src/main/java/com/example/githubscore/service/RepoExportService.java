package com.example.githubscore.service;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.githubscore.model.Repository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
public class RepoExportService {

    private final ObjectMapper objectMapper;
    
    @Value("${app.export-path:./repos.json}")
    private String exportPath;

    public void exportToFile(List<Repository> repos) {
        try {
            objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
            objectMapper.writeValue(new java.io.File(exportPath), repos);
        } catch (IOException e) {
            throw new RuntimeException("Failed to export repos", e);
        }
    }
}
