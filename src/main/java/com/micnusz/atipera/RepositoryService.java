package com.micnusz.atipera;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
public class RepositoryService {

    private final RestClient restClient;

    public RepositoryService(
            RestClient.Builder builder,
            @Value("${github.api.url}")
            String githubApiUrl
    ) {
        this.restClient = builder
                .baseUrl(githubApiUrl)
                .build();
    }

    public List<RepositoryResponse> getRepositories(String username) {

        GithubResponse[] repositories = restClient.get()
                .uri("/users/{username}/repos", username)
                .retrieve()
                .onStatus(
                        status -> status.value() == 404,
                        (request, response) -> {
                            throw new UserNotFoundException(username);
                        })
                .body(GithubResponse[].class);

        if (repositories == null) {
            return Collections.emptyList();
        }

        return Arrays.stream(repositories)
                .filter(repository -> !repository.fork())
                .map(repository -> new RepositoryResponse(
                        repository.name(),
                        repository.owner().login(),
                        fetchBranches(
                                repository.owner().login(),
                                repository.name()
                        )
                ))
                .toList();
    }

    private List<BranchResponse> fetchBranches(String owner, String repository) {

        GithubBranchResponse[] branches = restClient.get()
                .uri("/repos/{owner}/{repository}/branches", owner, repository)
                .retrieve()
                .body(GithubBranchResponse[].class);

        if (branches == null) {
            return List.of();
        }

        return Arrays.stream(branches)
                .map(branch -> new BranchResponse(
                        branch.name(),
                        branch.commit().sha()
                ))
                .toList();
    }
}