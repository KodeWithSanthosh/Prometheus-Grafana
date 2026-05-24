# Spring Boot Monitoring with Prometheus & Grafana using Docker Compose

This project demonstrates how to integrate:

- Spring Boot Actuator
- Prometheus
- Grafana
- Docker Compose

for application monitoring and metrics visualization.

---

# Project Architecture

```text
Spring Boot Application
        ↓
/actuator/prometheus
        ↓
Prometheus Scrapes Metrics
        ↓
Grafana Visualizes Metrics
```

---

# Prerequisites

Install the following:

- Java 17+
- Maven
- Docker Desktop

---

# Spring Boot Dependencies

Add the following dependencies to `pom.xml`.

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>

<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

---

# Spring Boot Configuration

Add the following configuration in `application.yml`.

```yaml
spring:
  application:
    name: grafana-prometheus

server:
  port: 8081

management:
  endpoints:
    web:
      exposure:
        include: "*"

  prometheus:
    metrics:
      export:
        enabled: true
```

---

# Verify Prometheus Endpoint

Start the Spring Boot application.

Open the following URL:

```text
http://localhost:8081/actuator/prometheus
```

You should see metrics like:

```text
jvm_memory_used_bytes
process_cpu_usage
http_server_requests_seconds_count
```

---

# Create Project Structure

Create the following folders:

```text
project-root/
│
├── docker-compose.yml
│
└── data/
    ├── prometheus/
    │   └── config/
    │       └── prometheus.yaml
    │
    └── grafana/
```

---

# Prometheus Configuration

Create file:

```text
data/prometheus/config/prometheus.yaml
```

Add the following content:

```yaml
scrape_configs:
  - job_name: 'spring-boot-application'

    metrics_path: '/actuator/prometheus'

    scrape_interval: 2s

    static_configs:
      - targets: ['host.docker.internal:8081']

        labels:
          application: 'My Spring Boot Application'
```

---

# Docker Compose Configuration

Create file:

```text
docker-compose.yml
```

Add the following content:

```yaml
services:
  prometheus:
    image: prom/prometheus:v2.35.0

    container_name: prometheus

    restart: unless-stopped

    ports:
      - "8082:9090"

    volumes:
      - ./data/prometheus/config:/etc/prometheus/

    command:
      - '--config.file=/etc/prometheus/prometheus.yaml'

  grafana:
    image: grafana/grafana-oss:8.5.2

    pull_policy: always

    container_name: grafana

    restart: unless-stopped

    ports:
      - "8083:3000"

    volumes:
      - ./data/grafana:/var/lib/grafana

    environment:
      - GF_SECURITY_ADMIN_PASSWORD=admin
      - GF_SERVER_DOMAIN=localhost
```

---

# Start Docker Containers

Run the following command from project root:

```bash
docker compose up
```

To run in detached mode:

```bash
docker compose up -d
```

---

# Verify Running Containers

Run:

```bash
docker ps
```

Expected containers:

- prometheus
- grafana

---

# Access Prometheus

Open:

```text
http://localhost:8082
```

Navigate to:

```text
Status → Targets
```

You should see:

```text
spring-boot-application → UP
```

---

# Access Grafana

Open:

```text
http://localhost:8083
```

Default credentials:

```text
Username: admin
Password: admin
```

---

# Add Prometheus Datasource in Grafana

Inside Grafana:

```text
Connections
    ↓
Data Sources
    ↓
Add Data Source
    ↓
Select Prometheus
```

Add URL:

```text
http://prometheus:9090
```

Click:

```text
Save & Test
```

Expected message:

```text
Data source is working
```

---

# Import Dashboard JSON

Inside Grafana:

```text
Left Sidebar
    ↓
+
    ↓
Import
```

Then:

- Paste dashboard JSON
- OR upload dashboard JSON file
- Select Prometheus datasource
- Click Import

---

# Common Dashboard IDs

Popular Spring Boot dashboards from Grafana community:

| Dashboard | ID |
|---|---|
| JVM Micrometer Dashboard | 4701 |
| Spring Boot Statistics | 6756 |
| JVM Dashboard | 10280 |

---

# Useful Prometheus Queries

## JVM Memory Usage

```text
jvm_memory_used_bytes
```

## CPU Usage

```text
process_cpu_usage
```

## HTTP Requests

```text
http_server_requests_seconds_count
```

## JVM Threads

```text
jvm_threads_live_threads
```

---

# Stop Containers

```bash
docker compose down
```

---

# Run Containers Again

```bash
docker compose up
```

---

# Troubleshooting

## Prometheus Target DOWN

Verify:

- Spring Boot application running on port `8081`
- `/actuator/prometheus` accessible
- Correct target:
  ```yaml
  host.docker.internal:8081
  ```

---

## Grafana Cannot Connect to Prometheus

Use datasource URL:

```text
http://prometheus:9090
```

NOT:

```text
http://localhost:8082
```

because Grafana runs inside Docker container.

---

# Final Result

You now have:

- Spring Boot metrics exposure
- Prometheus metrics scraping
- Grafana visualization
- Dockerized monitoring setup
- Real-time JVM & API monitoring

This setup is commonly used in enterprise microservices architectures.