---
name: medication-dispenser-code-style
description: Eduardo's code style and conventions for the medication-dispenser repo (Spring Boot API, Python serial listener, Arduino sketch). Use before writing, editing, refactoring or reviewing any code here, including when implementing a GitHub issue, adding an endpoint, entity, repository, DTO or test, and when naming branches or writing commit messages, even if style is not mentioned.
---

# Medication Dispenser code style

## Where the style comes from

The reference is branch `11-reformat-code-to-enhance-database-relationships-and-nomenclature`, not the
2020 code on `main`. That branch holds the newest code plus two config files in `api/config/checkstyle/`:

- `checkstyle.xml`: Google style adapted to 4 spaces and 120 columns, run by Gradle with `maxWarnings = 0`
- `ed_super_style.xml`: the IntelliJ formatter scheme

Until it is merged, read a file from it with `git show "origin/<branch>:<path>"` (keep the quotes).
Use its domain names: `User`, `Medicine`, `Prescription`, `Administration`. `Drug` and `DrugUser` are retired.

If sources disagree: explicit user instruction > the issue's requirements > `checkstyle.xml` > existing code.

## Java formatting

- 4 spaces, no tabs, 120 columns max. Opening brace on the same line. Always use braces.
- No wildcard imports. Static imports first, a blank line, then all others in one ASCII-sorted block.
- Break a call chain before each `.` after the first call, aligning the dots under the first one.
- Align wrapped parameters and arguments with the first one.
- Put a wrapped `+` or other binary operator at the start of the new line.
- Leave a blank line after the class's opening brace, and after a controller endpoint's signature.
  Constructors and one-line overrides start immediately.
- Separate logical steps inside a method with blank lines.
- Comments are rare, short `//` notes for a non-obvious branch, with no space after the slashes:
  `//No user found to update.`

## API structure

Package by layer under `me.medicationdispenser.api`: `controllers`, `models`, `repositories`, `security`.
Controllers call repositories directly. There is no service layer, so do not add one unless the issue needs it.

**Controllers**

- `@RestController` with `@RequestMapping("/api")` on the class, and full resource paths on the methods.
- `private final` dependencies through a handwritten constructor. No `@Autowired`, no `@RequiredArgsConstructor`.
- Name methods HTTP verb + entity: `getUser`, `postUser`, `putUser`, `deleteUser`, `getPrescriptionsByUserId`.
- Paths are always plural: `/users`, `/users/{id}`. Filters are query parameters: `/prescriptions?userId=1`,
  mapped with `params = "userId"` so each filter has its own method.
- Take ids as `@PathVariable Long id`, including on PUT and DELETE. Bodies are only for POST and PUT.
- Return the object itself, not `ResponseEntity`. DELETE returns what was deleted.
- For missing data throw `ResponseStatusException(HttpStatus.NOT_FOUND, "no user found with id " + id)`,
  with a lowercase message. Never return `null`.

```java
    @GetMapping(path = "/prescriptions", params = "userId")
    public List<Prescription> getPrescriptionsByUserId(@RequestParam Long userId) {

        userRepository.findById(userId)
                      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                                     "no user found with id " + userId));

        return prescriptionRepository.findAllByUserId(userId);

    }
```

**Entities**

- Lombok annotations in this order: `@Entity`, `@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@Builder`,
  `@Table(name = "users")`. Table names are plural.
- The key is `private Long id` with `GenerationType.IDENTITY` and `@Column(nullable = false, updatable = false)`.
- Relationships are object references: `@ManyToOne` with
  `@JoinColumn(name = "user_id", referencedColumnName = "id")`.
- Use `java.time`, not `Calendar`.

**Repositories**

- `@Repository` interfaces extending `JpaRepository<Entity, Long>`.
- Prefer derived query names (`findAllByPrescriptionUserId`) over `@Query`.
- Single results return `Optional<Entity>`. Lists return `List<Entity>`, never `Optional<List<Entity>>`: Spring Data
  returns an empty list inside a present `Optional`, so an `orElseThrow` would never fire.

**Newer Java:** the planned records, sealed types and text blocks have no precedent in this repo. Follow the
issue, keep the formatting above, and check that the project's configured Java version supports the feature.

## Python (`arduino_system/`)

- 4 spaces, `snake_case` functions, `PascalCase` classes, double quotes for ordinary strings.
- Small top-level functions, each with a one-line `#` comment above it instead of a docstring. No type hints.
- Two blank lines between top-level definitions. Wire everything under `if __name__ == "__main__":`.
- Settings live in YAML and are read with `.get(...)`. Do not hardcode ports, URLs or ids.
- The `cereal` / serial pun is intentional. Leave it.

## Arduino (`.ino`)

- 2 spaces, `UPPER_CASE` `#define` for pins, angles and delays, `snake_case` variables.
- Lowercase `//comment` above each step.
- `CLOSED HATCH` is a protocol string matched exactly by the Python listener. Change both together.

## Git

- Branches: `<issue number>-<issue-title-slug>`.
- Commits: one plain past-tense sentence starting with a capital, such as `Fixed Gradle version`.
  No `feat:` or `fix:` prefixes.

## Avoid

- PUT handlers that report success when nothing was updated. Throw 404 instead.
- Capitalised abbreviations in new names. Use `Api`, `Jwt`, `Mcp`, as in `ApiSecurity`.
- Credentials in committed files. Read them from environment variables; `api/.env` is ignored, so document new
  variables in `api/.env.example`.
- Javadoc for its own sake. The code has none and the Checkstyle rules for it are off.

## Before finishing

Run `./gradlew checkstyleMain checkstyleTest test` from `api/` when the config is present. Report anything that
could not run, and do not let existing warnings hide new ones.
