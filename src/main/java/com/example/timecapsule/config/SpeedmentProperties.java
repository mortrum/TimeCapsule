package com.example.timecapsule.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.speedment")
public class SpeedmentProperties {
    private String ip;
    private int port;
    private String dbms;
    private String schema;
    private String username;
    private String password;

    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }

    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }

    public String getDbms() { return dbms; }
    public void setDbms(String dbms) { this.dbms = dbms; }

    public String getSchema() { return schema; }
    public void setSchema(String schema) { this.schema = schema; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}