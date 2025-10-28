# Performance Test Suite (Gatling)

This project contains the Load and Stress tests for the [api-estoque](https://github.com/lucas-ribeiro-silva/api-estoque) application. It is designed to simulate concurrent user activity and measure the API's response time, throughput, and stability under heavy load.

---

## 🚀 Key Features & Engineering Focus

* **Performance Engineering:** Focuses on non-functional requirements (NFRs) such as response time, concurrency, and stability.
* **Gatling / Scala:** Uses the modern, code-centric **Gatling** framework, running on the JVM via **Scala**, which is highly efficient for generating high load.
* **Dynamic Scenarios:** Implements a complex, stateful scenario where each virtual user:
    1.  Creates a unique `Product` (to ensure individual stock).
    2.  Creates a unique `Customer` (to avoid data integrity errors).
    3.  Creates a `POST /orders` (the heavy-duty, transactional endpoint).
* **Robust Load Model:** Uses the **Ramp-Up** load model (`rampUsers`) to gradually increase the load, allowing for the accurate measurement of performance degradation.
* **Comprehensive Reporting:** Generates detailed, interactive HTML reports for quick analysis of key metrics (p95, p99, throughput).

---

## 🛠️ Technology Stack

* **Scala** (Scripting Language for Gatling)
* **Java 17** (JVM Base)
* **Gatling 3.x** (Performance Testing Engine)
* **Maven** (Build and execution)

---

## 🚦 How to Run the Tests

### Prerequisites

**1. The `api-estoque` Server MUST Be Running!**

* **Database:** Start the PostgreSQL container (`docker-compose up -d`) in the `api-estoque` directory.
* **API:** Run the Spring Boot application (e.g., `.\mvnw.cmd spring-boot:run` or via IntelliJ).

### Running the Load Test

1.  **Clone the repository:**
    ```bash
    git clone [https://github.com/lucas-ribeiro-silva/gatling-performance-tests.git](https://github.com/lucas-ribeiro-silva/gatling-performance-tests.git)
    cd gatling-performance-tests
    ```
2.  **Execute the Load Test:**
    (This command targets the `OrderLoadTest.scala` simulation)
    ```bash
    mvn gatling:test -Dgatling.simulationClass=com.lucasribeiro.performance.OrderLoadTest
    ```

### 📈 Simulation Details (`OrderLoadTest.scala`)

| Parameter | Value | Description |
| :--- | :--- | :--- |
| **Load Model** | `rampUsers(50).during(30.seconds)` | Gradually injects 50 virtual users over a 30-second ramp-up period. |
| **Endpoint Tested** | `POST /api/orders` | Tests the most complex, transactional endpoint. |
| **Assertion** | `successfulRequests.percent.is(100.0)` | Ensures zero errors during the load test. |

### 📊 Accessing Reports

After the test finishes, the terminal will provide a path to the HTML report.

* Find the line: `Please open the following file: .../gatling-performance-tests/target/gatling/.../index.html`
* Open the file in your browser to view the p95, throughput, and error rate analysis.

---

## 👨‍💻 Author

* **Lucas Ribeiro Silva**
* [LinkedIn](https://linkedin.com/in/dev-lucasribeirosilva)
* [GitHub](https://github.com/lucas-ribeiro-silva)