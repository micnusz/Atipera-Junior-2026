package com.micnusz.atipera;

public record GithubBranchResponse(String name, Commit commit) {

    public record Commit(String sha) {
    }
}
