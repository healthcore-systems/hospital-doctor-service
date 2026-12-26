# Hospital & Doctor Service (`hospital-doctor-service`)

A Spring Boot REST API microservice for managing **Hospitals**, **Departments**, and **Doctors**, built with **Java 17**, **Spring Boot 3.5.7**, **Spring Data JPA**, and **H2 Database**.

This service is part of the `healthcare-systems` microservices organization.

---

## Tech Stack
* **Language:** Java 17
* **Framework:** Spring Boot 3.5.7 (Spring Web, Spring Data JPA, Spring Validation)
* **Database:** H2 (In-Memory)
* **Build Tool:** Maven
* **Testing:** JUnit 4, Mockito, MockMvc, `@DataJpaTest`

---

## Domain Model & JPA Relationships

| Relationship | Type | Owning Side | Details |
| :--- | :--- | :--- | :--- |
| `Hospital` ↔ `Department` | `@ManyToMany` | `Hospital` | Uses join table `hospital_department` (`hospital_id`, `department_id`) with `FetchType.EAGER`. |
| `Department` ↔ `Doctor` | `@OneToMany` / `@ManyToOne` | `Doctor` | Each doctor belongs to one mandatory department (`department_id`, `nullable = false`). |

JSON serialization recursion is handled using `@JsonIgnoreProperties` and `@JsonIgnore`.

---

## Project Structure

```text
src/main/java/com/company/healthcare/
├── HealthcareApplication.java
├── controller/
│   └── HealthcareController.java
├── dto/
│   └── CreateHospitalRequest.java
├── entity/
│   ├── Hospital.java
│   ├── Department.java
│   └── Doctor.java
├── exception/
│   └── ResourceNotFoundException.java
├── repository/
│   ├── HospitalRepository.java
│   ├── DepartmentRepository.java
│   └── DoctorRepository.java
└── service/
    ├── HealthcareService.java
    └── HealthcareServiceImpl.java
