-- EduPlatform дерекқор құрылымы (PostgreSQL)
CREATE TABLE IF NOT EXISTS users (
    id            SERIAL PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(200) NOT NULL,
    role          VARCHAR(10)  NOT NULL CHECK (role IN ('STUDENT','TEACHER')),
    extra_info    VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS courses (
    id          SERIAL PRIMARY KEY,
    title       VARCHAR(150) NOT NULL,
    description VARCHAR(2000),
    teacher_id  INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at  DATE DEFAULT CURRENT_DATE
);

CREATE TABLE IF NOT EXISTS lessons (
    id        SERIAL PRIMARY KEY,
    course_id INT NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    title     VARCHAR(150) NOT NULL,
    content   VARCHAR(4000)
);

CREATE TABLE IF NOT EXISTS enrollments (
    student_id  INT NOT NULL REFERENCES users(id)   ON DELETE CASCADE,
    course_id   INT NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    enrolled_at DATE DEFAULT CURRENT_DATE,
    PRIMARY KEY (student_id, course_id)
);

CREATE TABLE IF NOT EXISTS assignments (
    id          SERIAL PRIMARY KEY,
    course_id   INT NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    title       VARCHAR(150) NOT NULL,
    description VARCHAR(2000),
    deadline    DATE NOT NULL,
    max_score   INT NOT NULL CHECK (max_score > 0)
);

CREATE TABLE IF NOT EXISTS submissions (
    id            SERIAL PRIMARY KEY,
    assignment_id INT NOT NULL REFERENCES assignments(id) ON DELETE CASCADE,
    student_id    INT NOT NULL REFERENCES users(id)       ON DELETE CASCADE,
    answer        VARCHAR(4000),
    submitted_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    score         INT,
    feedback      VARCHAR(1000),
    UNIQUE (assignment_id, student_id)
)
