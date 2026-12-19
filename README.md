# EduPlatform — Студенттер мен оқытушыларға арналған білім беру платформасы

Java 17 · Swing · JDBC · **PostgreSQL** · Maven · IntelliJ IDEA

## 1. PostgreSQL дайындау (pgAdmin)
1. PostgreSQL мен pgAdmin орнатыңыз, серверді қосыңыз (әдепкі порт `5432`).
2. pgAdmin → `postgres` дерекқорында **Query Tool** ашып, `db/create_database.sql` файлындағыны орындаңыз:
   `CREATE DATABASE eduplatform;`
3. Кестелерді қолмен жасаудың қажеті жоқ — қосымша алғашқы іске қосылғанда `schema.sql` арқылы өзі жасайды және демо-деректерді толтырады.

## 2. Қосылу параметрлері
`src/main/resources/db.properties`:
```
db.url=jdbc:postgresql://localhost:5432/eduplatform
db.user=postgres
db.password=postgres
```
Құпиясөзіңіз басқа болса, осы жерде өзгертіңіз (немесе `-Dedu.db.password=...` / `EDU_DB_PASSWORD` орта айнымалысы).

## 3. IntelliJ IDEA-да іске қосу
1. **File → Open** → `edu-platform` папкасындағы `pom.xml` таңдап, **Open as Project**.
2. Maven тәуелділіктері жүктелгенше күтіңіз (PostgreSQL драйвері автоматты түрде келеді). SDK: Java 17+.
3. `src/main/java/edu/platform/Main.java` → жасыл ▶ батырмасы (**Run 'Main.main()'**).

Консольден: `mvn clean package` → `java -jar target/edu-platform-1.0.0.jar`

Демо-аккаунттар:
| Рөл | Email | Құпиясөз |
|---|---|---|
| Оқытушы | aigul@edu.kz | teacher123 |
| Студент | dana@edu.kz | student123 |

## Құрылымы
`model` (домен) · `dao` (JDBC) · `service` (бизнес-логика) · `ui` (Swing) · `util` · `exception`

## Тестілеу
Тесттер бөлек `eduplatform_test` дерекқорында жүреді (алдымен pgAdmin-де `CREATE DATABASE eduplatform_test;` жасаңыз).
IntelliJ-де `src/test/java/edu/platform/AppSelfTest.java` → **Run 'AppSelfTest.main()'**. 34 тест, нәтижесі `docs/test-output.txt` ішінде.
