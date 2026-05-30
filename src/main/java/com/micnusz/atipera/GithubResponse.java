package com.micnusz.atipera;

public record GithubResponse(String name, Owner owner, boolean fork) {

    public record Owner(String login) {
    }
}

