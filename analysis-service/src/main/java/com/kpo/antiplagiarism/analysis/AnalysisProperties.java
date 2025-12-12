package com.kpo.antiplagiarism.analysis;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "analysis")
public class AnalysisProperties {

    private boolean wordCloudEnabled = true;

    private int wordCloudMaxWords = 30;

    private String quickChartBaseUrl = "https://quickchart.io/wordcloud";

    public boolean isWordCloudEnabled() {
        return wordCloudEnabled;
    }

    public void setWordCloudEnabled(boolean wordCloudEnabled) {
        this.wordCloudEnabled = wordCloudEnabled;
    }

    public int getWordCloudMaxWords() {
        return wordCloudMaxWords;
    }

    public void setWordCloudMaxWords(int wordCloudMaxWords) {
        this.wordCloudMaxWords = wordCloudMaxWords;
    }

    public String getQuickChartBaseUrl() {
        return quickChartBaseUrl;
    }

    public void setQuickChartBaseUrl(String quickChartBaseUrl) {
        this.quickChartBaseUrl = quickChartBaseUrl;
    }
}
