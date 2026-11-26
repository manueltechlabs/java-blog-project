package org.bytebounty.app.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

@Configuration
@Profile("!test")
public class DatabaseConfig {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DatabaseConfig.class);

    @Value("${spring.datasource.host}")
    private String host;

    @Value("${spring.datasource.port}")
    private String port;

    @Value("${spring.datasource.database}")
    private String database;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String mysqlPasswordFilePath;

    @Bean
    public DataSource dataSource() {
        log.info("*******************************************************");
        log.info("* DataSource Configuration:                           *");
        log.info("*******************************************************");
        log.info("Host: {}", host);
        log.info("Port: {}", port);
        log.info("Database: {}", database);
        log.info("Username: {}", username);
        log.info("PaswordFilePath: {}", mysqlPasswordFilePath);
        log.info("*******************************************************");

        String url = "jdbc:mysql://"+ host + ":" + port + "/" + ReadFile.readFile(database) + 
        "?createDatabaseIfNotExist=true&sessionVariables=sql_mode='NO_ENGINE_SUBSTITUTION'&jdbcCompliantTruncation=false";
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setUrl(url);
        dataSource.setUsername(ReadFile.readFile(username));
        dataSource.setPassword(ReadFile.readFile(mysqlPasswordFilePath));
        return dataSource;
    }
}
