# CourseFlow

> Sistema web de gestão acadêmica desenvolvido em **Spring Boot 3.3 + Thymeleaf + JPA/Hibernate + MySQL**.

CourseFlow permite cadastrar **alunos**, **professores**, **cursos** e **matrículas**, com relacionamentos consistentes, edição inline na própria tabela, validação server-side e um **dashboard** com gráficos (barras + pizza) gerados a partir de dados reais do banco.

---

## Stack

| Camada | Tecnologia |
|--------|-----------|
| Linguagem | Java 21 |
| Framework | Spring Boot 3.3.5 (Web, Data JPA, Validation, Thymeleaf) |
| ORM | Hibernate / JPA |
| Banco | MySQL 8 |
| Front | Thymeleaf + Bootstrap 5.3 + Bootstrap Icons + Chart.js 4 |
| Build | Maven |

---

## Estrutura do projeto

```
courseflow/
├── pom.xml
└── src/main/
    ├── java/br/edu/univille/courseflow/
    │   ├── CourseflowApplication.java
    │   ├── controller/
    │   │   ├── HomeController.java
    │   │   ├── DashboardController.java
    │   │   ├── StudentController.java
    │   │   ├── TeacherController.java
    │   │   ├── CourseController.java
    │   │   ├── EnrollmentController.java
    │   │   └── GlobalExceptionHandler.java
    │   ├── service/
    │   │   ├── StudentService.java
    │   │   ├── TeacherService.java
    │   │   ├── CourseService.java
    │   │   └── EnrollmentService.java
    │   ├── repository/
    │   │   ├── StudentRepository.java
    │   │   ├── TeacherRepository.java
    │   │   ├── CourseRepository.java
    │   │   └── EnrollmentRepository.java
    │   └── entity/
    │       ├── Student.java
    │       ├── Teacher.java
    │       ├── Course.java
    │       └── Enrollment.java
    └── resources/
        ├── application.properties
        ├── static/css/style.css
        └── templates/
            ├── fragments/layout.html
            ├── error/error.html
            ├── index.html
            ├── dashboard.html
            ├── students.html
            ├── teachers.html
            ├── courses.html
            └── enrollments.html
```

Arquitetura em **3 camadas** com responsabilidades bem separadas:

```
Controller  ←→  Service  ←→  Repository  ←→  Database
   (Web)        (Regra)       (Persistência)
```

---

## Entidades e relacionamentos

```
Teacher 1 ───< Course 1 ───< Enrollment >─── 1 Student
```

| Relacionamento | Tipo | Onde |
|---|---|---|
| Teacher → Courses | 1:N | `Teacher.courses` (mappedBy="teacher") |
| Course → Teacher | N:1 | `Course.teacher` (FK `teacher_id`) |
| Course → Enrollments | 1:N | `Course.enrollments` |
| Student → Enrollments | 1:N | `Student.enrollments` |
| Enrollment → Student/Course | N:1 | FKs `student_id`, `course_id` (constraint única) |

Diagrama de classes em [`CLASS_DIAGRAM.md`](CLASS_DIAGRAM.md).

---

## Como rodar

### Pré-requisitos
- JDK 21
- MySQL 8 rodando localmente
- Maven (ou use o wrapper `./mvnw`)

### Banco de dados
O banco é criado automaticamente — a URL inclui `createDatabaseIfNotExist=true`. Ajuste usuário/senha em `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/courseflow?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=SUA_SENHA
```

### Subir a aplicação

```bash
./mvnw spring-boot:run
```

Acesse: **http://localhost:8080**

---

## Funcionalidades

- ✅ CRUD completo de **Student**, **Teacher**, **Course**, **Enrollment**
- ✅ **Edição inline** na própria tabela (sem páginas separadas de edição)
- ✅ **Validação** com Bean Validation (`@NotBlank`, `@Email`, `@Past`, `@Positive`)
- ✅ **Dashboard** com:
  - 4 cards de estatísticas
  - Gráfico de **barras** (matrículas por curso)
  - Gráfico de **pizza/donut** (cursos por categoria)
- ✅ **Mensagens flash** de sucesso/erro
- ✅ **Tratamento global** de exceções (`@ControllerAdvice`)
- ✅ **UI dark-mode** moderna estilo dashboard SaaS
- ✅ Layout **responsivo** com fragments Thymeleaf reutilizáveis
- ✅ **Open-in-view desligado** + transações explícitas no service

---

## Boas práticas aplicadas

- **Separação de camadas** (Controller → Service → Repository)
- **Injeção por construtor** (em vez de `@Autowired` em campos)
- **DTO-style parâmetros** em `EnrollmentController` (`studentId`/`courseId`) em vez de bind direto de entidade — evita FKs nulas e detached entities
- **Validação no entrypoint** (`@Valid` + `BindingResult`)
- **POST para operações destrutivas** (delete não é mais GET — não-idempotente via GET é vulnerável a CSRF/prefetch)
- **Transações** em camada de serviço (`@Transactional(readOnly=true)` em leituras)
- **Unique constraint** em `Enrollment(student_id, course_id)` no banco + verificação na app
- **Tratamento global de exceções** com página de erro amigável
- **Fragments Thymeleaf** eliminam duplicação de navbar/head/scripts

---

## Bugs corrigidos na refatoração

| # | Bug | Causa | Correção |
|---|---|---|---|
| 1 | `pom.xml` não compila | Spring Boot 4.0.6 inexistente; `starter-webmvc`, `-jpa-test` etc. não existem | Spring Boot 3.3.5; artefatos `starter-web`, `starter-test` |
| 2 | `/courses` → erro 500 | `Course` tinha campo `workloadHours` mas getter chamado `getWorkload()`; template lia `course.workloadHours` | Renomeado getter para `getWorkloadHours()` |
| 3 | Enrollment salvava `student_id` NULL | Form enviava `name="student"` com valor = id, mas o binder esperava `student.id` para reconstruir a entidade | Controller agora recebe `studentId`/`courseId` e o service carrega via `findById` |
| 4 | Edit inline em courses não funcionava | `<form>` colocado dentro de `<tr>` é HTML inválido; o browser remove o form | Forms ficam fora da tabela; inputs ligados via atributo HTML5 `form="id"` |
| 5 | Rota duplicada `/delete/{id}` | Conflito potencial com mapeamentos de outros controllers | Removida; padronizado para `POST /entidade/delete/{id}` |
| 6 | Dashboard com `<style>` duplicado | Bloco repetido dentro de `.content` | Removido; CSS centralizado em `style.css` |
| 7 | `index.html` com navbar fora de ordem | `<nav>` aparecia depois do hero | Layout reorganizado via fragment |
| 8 | Teacher mapeada mas sem CRUD | FK órfã ficava sem forma de gerenciar | Adicionado `TeacherController` + `teachers.html` |
| 9 | Controllers usavam `Repository` direto | Pula camada Service | Refatorado para usar services |
| 10 | Sem validação | Forms aceitavam qualquer coisa | Bean Validation + exibição de erros no template |

---

## Checklist do trabalho da faculdade

- [x] Sistema web com Spring + Thymeleaf
- [x] **4 entidades** com CRUD completo (inserir / listar / atualizar / deletar) → requisito pedia 3+
- [x] Relacionamentos entre entidades (1:N e N:1)
- [x] Relatório/gráfico (**barras + pizza/donut** no dashboard)
- [x] Código-fonte completo entregue
- [x] Diagrama de classes (`CLASS_DIAGRAM.md`)
- [x] Visual profissional (dark-mode, Bootstrap 5, ícones, animações)

---

## Autor

Projeto acadêmico — Univille.
