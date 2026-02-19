Creshe Management System
Project Overview

The Creshe Management System is a robust Spring Boot application designed to streamline the administrative and operational tasks of a daycare or creche.

It provides a comprehensive suite of features for managing children, parents, educators, activities, events, and more, all secured with JWT-based authentication.

Features

The system offers a wide range of functionalities to facilitate efficient creche management:

1. User Authentication & Authorization

Secure login system

Role-based access control

Implemented using Spring Security and JSON Web Tokens (JWT)

2. Parent Management

Registration of parents

Management of parent profiles

Association of parents with their children

3. Child Management

Detailed child records including:

Personal information

Birth dates

Gender

Medical details

Associated activities

Associated events

4. Educator Management

Creation and management of educator profiles

5. Activity Management

Creation of activities

Scheduling activities for children

6. Event Management

Organization of creche events

Event tracking and participation management

7. Absence Tracking

Recording child absences

Attendance management

8. Educational Program Management

Definition of educational programs

Assignment of programs to children

9. Pre-registration System

Handling of pre-enrollment applications

Management of admission workflows

10. Newsletter Service

Creation of newsletters

Distribution to parents and staff

11. Internal Messaging System

Chat/reclamation system

Communication between users and administrators

12. QR Code Generation

Dynamic generation of QR codes for:

Child check-ins

Event access

Identification purposes

13. Email Notifications

Integration with Gmail SMTP

Automated notification sending

Technologies Used

This project leverages a modern technology stack to ensure scalability, security, and maintainability.

Backend

Java 17

Spring Boot 3.2.1

Spring Data JPA (database interaction)

Spring Security (authentication and authorization)

JSON Web Tokens (JWT) (secure API authentication)

Lombok (reducing boilerplate code)

Unirest Java (HTTP client)

Database

MySQL

Configured with spring-boot-starter-data-jpa

Uses mysql-connector-j

QR Code Generation

ZXing (Zebra Crossing) library

com.google.zxing:core

com.google.zxing:javase

Email Service

Spring Boot Starter Mail

Configured with Gmail SMTP

Build Tool

Maven
