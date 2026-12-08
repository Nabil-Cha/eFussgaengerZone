[README (1).md](https://github.com/user-attachments/files/36014150/README.1.md)
# eFußgängerZone – Digital Shopping District

![Java](https://img.shields.io/badge/Java-ED8B00?logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-6DB33F?logo=springboot&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-C71A36?logo=apachemaven&logoColor=white) ![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white) ![AWS](https://img.shields.io/badge/AWS-232F3E?logo=amazonwebservices&logoColor=white) ![GitLab CI/CD](https://img.shields.io/badge/GitLab%20CI%2FCD-FC6D26?logo=gitlab&logoColor=white)

## Overview

**eFußgängerZone** is a Java-based web application that brings the concept of a physical pedestrian shopping district into a digital environment. It connects customers with local shops through a searchable directory, configurable shop profiles, appointment scheduling and video-messaging contact options.

The platform provides shop owners with a dedicated management dashboard for maintaining their shop information, managing availability and appointments, and reviewing business analytics. Its architecture separates business logic from web presentation and technical infrastructure, while a container-based CI/CD pipeline supports automated delivery to AWS.

## Table of Contents

- [Project objectives](#project-objectives)
- [Key features](#key-features)
- [User workflows](#user-workflows)
- [Technology stack](#technology-stack)
- [Software architecture](#software-architecture)
- [Project structure](#project-structure)
- [DevOps and cloud deployment](#devops-and-cloud-deployment)
- [Getting started](#getting-started)
- [Testing and build](#testing-and-build)
- [Extensibility](#extensibility)
- [Contributors](#contributors)

## Project objectives

- Make local shops discoverable through a centralized digital directory.
- Simplify communication between customers and shop owners through configurable messenger options.
- Enable appointment booking based on shop availability and appointment duration.
- Give owners a central interface for managing shop settings, bookings and profile information.
- Maintain a modular codebase through separation of concerns and framework-independent business logic.
- Support repeatable builds, automated testing and container-based cloud deployment.

## Key features

| Module | Documented capabilities |
| --- | --- |
| Shop discovery | Search shops, filter by categories or tags, view shop details, opening hours and available services. |
| User management | Owner registration, authentication, password validation and profile management. |
| Shop management | Shop registration and CRUD operations, descriptions, tags, opening hours and communication settings. |
| Appointment scheduling | Select date and time, manage availability, configure appointment duration and complete bookings. |
| Owner dashboard | Manage appointments and shop settings; filter appointments by past, today and upcoming. |
| Messenger integration | Configure and select communication channels such as Zoom, WhatsApp and Skype; Telegram is also shown in the appointment demonstration. |
| Reporting and analytics | Performance indicators, customer analytics and appointment trends are part of the documented demonstration scope. |
| DevOps | Docker containerization, GitLab CI/CD, Amazon ECR and AWS deployment. |

### Shop discovery and management

Customers can browse a list of shops, search for relevant businesses and use tags to narrow down results. Individual shop details provide information about the business, its opening hours and communication services.

Shop owners can register and maintain their shop profiles, including the shop name, description, tags, available communication channels, bookable weekdays, time ranges and appointment duration in minutes.

### Appointment booking and availability

The booking workflow connects the customer's preferred appointment time with the shop's configured availability. The documented functionality includes real-time booking and availability management, duration-based scheduling and appointment filtering.

The owner interface displays appointments with the date, time, customer and contact information, alongside an appointment removal control. Owners can filter the list to focus on previous, current-day or upcoming appointments.

### Authentication and owner dashboard

The application includes an owner registration and login workflow, password validation and user profile management. The dashboard centralizes shop configuration and appointments. Reporting and analytics are described in the project demonstration; the precise metric definitions and implementation are not established by the available documentation.

### Video-messenger integration

The platform lets shops specify supported communication channels and customers select a messenger when booking. The documented integration concerns contact and booking workflows; it does not establish that the application hosts its own video calls or implements native messenger APIs.

## User workflows

### Customer journey

```mermaid
flowchart TD
    A[Browse shop directory] --> B[Search or filter by tags]
    B --> C[View shop details and services]
    C --> D[Select available date and time]
    D --> E[Choose communication channel]
    E --> F[Complete appointment booking]
```

### Shop owner journey

```mermaid
flowchart TD
    A[Register or sign in] --> B[Owner dashboard]
    B --> C[Manage shop information]
    B --> D[Configure opening hours and availability]
    B --> E[Review and filter appointments]
    B --> F[Manage profile]
    B --> G[Review documented analytics]
```

## Technology stack

| Area | Technology |
| --- | --- |
| Programming language | Java |
| Backend | Spring Boot |
| Web presentation | Spring MVC, Mustache templates, HTML, CSS |
| Build and dependency management | Apache Maven, Maven Wrapper |
| Configuration | YAML, Spring profiles |
| Architecture | Hexagonal Architecture (Ports and Adapters), MVC, DTOs |
| Design documentation | UML / PlantUML diagrams |
| Containerization | Docker |
| Continuous integration and delivery | GitLab CI/CD |
| Container registry | Amazon Elastic Container Registry (ECR) |
| Cloud deployment | AWS / App Runner (as documented in the project presentation) |
| Version control | Git |

**Java compatibility:** The project presentation lists Java 19, whereas the technical setup documentation specifies Java 21. Check the Java version configured in `pom.xml` before building; the local setup below follows the documented Java 21 configuration.

## Software architecture

The application follows **Hexagonal Architecture**, also known as Ports and Adapters. The domain forms the application core, while web presentation and technical implementations are kept in separate adapter packages.

```mermaid
flowchart TB
    Browser[Web browser] --> Views
    subgraph Inbound[Inbound adapter]
        Views[Views: MVC controllers, DTOs, Mustache]
    end
    subgraph Core[Application core]
        UseCases[Domain use cases]
        Models[Domain models]
        Ports[Domain interfaces / ports]
        UseCases --> Models
        UseCases --> Ports
    end
    Views --> UseCases
    subgraph Outbound[Technical adapters]
        Adapters[Repository and service implementations]
    end
    Adapters -. implements .-> Ports
    Adapters --> Infra[Persistence and external services]
```

### Domain layer

The `domain` package contains the core business rules and abstractions. It is designed to avoid dependencies on technical frameworks.

- `domain/model`: domain entities and value objects, such as shops, owners and appointments.
- `domain/usecase`: business processes, such as registration and appointment booking; depends on domain models and domain abstractions rather than concrete infrastructure.

### Adapter layer

The `adapter` package provides concrete implementations of domain interfaces. Its responsibilities include repository implementations, persistence, technical service integrations and authentication-related components such as password validators. Different implementations can be introduced behind the same domain interfaces without redesigning business rules.

### Views layer

The `views` package handles web interaction using MVC controllers, data transfer objects and server-side rendering. Controllers coordinate application use cases, DTOs prepare presentation data, and Mustache templates render HTML responses. CSS and images are served as static resources.

### Architectural benefits

- Separation of business logic and technical concerns.
- Replaceable infrastructure through interfaces.
- Independently testable domain logic.
- Easier maintenance and extension of the application.

## Project structure

```text
.
├── mvnw
├── mvnw.cmd
├── pom.xml
├── uml/
├── src/
│   ├── main/
│   │   ├── java/de/hda/fbi/efussgaengerzone/
│   │   │   ├── EfussgaengerzoneApplication.java
│   │   │   ├── adapter/
│   │   │   ├── domain/
│   │   │   │   ├── model/
│   │   │   │   └── usecase/
│   │   │   └── views/
│   │   │       └── dto/
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/
│   │       │   └── images/
│   │       ├── templates/
│   │       └── application.yml
│   └── test/java/de/hda/fbi/efussgaengerzone/
└── target/  (generated by Maven)
```

The package path is retained exactly as required by the Java source. `pom.xml` defines dependencies and build configuration; the Maven Wrapper allows builds without a separately installed Maven distribution. `target/` contains generated compilation and packaging output and should not be committed.

## DevOps and cloud deployment

The documented deployment architecture combines GitLab CI/CD with Docker and AWS. Its purpose is to automate the transition from source changes to deployable container images and a running cloud application.

```mermaid
flowchart LR
    A[Source code changes] --> B[GitLab CI/CD]
    B --> C[Build and test]
    C --> D[Build Docker image]
    D --> E[Amazon ECR]
    E --> F[AWS deployment / App Runner]
    F --> G[Running web application]
```

| Stage | Responsibility |
| --- | --- |
| Continuous integration | Build and test the application following source changes. |
| Containerization | Package the application into a Docker image for repeatable execution. |
| Image registry | Store and version container images in Amazon ECR. |
| Deployment | Retrieve container images from ECR for the AWS runtime environment. |
| Operations | Support application availability, monitoring and scaling through the documented cloud architecture. |

The original pipeline uses GitLab CI/CD; publishing the source on GitHub does not automatically migrate the pipeline to GitHub Actions. Cloud deployment requires separately configured AWS permissions, registry access and deployment settings. No live endpoint or cloud credentials are included here.

## Getting started

### Prerequisites

- JDK 21 according to the technical setup guide (verify against `pom.xml`).
- Git.
- An internet connection for the initial Maven dependency download.
- Docker, only if using the containerized deployment workflow.

### 1. Clone the project

Clone this repository using the HTTPS URL displayed under **Code** on GitHub, then enter the cloned directory.

```bash
git clone <repository-url>
cd <repository-directory>
```

### 2. Build the application

Windows PowerShell:

```powershell
.\mvnw.cmd clean install
```

Linux / macOS:

```bash
./mvnw clean install
```

### 3. Start the application with demo data

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=debug'
```

Linux / macOS:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=debug
```

Alternatively, run `EfussgaengerzoneApplication.java` from a Java IDE with the active Spring profile set to `debug`.

### 4. Open the application

Visit [http://localhost:8080](http://localhost:8080).

The `debug` profile initializes sample data. The original setup documentation provides these local demo accounts:

| Scenario | Username | Password |
| --- | --- | --- |
| Shop with appointment data | `owner@cofee.shop` | `123` |
| Shop without appointment data | `owner@cigar.shop` | `123` |

**Security:** These are local demonstration credentials only. Do not expose the debug profile or these credentials in a public deployment.

## Testing and build

Maven runs configured tests during the build lifecycle. Run the test phase independently with:

```powershell
.\mvnw.cmd test
```

On Linux / macOS:

```bash
./mvnw test
```

To package the application, run `./mvnw clean package` (or `.\mvnw.cmd clean package` on Windows). Generated build artifacts are stored in `target/`.

Relevant functional scenarios include owner authentication, shop configuration, booking availability, appointment duration, appointment filtering and domain use cases. These are suggested verification areas, not a claim of measured test coverage.

## Extensibility

The separation of domain, views and adapters provides a foundation for future changes, such as replacing persistence implementations, introducing new communication providers, adding presentation clients or expanding reporting. These are architectural possibilities rather than claims of existing features.

## Contributors

- Yannik Lenz
- Nabil Chammaa
- Frank Lionel Demanou

