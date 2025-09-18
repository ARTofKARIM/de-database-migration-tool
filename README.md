# Database Migration Tool (Java)

A configurable database migration tool supporting batch transfers between different database systems (SQLite, PostgreSQL, MySQL) with validation and progress tracking.

## Architecture
```
de-database-migration-tool/
├── src/main/java/com/migration/
│   ├── core/
│   │   ├── Migration.java          # Migration state tracking
│   │   ├── MigrationStatus.java    # Status enum
│   │   └── MigrationEngine.java    # Migration orchestrator
│   ├── connectors/
│   │   └── DatabaseConnector.java  # JDBC connector with batch ops
│   ├── validators/
│   │   └── DataValidator.java      # Row count validation
│   ├── utils/ConfigLoader.java
│   └── Main.java
├── src/test/java/
├── config/migration.yaml
└── pom.xml
```

## Supported Databases
| Database | Driver | Status |
|----------|--------|--------|
| SQLite | sqlite-jdbc | Supported |
| PostgreSQL | postgresql | Supported |
| MySQL | mysql-connector-j | Supported |

## Installation
```bash
git clone https://github.com/mouachiqab/de-database-migration-tool.git
cd de-database-migration-tool
mvn clean install
```

## Usage
```bash
mvn exec:java -Dexec.mainClass="com.migration.Main" -Dexec.args="config/migration.yaml"
```

## Technologies
- Java 17, Maven, JDBC, HikariCP, SnakeYAML, JUnit









