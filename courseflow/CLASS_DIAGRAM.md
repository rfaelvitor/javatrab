# CourseFlow — Diagrama de Classes

```mermaid
classDiagram
    class Student {
        -Long id
        -String name
        -String email
        -String phone
        -LocalDate birthDate
        -List~Enrollment~ enrollments
    }

    class Teacher {
        -Long id
        -String name
        -String specialty
        -String email
        -List~Course~ courses
    }

    class Course {
        -Long id
        -String name
        -String description
        -Integer workloadHours
        -String category
        -Teacher teacher
        -List~Enrollment~ enrollments
    }

    class Enrollment {
        -Long id
        -Student student
        -Course course
        -LocalDate enrollmentDate
        -Status status
    }

    class Status {
        <<enumeration>>
        ACTIVE
        COMPLETED
        CANCELLED
    }

    Teacher "1" --o "*" Course      : teaches
    Student "1" --o "*" Enrollment  : has
    Course  "1" --o "*" Enrollment  : has
    Enrollment --> Status
```

## Cardinalidades

| Relação | Cardinalidade | FK |
|---|---|---|
| Teacher → Course | 1 : N | `courses.teacher_id` |
| Student → Enrollment | 1 : N | `enrollments.student_id` |
| Course → Enrollment | 1 : N | `enrollments.course_id` |

Constraint única: `enrollments(student_id, course_id)` — um aluno não pode se matricular duas vezes no mesmo curso.

## Camadas

```mermaid
flowchart LR
    Browser[Browser / Thymeleaf]
    Controller[Controllers]
    Service[Services<br/>@Transactional]
    Repository[Repositories<br/>JpaRepository]
    DB[(MySQL)]

    Browser -->|HTTP| Controller
    Controller --> Service
    Service --> Repository
    Repository --> DB
```
