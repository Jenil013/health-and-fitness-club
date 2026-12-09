# COMP3005 (Database Management Systems) Final Project

## Configuration
- Ensure that you have Java JDK 21 or higher and Apache Maven installed on your system
- Navigate to src/main/java/resources and copy the `hibernate.cfg.xml.example` file into `hibernate.cfg.xml`. Modify the following property values in the new file: `your_db`, `postgres` (if you have a different user name), and `your_pwd` to reflect the log in credentials of your postgresql database server.
- a replacement for your_db would be looks something like the following
-   <property name="hibernate.connection.url">jdbc:postgresql://your_db</property>
        to this
-   <property name="hibernate.connection.url">jdbc:postgresql://localhost:5432/health_fitness_club</property>

### Additional Configuration
- In `hibernate.cfg.xml` you may change the property `hibernate.show_sql` to true or false depending on whether you would like to see each sql query that the ORM executes. 
- In the same config file, if `hibernate.hbm2ddl.auto` is set to `create` the default data is inserted into the database upon program start, however, any data that has been inserted during execution will be reset on the next program run. If it is set to `update`, the default data is not loaded but data persists between program executions. 

## Running
- Navigate to the project's root folder (health-and-fitness-club)
- Run mvn exec:java

## Implemented Features

### Member Functions
- User Registration
- Profile Management
- Health History
- Dashboard
- PT Session Scheduling
- Group Class Registration

### Trainer Functions
- Set Availability
- Schedule View
- Member Lookup

### Administrative Staff Functions
- Room Booking 
- Equipment Maintenance
- Class Management

## Assumptions Made
- A Member may have multiple personal Trainers
- A member must have payment record
- Each piece of equipment must be associated with a room
- Room can have no equipment
- Each maintenance record has only one repair task

## Requirements Accomplished
| Item | Executed |
|---|---|
| Entities in ER Model | 10 |
| Relationships in ER Model | 10 |
| Application Operations | 12 |
| Mandatory Roles Covered | 3 |
| View + Trigger + Index | Trigger & Index |

## Video Link
https://youtu.be/UkavJffoIHU
