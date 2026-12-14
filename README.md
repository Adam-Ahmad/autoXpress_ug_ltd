## AutoXpress Uganda Limited

Inventory, Point of Sale, Invoicing, Car Clinic & Reporting System

![Java](https://img.shields.io/badge/Java-17%2B-orange?style=for-the-badge&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen?style=for-the-badge&logo=spring)
![MySQL](https://img.shields.io/badge/MySQL-8.x-blue?style=for-the-badge&logo=mysql)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apache-maven)
![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)

---

## About The Project

**AutoXpress Uganda Limited** is a comprehensive desktop management application designed to streamline operations for automotive service centers, retail parts shops, and clinics. Built with a robust Spring Boot backend and a responsive Java Swing desktop interface, it provides an all-in-one solution for managing inventory, processing sales, generating invoices, tracking car clinic services, and producing detailed business reports.

---

## Features

- **Inventory Management**: Track auto parts, products, stock levels, and pricing.
- **Point of Sale (POS)**: Fast and intuitive sales processing with real-time stock updates.
- **Invoicing**: Generate professional, detailed invoices for customers instantly.
- **Car Clinic Module**: Manage service records, repairs, and maintenance workflows.
- **Customer Management**: Maintain a centralized database of customer profiles and histories.
- **Reporting System**: Generate insightful business reports (sales, inventory, services) with an enhanced UI theme.
- **Custom UI Theming**: Modernized, user-friendly desktop interface with adjustable global font sizing and system look-and-feel integration.

---

## Tech Stack

| Layer         | Technology                                  |
| :---          | :---                                        |
| Language      | Java                                        |
| Framework     | Spring Boot, Spring Data JPA, Hibernate ORM |
| UI Framework  | Java Swing (Desktop)                        |
| Database      | MySQL (via MySQL Connector/J)               |
| Build Tool    | Maven                                       |

---

## Prerequisites

Before you begin, ensure you have the following installed on your machine:
- [Java Development Kit (JDK)](https://adoptium.net/) (Version 17 or higher)
- [Apache Maven](https://maven.apache.org/)
- [MySQL Server](https://dev.mysql.com/downloads/mysql/) (Version 8.0+ recommended)

---

## Project Structure

autoXpress_ug_ltd/
├── .idea/                  # IDE configuration files
├── src/
│   ├── main/
│   │   ├── java/com/autoxpress/
│   │   │   ├── entity/     # JPA/Hibernate database models
│   │   │   ├── repository/ # Spring Data JPA interfaces
│   │   │   ├── service/    # Business logic layer
│   │   │   ├── ui/         # Java Swing GUI components (Panels, Dialogs, Themes)
│   │   │   └── AutoXpressApplication.java # Main Spring Boot entry point
│   │   └── resources/      # application.properties, SQL scripts, UI assets
├── .gitignore              # Git ignore rules
└── pom.xml                 # Maven dependencies and build configuration
