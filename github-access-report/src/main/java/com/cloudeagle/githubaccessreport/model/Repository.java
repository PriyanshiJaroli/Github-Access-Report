package com.cloudeagle.githubaccessreport.model;

public record Repository(
        long id,
        String name,
        String full_name,
        boolean privateRepo 
) {
}
