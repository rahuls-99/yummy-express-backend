# Yummy Express Backend

Backend REST API service for **Yummy Express**, built with **Java 17**, **Spring Boot**, **Spring Security (JWT)**, **Spring Data JPA**, and **MySQL**. It powers user authentication, menu browsing, cart management, and order placement for the Yummy Express platform.

## Project Overview
- **Authentication & User Profile:** Supports user registration, login via email or mobile number, JWT token generation/validation, and fetching the authenticated user profile (`/api/auth/...`).
- **Menu Management:** Exposes food catalog items with category, pricing, availability status, and item details (`/api/menu`).
- **Cart Operations:** Manages per-user cart items, quantity updates, item/cart clearing, and line/total price calculations (`/api/cart`).
- **Order Processing:** Converts cart items into persisted orders with delivery address and order status tracking (`/api/orders`).
- **Cross-Origin & Frontend Integration:** Configured with CORS support (`CorsConfig.java`) to allow requests from `https://yummy-express-aj.netlify.app` as well as local development origins.

## Tech Stack
- **Language:** Java 17
- **Framework:** Spring Boot (Web, Security, Data JPA)
- **Authentication:** JSON Web Tokens (JWT) with BCrypt password encoding
- **Database:** MySQL (`yummy_express_db`)
- **Build & Dependency Management:** Apache Maven (`mvn`, `./mvnw`, `.\mvnw.cmd`)

## Configuration Details
Configuration is managed in `src/main/resources/application.properties` and supports environment variable overrides for deployment:

```properties
spring.application.name=yummy-express-backend

server.port=${PORT:8080}

spring.datasource.url=${SPRING_DATASOURCE_URL:jdbc:mysql://localhost:3306/yummy_express_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME:root}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD:YOUR_DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true

jwt.secret=${JWT_SECRET:YOUR_JWT_SECRET_KEY}
jwt.expiration=${JWT_EXPIRATION:86400000}
jwt.expiration-ms=${JWT_EXPIRATION:86400000}
