# Final Project for Software Engineering – AA 2024–2025  
_Implementation of the board game Galaxy Trucker_

![Build Status](https://img.shields.io/badge/build-passing-brightgreen)
![Coverage](https://img.shields.io/badge/coverage-83%25-brightgreen)
![Java Version](https://img.shields.io/badge/java-23%2B-blue)
![Maven Compiler Plugin](https://img.shields.io/badge/maven--compiler--plugin-3.11.0-blue)

***
<p align="center">
  <img src="/deliverables/images/galaxy.trucker.png" alt="GALAXY TRUCKER"/>
</p>

***
## 📖 Table of Contents

1. [Introduction](#introduction)
2. [Documentation](#documentation)
3. [Library and Plugins](#library-and-plugins)
4. [Features](#features)
5. [Build & Packaging](#build--packaging)
6. [Execution](#execution)
7. [Team Members](#team-members)


***
## 🎮Introduction

Galaxy Trucker is a comprehensive Java-based implementation of the popular board game designed for our Software Engineering capstone. In this project, you will:
- Strategically **assemble your spaceship** under time pressure, managing limited resources and adapting to unexpected hazards.
- Play under both **trial-run** and **full Level II rule** sets, focusing on ship-building without intergalactic travel.
- Select from a streamlined **Text User Interface (TUI)** for command-line efficiency or a **JavaFX GUI** for a better graphical experience.
- Engage in **real-time multiplayer** via a robust **socket** and **rmi** based client–server architecture, with automatic handling of client disconnects and session recovery.

***
## 📖Documentation
- **High-Level [UML](https://github.com/clainstone/ing-sw-2025-Panza-Pallotta-Palliccia-Pacilli/tree/main/deliverables/uml_final)**: _Created using draw.io and Intellij_

- **JavaDoc**: _Here there is an example of our Javadoc_
```java
/**
* Handles the "Start Game" command by initiating the start of the game if no one
* has already started it.
* @param inputCommand the input command received
*/
private void startGameCommand(InputCommand inputCommand) {
 ...
 ...
}
```

- **Coverage Testing**:
  - **Classes tested:** 97%  
  - **Lines covered:** 83%

> All core game flows and main logic have dedicated unit tests.
> The remaining uncovered lines belong to utility/helper methods which are not exercised by tests on purpose. _Here there is an example of our Testing._

```java
/**
* Test calculateFirepower().
*/
@Test
void calculatePowerTest() {
  cannon.setNorth(new Side(SideType.CANNON_HEAD));
  cannon.setIsDouble(true);
  assertEquals(2, cannon.calculateFirepower());
  ...
}
```

- **[Sequence Diagrams](https://github.com/clainstone/ing-sw-2025-Panza-Pallotta-Palliccia-Pacilli/tree/main/deliverables/sequence_diagrams)**: _Some client-server message exchange_

***
## 📚Library and Plugins
Library/Plugin | Version | Description
------------ | ------------- | -------------
**Maven Compiler Plugin** | 3.11.0 | Build automation 
**JavaFX** | 23.0.1 | Graphical user interface 
**JUnit Jupiter (JUnit 5)** | 5.10.2 | Unit-testing API
**Maven** | 3.11.0 | Build automation 
**Mockito Core** | 5.11.0 | Mocking/stubbing for unit tests
**Jackson Databind** | 2.17.2 | JSON (de)serialization library


***
## 💡Features

### Game-Specific
- [x] **Complete _Galaxy Trucker_ game rules**

### Game-Agnostic
- [x] **Client–Server** architecture over **Socket**
- [x] **Client–Server** architecture over **RMI**

### Advanced-Features
- [x] **TUI** Interface
- [x] **GUI** Interface
- [x] **Trial run**: Lightweight “proof‐of‐concept” mode with reduced board size and simplified rules, ideal for new players
- [x] **Multiple Game**: Supports hosting several simultaneous matches on the same server instance, each isolated by unique game IDs
- [x] **Robustness to client disconnects**: Automatic detection of dropped clients, state preservation, and reconnection within a grace period without losing game progress

***
### Build & Packaging
The jars were built with the help of Maven Shade Plugin. The pre-compiled jars are provided below. To compile the jars yourself, go to the root of the project and run the command:
```
mvn clean package
```


### Jars
The project's Jars can be downloaded at the following link: **[GalaxyTrucker Jar](https://github.com/clainstone/ing-sw-2025-Panza-Pallotta-Palliccia-Pacilli/tree/main/deliverables/jar)** 

## ▶Execution

### Galaxy Trucker Server
>To launch Galaxy Trucker Server type the command from the terminal:
```
java GalaxyTrucker-Server.jar <port>
```
### Galaxy Trucker Client
___

#### TUI
>To launch Galaxy Trucker Client TUI type the command from the terminal:
```
java -jar GalaxyTrucker-Client-TUI.jar <ip> <port>
```
***
_Here are some photos of the TUI_

![TUI START](/deliverables/images/tui.start.png)

![TUI SHIP](/deliverables/images/tui.ship.png)

![TUI END](/deliverables/images/tui.end.png)
***

#### GUI
>To launch Galaxy Trucker Client GUI type the command from the terminal:
```
java -jar GalaxyTrucker-Client-GUI.jar <ip> <port>
```
***
_Here are some photos of the GUI_

![GUI START](/deliverables/images/gui.start.gif)

![GUI SHIP](/deliverables/images/gui.ship.png)

![GUI BOARD](/deliverables/images/gui.board.png)

![GUI CARDS](/deliverables/images/gui.cards.png)

![GUI COMPONENTS](/deliverables/images/gui.components.png)
***

## Team Members
- [Alessandro Palliccia](https://github.com/clainstone)
- [Giosia Pacilli](https://github.com/Giosia03)
- [Pietro Pallotta](https://github.com/PietroPallotta)
- [Daniele Panza](https://github.com/Enderdaniel23)
