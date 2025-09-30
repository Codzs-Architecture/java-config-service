# Config Server Repository

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT) ![GitHub issues](https://img.shields.io/github/issues/khaitan-nitin/java-config-service)


Welcome to the Config Server Repository! This repository contains the source code for a configuration server written in Spring Boot and Java that uses GitHub as its config source. The Config Server is designed to centralize and manage application configurations, making it easy to maintain and update configurations across multiple services.

## Table of Contents
* [Features](#features)
* [Getting Started](#getting-started)
  * [Prerequisites](#prerequisites)
  * [Setup](#setup) 
* [Usage](#usage) 
* [Supported Configuration Sources](#supported-configuration-sources)
  * [GitHub](#github)
  * [Database](#database)
  * [Redis](#redis)
  * [MongoDB](#mongodb)
* [Swagger](#swagger)
* [Configuration](#configuration)
* [Contributing](#contributing)
* [License](#license)

## Features
* Centralized configuration management using Spring Cloud Config. 
* Utilizes GitHub as the remote configuration source for easy versioning and collaboration. 
* Seamless integration with Spring Boot applications. 
* Scalable and flexible configuration architecture.
  
## Getting Started
  Follow these instructions to get the Config Server up and running on your local development environment.

### Prerequisites
Make sure you have the following installed:

* Java Development Kit (JDK) 17 or later
* Maven
* Git
* MySql
* Redis
* MongoDB (optional, for MongoDB config source)
* Kafka

### Setup
1.  Copy all the 3 repositories to your local machine in the same folder.
2.  Clone the `sample config repository` to your local machine:
    ```
    git clone https://github.com/khaitan-nitin/java-codzs-config.git
    cd java-codzs-config
    ```
3.  Clone the `sample keys repository` to your local machine:
    ```
    git clone https://github.com/khaitan-nitin/java-codzs-resource.git
    cd java-codzs-resource
    ```
4.  Clone the `config server repository` to your local machine:
    ```
    git clone https://github.com/khaitan-nitin/java-config-service.git
    cd java-config-service
    ```
5.  Build the `config server project` using Maven:
    ```
    mvn clean install
    ```
6.  Set up the `config server database` in mysql using the script below (change the values as per your environment):
    ```
    mvn clean flyway:migrate -Dflyway.user=root -Dflyway.password=Testing@123 -Dflyway.schemas=configuration -Dflyway.url=jdbc:mysql://127.0.0.1:3306/configuration
    ```
7.  Run the Config Server:
    ```
    java -Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=4002 -Dspring.profiles.active=local,redis,git,mongodb -Dadmin.client.url=https://local.codzs.com:5001 -Dadmin.client.password=password -Dmanagement.server.base.url=https://local.codzs.com:6002 -Dconfig.redis.host=localhost -Dconfig.redis.port=6379 -Dconfig.mongodb.host=localhost -Dconfig.mongodb.port=27017 -Dconfig.mongodb.database=codzs_config_local -Dconfig.password=password -Dkeystore.location=file:///Users/nitinkhaitan/Nitin/Code/codzs/java/java-microserivce-project/java-codzs-resource/local/server.jks -Dkeystore.alias=local.codzs -Dkeystore.password=letmein -Dserver.ssl.keystore=/Users/nitinkhaitan/Nitin/Code/codzs/java/java-microserivce-project/java-codzs-resource/local/local.codzs.com.p12 -Dserver.ssl.password=localpassword -Dspring.flyway.validate-on-migrate=false -jar target/java-config-service.jar
    ```
    // -Dconfig.mysql.host=127.0.0.1 -Dconfig.mysql.port=3306 -Dconfig.mysql.username=root -Dconfig.mysql.password=Testing@123
    * `spring.profiles.active`: current active profile as per the environment
    * `admin.client.url`: Admin server base URL
    * `admin.client.password`: Admin server password
    * `management.server.base.url`: Management server base URL
    * `config.redis.host`: Config server redis database host
    * `config.redis.port`: Config server redis database port
    * `config.mysql.host`: Config server mysql database host
    * `config.mysql.port`: Config server mysql database port
    * `config.mysql.username`: Config server mysql database username
    * `config.mysql.password`: Config server mysql database password
    * `config.mongodb.host`: Config server mongodb database host
    * `config.mongodb.port`: Config server mongodb database port
    * `config.mongodb.database`: Config server mongodb database name
    * `config.password`: Config server's password
    * `keystore.location`: Path to the key store file
    * `keystore.alias`: Key store alias (used to encrypt/decrypt the password)
    * `keystore.password`: Key store password
    * `server.ssl.keystore`: Path to the ssl key store file
    * `server.ssl.password`: SSL Key store password
    
    To configure IDE, do the below entry in the environment variable in the IDE (and change the values as per your environment):
    ```
    -Dspring.profiles.active=local
    
    admin.client.url=https://local.codzs.com:5001; admin.client.password=password; management.server.base.url=https://local.codzs.com:6002; config.mysql.host=127.0.0.1; config.mysql.port=3306; config.mysql.username=root; config.mysql.password=Testing@123; config.redis.host=localhost; config.redis.port=6379; config.password=password; keystore.location=file:////Users/nitinkhaitan/Nitin/Code/codzs/java/java-microserivce-project/java-codzs-resource/local/server.jks; keystore.alias=local.codzs; keystore.password=letmein; server.ssl.keystore=/Users/nitinkhaitan/Nitin/Code/codzs/java/java-codzs-resource/local/local.codzs.com.p12; server.ssl.password=localpassword
    ```

8.  Set up the Admin Server using the instructions in the Admin Server repository README. using the link: https://github.com/khaitan-nitin/java-admin-service.git

By default, the Config Server will run on port `5002`. Local url to access admin server is `https://local.codzs.com:5002`. Admin port is configured as `6002`.

## Usage
To use the Config Server in your Spring Boot application, you need to configure your application to connect to this server.

1.  In your Spring Boot application (i.e. - Resource Server), add the following dependency to your pom.xml:
xml
    ```
    <!-- Add Spring Cloud Config Client -->
    <dependency>
        <groupId>com.codzs</groupId>
        <artifactId>config-client-service</artifactId>
    </dependency>
    ```
2.  In your application's `bootstrap.yml` or `bootstrap.properties`, configure the Config Server's location:
yaml
   ```
   spring:
        # Start: Spring Config Client
        config:
            import: optional:configserver:https://local.codzs.com:5002
            cloud:
                config:
                    profile: ${spring.profiles.active}
                    label: main
                    username: config-service-user
                    password: ${config.password}
        # End: Spring Config Client
   ```
3.  Customize the `Config Server settings` and `configuration sources` according to your needs.

## Supported Configuration Sources
### Github
The Config Server supports GitHub as a remote configuration source. It has been defined in order 1 in `application-config-service.yml`. To use GitHub as a configuration source, we have created a sample repository with the following structure:
https://github.com/khaitan-nitin/java-codzs-config.git
It has:
* a root level `application.yml` file
  * multiple variant files for different environments can be created in parallel to it, i.e. - `application-<environment>.yml`
* one or more domain specific folders, i.e. - `management-domain`:
  * it will have folder(s) specific to a repository or a service name, `java-admin-service`
  * it will have a root level `application.yml` file
    * multiple variant files for different environments can be created in parallel to it, i.e. - `application-<environment>.yml`
The rules to read the configuration from the repository is defined in `application-config-service.yml`

### Database
The Config Server supports MySQL as a remote configuration source. It has been defined in order 2 in `application-config-service.yml`. To use MySQL as a configuration source, we have created a sample database with the following structure:
```
CREATE TABLE PROPERTIES (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    PROP_KEY varchar(100) NOT NULL,
    VALUE varchar(100) NOT NULL,
    APPLICATION varchar(100) NOT NULL,
    PROFILE varchar(100) NOT NULL,
    LABEL varchar(100) NOT NULL,
    CREATED_ON timestamp DEFAULT CURRENT_TIMESTAMP NOT NULL
);
```
The query to read the configuration from the database is defined in `application-config-service.yml`.

Below is a sample insert query for the database:
```
insert into PROPERTIES (PROP_KEY, VALUE, APPLICATION, PROFILE, LABEL) values ('configA', 'Config A', 'java-admin-service', 'dev', 'main');
insert into PROPERTIES (PROP_KEY, VALUE, APPLICATION, PROFILE, LABEL) values ('configB', 'Config B - Dev', 'java-admin-service', 'dev', 'main');
insert into PROPERTIES (PROP_KEY, VALUE, APPLICATION, PROFILE, LABEL) values ('configC', 'Config C - Default1', 'java-admin-service', NULL, 'main');
```

### Redis
The Config Server supports Redis as a remote configuration source. It has been defined in order 3 in `application-config-service.yml`

### MongoDB
The Config Server supports MongoDB as a remote configuration source. It has been defined in order 4 in `application-config-service.yml`. To use MongoDB as a configuration source, we have created a sample database with the following structure:

```javascript
// Collection: param
{
  "_id": ObjectId("..."),
  "key": "configA",
  "value": "Config A",
  "type": "string",
  "application": "java-admin-service",
  "profile": "dev",
  "label": "main",
  "createdOn": ISODate("2025-01-01T00:00:00.000Z")
}
```

**MongoDB Setup:**
1. **Enable MongoDB Profile**: Add `mongodb` to active profiles in `application.yml`
2. **Configuration Properties**: Set `config.mongodb.host`, `config.mongodb.port`, and `config.mongodb.database` in your configuration
3. **Sample Data**: The MongoDB data initializer will automatically create sample configuration properties on first startup
4. **Connection Validation**: MongoDB connection is validated at startup and logged

**Sample MongoDB Documents:**
```javascript
// Insert sample configuration documents
db.param.insertMany([
  {
    "key": "sample.property",
    "value": "mongodb-value",
    "type": "string",
    "application": "java-config-service",
    "profile": "local",
    "label": "main",
    "createdOn": new Date()
  },
  {
    "key": "database.type",
    "value": "mongodb",
    "type": "string",
    "application": "java-config-service",
    "profile": "local",
    "label": "main",
    "createdOn": new Date()
  }
]);
```


## Swagger
Swagger is a set of open-source tools built around the OpenAPI Specification that can help you design, build, document and consume REST APIs. The url for the swagger is: https://local.codzs.com:6002/management/swagger-ui/index.html

## Configuration
The Config Server can be customized to suit various requirements. You can modify the following files and settings:

* `application.yml`: Basic Config Server settings.
* `application-admin.yml`: Admin Server, management endpoints, and Swagger settings.
* `application-config-service.yml`: Config Server rules and database settings.
* `application-keystore.yml`: Config Server keystore and SSL settings.

For more advanced customization and features, refer to the Spring Cloud Config documentation.

## Contributing
We welcome contributions from the community! If you want to contribute to this project, please follow these steps:

* Fork the repository.
* Create a new branch for your changes.
* Make your changes and commit them with descriptive commit messages.
* Push your changes to your forked repository.
* Create a pull request, detailing the changes you made.

We appreciate your contributions, whether it's bug fixes, new features, or documentation improvements.

## License
This project is licensed under the MIT License - see the LICENSE file for details.
