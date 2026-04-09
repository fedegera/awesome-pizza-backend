# 🍕 Awesome Pizza - Order Management System

**Awesome Pizza** è una soluzione backend sviluppata in **Java 21** e **Spring Boot 3.4.1**. Il sistema gestisce l'intero ciclo di vita degli ordini di una pizzeria: dalla ricezione dell'ordine tramite i clienti, al monitoraggio in tempo reale, fino alla gestione della preparazione da parte dello staff (pizzaioli).

---

## 🚀 Caratteristiche Tecniche

*   **Java 21**: Utilizzo di Record e sintassi moderna
*   **Spring Boot 3.4.1**: Framework core aggiornato all'ultima versione stabile.
*   **Persistence**: PostgreSQL gestito tramite Docker.
*   **Messaging**: Integrazione con **RabbitMQ** per la gestione asincrona degli eventi (approccio event-driven).
*   **API Documentation**: Documentazione interattiva e testabile integrata con **Swagger/OpenAPI**.
*   **Reliability**: Gestione centralizzata delle eccezioni (`GlobalExceptionHandler`) e validazione dei dati tramite Bean Validation.

---

## 🛠️ Stack Tecnologico

| Tecnologia | Scopo |
| :--- | :--- |
| **Spring Data JPA** | Accesso ai dati e persistenza su PostgreSQL. |
| **RabbitMQ** | Message Broker per la notifica di nuovi ordini. |
| **SpringDoc OpenAPI** | Generazione automatica della documentazione Swagger. |
| **Lombok** | Riduzione del codice boilerplate (Getter, Setter, Constructor). |
| **JUnit 5 / Mockito** | Testing unitario e simulazione delle dipendenze. |
| **Docker** | Containerizzazione del database e del broker. |

---

## 🏗️ Setup e Installazione

### Prerequisiti
*   **JDK 21** o superiore.
*   **Maven 3.9+**.
*   **Docker & Docker Compose**.

### 1. Avvio dell'Infrastruttura
Il progetto include un file `docker-compose.yml` per avviare PostgreSQL e RabbitMQ:

```bash
docker-compose up -d