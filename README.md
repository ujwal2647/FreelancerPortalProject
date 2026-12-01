# Freelancer Project Management Portal (simple version)

Needs JDK 17+. All code is in the `src` folder (11 small files, no packages).

## Run
VS Code: File > Open Folder > choose the folder that CONTAINS `src` > open `src/Main.java` > click Run.
Or double-click `run.bat` (Windows) / run `./run.sh` (Mac/Linux).

Sample data is loaded: project P1, freelancer F1, client C1. Dates: yyyy-MM-dd.
Hours can only be logged on an In Progress project.

## Files
| File | What it is |
|---|---|
| Main.java | menu + keyboard input |
| Portal.java | business logic (lists of everything) |
| Person.java | abstract parent class |
| Freelancer.java, Client.java | children of Person |
| Project.java, Task.java | project with tasks and sub-tasks |
| Invoice.java | immutable class |
| Status.java | enum |
| Billable.java | interface |
| PortalException.java | custom exception |

## Syllabus map
Unit I: variables, types, operators, Scanner, printf | Unit II: if, switch, loops, labeled break, String, StringBuilder
Unit III: classes, constructors (overload/chain), encapsulation, immutable Invoice, varargs, static, recursion (Task)
Unit IV: inheritance, super, overriding, enum | Unit V: abstract class, interface, lambda, custom exception, try/catch/finally
Unit VI: ArrayList, Map, Set, a generic method (printAll)
