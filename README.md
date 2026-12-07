# MMA-Fighter-Tracker-App
A kotlin based MMA Fighter Tracker application designed to manage fighter profiles, track their fights past and upcoming and also their record and what their specialize in e.g boxing. Search for a fighter and categories them by weight division. Showcase how they won KO, TKO and same with how they lose. I will also allow users to look at past and upcoming tournaments. 

Features
- Add, view, delete and update fighters.
- Add, view, delete and update tournaments
- register and manage individual fights
- Automate fighter records
- search fighters by their name of nickname
- filter fighters by their weight divisions
- View upcoming and completed fights.
- JSON and XML data persistence
- User input data

Technology used
- Kotlin 
- Intellij IDEA
- Gradle
- JUnit
- Git and Github
- JSON and XML

Application Architecture
- model stores fighter, tournament and fight information
- Service handles CRUD operations, validation and reports
- Utils Contains reusable user inputs functions
- Persistence Handles saving and loading application data
- Test contains automated JUnit Tests

Many to Many relationships
- The fight data class connects the Fighter and Tournaments entities using the unique IDs.
- Allows multiple fighters to participate in the same tournament while individual fighters can particiapte in multiple tournaments.

Running the application
- Clones the repository and opens the project in Itellji
-  Make sure java 25 is installed and the gradle dependencies are indeed. 
- Run main.kt or I use the following command on windows: '''powershell.\gradlew/bat run'''

Development Process
- Application was divided into this:
- Fighter Management 
- Tournament Management
- Fight Management 
- Searching and Statistical reports
- Development Tooling
- I also used github to commit and push changes throughout developemnt

If i was to continue developing this I would try some graphical user interface, database integration additional fighter statistics, improved tournament scheduling

Author:
Joshua Hodgers, BSc in Creative Computing, SETU