package com.cloudeagle.githubaccessreport.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record AccessReportResponse(
        String organization,
        List<UserAccess> accessReports
) {
    public record UserAccess(
            String user,
            List<String> repositories
    ) {}
}
