package com.ai.cloud.common.kafka.schema;

/**
 * Schema注册配置类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class SchemaRegistryConfig {

    private boolean enabled = false;
    private String url = "http://localhost:8081";
    private String subjectNamingStrategy = "topic.name"; // topic.name or topic.record.name
    private boolean autoRegisterSchemas = true;
    private boolean useLatestVersion = false;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getSubjectNamingStrategy() {
        return subjectNamingStrategy;
    }

    public void setSubjectNamingStrategy(String subjectNamingStrategy) {
        this.subjectNamingStrategy = subjectNamingStrategy;
    }

    public boolean isAutoRegisterSchemas() {
        return autoRegisterSchemas;
    }

    public void setAutoRegisterSchemas(boolean autoRegisterSchemas) {
        this.autoRegisterSchemas = autoRegisterSchemas;
    }

    public boolean isUseLatestVersion() {
        return useLatestVersion;
    }

    public void setUseLatestVersion(boolean useLatestVersion) {
        this.useLatestVersion = useLatestVersion;
    }
}
