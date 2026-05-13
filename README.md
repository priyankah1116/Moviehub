# 🎬 MovieHub - Movie Recommendation System

A premium, full-stack movie recommendation system built with **Spring Boot 3** and **Vanilla JavaScript**. It features a "Netflix-inspired" design, JWT authentication, and a hybrid recommendation engine.

---

## 🚀 Quick Start

### 1. Prerequisites
Ensure you have the following installed:
*   **Java 17** or higher
*   **Maven 3.x**
*   **MySQL Server** (Running on port 3306)

### 2. Database Setup
1.  Create a database named `movie_db` in your MySQL server.
2.  Update the `src/main/resources/application.yml` file with your MySQL **username** and **password**.
    ```yaml
    spring:
      datasource:
        username: your_username
        password: your_password
    ```

### 3. Run the Application
Open your terminal in the project root directory and run:
```bash
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
```

### 4. Access the App
Once the logs show `Started MovieRecommendationSystemApplication`, open your browser at:
👉 **[http://localhost:8081](http://localhost:8081)**

---

## ✨ Key Features
*   **Hybrid Recommendations**: Personalized suggestions based on your ratings and similar users' behavior.
*   **Global Search**: Integrated with **OMDb API** to browse millions of movies.
*   **Watchlist**: Save your favorite movies for later.
*   **Secure Auth**: JWT-based stateless login and registration.
*   **Premium UI**: Dark-mode, glassmorphism design with cinematic transitions.

---

## 🛠️ Project Structure
*   `src/main/java`: Backend logic (Controllers, Services, Security).
*   `src/main/resources/static`: Frontend assets (HTML, CSS, JS).
*   `src/main/resources/application.yml`: Configuration for DB, JWT, and API keys.

---

## 🔑 Configuration
The app uses an OMDb API key for posters. You can find/update it in `application.yml`:
```yaml
app:
  omdb:
    api-key: 983f6e17
```