# Jeloquent

Jeloquent is a lightweight ORM libary for Java supporting MySQL, PostgreSQL, and SQLite and more. It provides a simple API for database operations using models and repositories.

## 🚀 Features

- Unified API for multiple SQL databases (MySQL, PostgreSQL, SQLite)
- Model-based table mapping for easy schema definition
- Repository pattern for simple CRUD operations
- Automatic migrations and rollback support
- Observer support for table events (hooks for custom logic)

## 📦 Installation

Add Jeloquent to your project using **Gradle** or **Maven**.

> [!TIP]
> You can find the latest version of Jeloquent on [Maven Central](https://search.maven.org/artifact/de.crafterlp/jeloquent). Please replace `1.0.0` in the examples below with the latest version available.

### Gradle

```groovy
dependencies {
    implementation 'de.crafterlp:jeloquent:1.0.0' // Replace with your actual version
    // Add your JDBC driver, e.g.:
    implementation 'org.xerial:sqlite-jdbc:3.42.0.0'
    // For MySQL:
    implementation 'mysql:mysql-connector-java:8.0.33'
    // For PostgreSQL:
    implementation 'org.postgresql:postgresql:42.6.0'
}
```

### Maven

```xml
<dependencies>
    <dependency>
        <groupId>de.crafterlp</groupId>
        <artifactId>jeloquent</artifactId>
        <version>1.0.0</version>
    </dependency>
    <!-- Add your JDBC driver, e.g.: -->
    <dependency>
        <groupId>org.xerial</groupId>
        <artifactId>sqlite-jdbc</artifactId>
        <version>3.42.0.0</version>
    </dependency>
    <!-- For MySQL: -->
    <dependency>
        <groupId>mysql</groupId>
        <artifactId>mysql-connector-java</artifactId>
        <version>8.0.33</version>
    </dependency>
    <!-- For PostgreSQL: -->
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <version>42.6.0</version>
    </dependency>
</dependencies>
```

## 🏁 Quick Start
Jeloquent is designed to be easy to use. Here's a quick example to get you started:

### 1. Connect to your database:
There are several ways to connect to your database using Jeloquent. You can use a JDBC URL, the `ConnectionType` enum, or the ready-made helper methods for MySQL, PostgreSQL, and SQLite.

```java
import de.crafterlp.jeloquent.Jeloquent;
import de.crafterlp.jeloquent.enums.ConnectionType;

Jeloquent db1 = Jeloquent.connect("jdbc:mysql://", "localhost:3306/database", "user", "password");
Jeloquent db2 = Jeloquent.connect(ConnectionType.POSTGRESQL, "localhost:5432/database", "user", "password");
Jeloquent db3 = Jeloquent.connectMysql("localhost", 3306, "database", "user", "password");
Jeloquent db4 = Jeloquent.connectPostgresql("localhost", 5432, "database", "user", "password");
Jeloquent db5 = Jeloquent.connectSqlite("path/to/db.sqlite");
```

### 2. Define your model:
To interact with a database table, you need to define a model class that extends `de.crafterlp.jeloquent.model.Model`. This class represents a single row in the table.

```java
public class User extends Model {
    
    @PrimaryKey
    public int id;
    public String name;
    public String email;

    @Override
    public String getTableName() {
        return "users";
    }
}
```

### 3. Migrate or rollback your table:
You can create or update the table schema using the `migrate` method, or rollback the schema using the `rollback` method. This will automatically create the necessary SQL statements based on your model definition.

```java
db1.migrate(User.class); // Create or update the table schema
db1.rollback(User.class); // Rollback the table schema
```

### 4. Perform CRUD operations:
You can use the `Repository` class to perform CRUD operations on your model. The repository provides methods for creating, reading, updating, and deleting records.

```java
UserRepository userRepository = db1.getRepository(User.class);

// Create a new user
User newUser = new User();
newUser.name = "John Doe";
newUser.email = "test@test.de";
userRepository.insert(newUser);

// Read a user by ID
User user = userRepository.find(1);

// Get all users
List<User> users = userRepository.all();

// Get users with a specific condition
List<User> filteredUsers = userRepository.where("email", "test@test.de");

// Query with options
List<User> filteredUsers = userRepository.query(options -> options)
        .where("email", "test@test.de")
        .limit(10)
        .orderBy("name", Order.ASC)
        .offset(5)
        .select("name")
        .get();

// Make a raw SQL query
List<User> filteredUsers = userRepository.rawQuery("SELECT * FROM users WHERE email = ?", "test@test.de");

// Update a user
user.setName("Jane Doe");
userRepository.update(user);

// Delete a user
userRepository.delete(user);

// Save a user (insert or update)
userRepository.save(user);
```

### 5. Use observers for table events:
You can define observers to handle events like `created`, `updated`, and `deleted` for your models. This allows you to execute custom logic when these events occur.

```java
public class UserObserver extends Observer<User> {
    
    @Override
    public void created(User user) {
        System.out.println("User created: " + user.name);
    }

    @Override
    public void updated(User user) {
        System.out.println("User updated: " + user.name);
    }

    @Override
    public void deleted(User user) {
        System.out.println("User deleted: " + user.name);
    }
}
```

Don't forget to register your observer with the model:

```java
@Override
public List<TableObserver<?>> observers() {
    return List.of(
            new UserObserver()
    );
}
```

### 6. Use Relationships:
⚠️ NOT IMPLEMENTED YET ⚠️

## 📗 Support
If you have any questions or need help, feel free to open an issue on the [GitHub repository](https://github.com/CrafterLP/Jeloquent/issues).