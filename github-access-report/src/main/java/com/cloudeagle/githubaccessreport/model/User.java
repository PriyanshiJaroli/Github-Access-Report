package com.cloudeagle.githubaccessreport.model;

public record User(
        long id,
        String login,
        String type,
        boolean site_admin
) {
}
