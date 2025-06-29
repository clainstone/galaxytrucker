# Final Project for Software Engineering – AA 2024–2025  
_Implementation of the board game Galaxy Trucker_

![Build Status](https://img.shields.io/badge/build-passing-brightgreen)
![Coverage](https://img.shields.io/badge/coverage-85%25-brightgreen)
![Java Version](https://img.shields.io/badge/java-23%2B-blue)
![Maven Compiler Plugin](https://img.shields.io/badge/maven--compiler--plugin-3.11.0-blue)
![Last Commit](https://img.shields.io/github/last-commit/Org/Repo)

***
## 📖 Table of Contents

1. [Introduction](#introduction)
2. [Documentation](#documentation)
3. [Librery and Plugins](#librery-and-plugins)
4. [Features](#features)
5. [Build & Packaging](#build--packaging)
6. [Execution](#execution)
7. [Team Members](#team-members)


***
## 🎮Introduction

This project is a **software implementation** of the board game _Galaxy Trucker_. It faithfully reproduces the Level II rules (no intergalactic flight) and supports both **standard** and **trial runs**.

***
## 📖Documentation
- **High-Level UML**: _Link to UML diagrams:_
  - [UML](https://github.com/clainstone/ing-sw-2025-Panza-Pallotta-Palliccia-Pacilli/tree/main/deliverables/UML_final)

- **JavaDoc**: _API JavaDoc generated with Intellij is available here:_
  - [JavaDoc](https://github.com/clainstone/ing-sw-2025-Panza-Pallotta-Palliccia-Pacilli/)

- **Sequence Diagrams**: _Some client-server message exchange:_
  - [Sequence Diagrams](https://github.com/clainstone/ing-sw-2025-Panza-Pallotta-Palliccia-Pacilli/tree/main/deliverables/Sequence_diagrams)

***
## 📚Librery and Plugins
Library/Plugin | Version | Description
------------ | ------------- | -------------
**Maven Compiler Plugin** | 3.11.0 | build automation 
**JavaFX** | 23.0.1 | graphical user interface 
**JUnit Jupiter (JUnit 5)** | 5.10.2 | unit-testing API
**Maven** | 3.11.0 | build automation 
**Mockito Core** | 5.11.0 | mocking/stubbing for unit tests
**Jackson Databind** | 2.17.2 | JSON (de)serialization library


***
## 💡Features

### Game-Specific
- [x] Complete _Galaxy Trucker_ game rules
- [x] **TUI** Interface
- [ ] **GUI** Interface _(not completely finished)_
- [x] **Client–Server** architecture over sockets
- [x] **Client–Server** architecture over RMI
- [x] **Trial run**: Lightweight “proof‐of‐concept” mode with reduced board size and simplified rules, ideal for new players
- [x] **Multiple Game**: Supports hosting several simultaneous matches on the same server instance, each isolated by unique game IDs
- [x] **Robustness to client disconnects**: Automatic detection of dropped clients, state preservation, and reconnection within a grace period without losing game progress

***
### Build & Packaging

```
mvn clean package
```

#### Jars

```
mvn clean package
```

***
## Execution

```
java ...
```
  

### Galaxy Trucker Client
___

#### TUI
```
java ...
```

#### GUI
```
java ...
```

### Galaxy Trucker Server
```
java ...
```

***
## Team Members

- [Alessandro Palliccia](https://github.com/clainstone)
- [Giosia Pacilli](https://github.com/Giosia03)
- [Pietro Pallotta](https://github.com/PietroPallotta)
- [Daniele Panza](https://github.com/Enderdaniel23)
