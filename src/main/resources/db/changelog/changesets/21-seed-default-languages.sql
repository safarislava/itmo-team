--liquibase formatted sql
--changeset itmo-team:21-seed-default-languages

INSERT INTO language (name, version, source_filename, compile_command, run_command)
VALUES ('Python', '3.8.1', 'solution.py', NULL, '/usr/local/python-3.8.1/bin/python3 solution.py'),
       ('C++', 'GCC 9.2.0 (C++17)', 'solution.cpp',
        '/usr/local/gcc-9.2.0/bin/g++ -O2 -std=c++17 solution.cpp -o solution', './solution'),
       ('Java', 'OpenJDK 13.0.1', 'Main.java', '/usr/local/openjdk13/bin/javac -encoding UTF-8 Main.java',
        '/usr/local/openjdk13/bin/java Main'),
       ('Go', '1.13.5', 'solution.go', '/usr/local/go-1.13.5/bin/go build -o solution solution.go', './solution'),
       ('Rust', '1.40.0', 'solution.rs', '/usr/local/rust-1.40.0/bin/rustc -O solution.rs -o solution', './solution')
ON CONFLICT (name, version) DO NOTHING;
