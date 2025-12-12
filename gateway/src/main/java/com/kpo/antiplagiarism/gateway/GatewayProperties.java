package com.kpo.antiplagiarism.gateway;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "gateway")
public class GatewayProperties {

    private String storageBaseUrl = "http://localhost:8081";
    private String analysisBaseUrl = "http://localhost:8082";

    public String getStorageBaseUrl() {
        return storageBaseUrl;
    }

    public void setStorageBaseUrl(String storageBaseUrl) {
        this.storageBaseUrl = storageBaseUrl;
    }

    public String getAnalysisBaseUrl() {
        return analysisBaseUrl;
    }

    public void setAnalysisBaseUrl(String analysisBaseUrl) {
        this.analysisBaseUrl = analysisBaseUrl;
    }
}
