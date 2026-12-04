# Gestor de Tareas — Refactorización orientada al Dominio

## 1. Decisiones de Modelado y Erradicación de Obsesión por Primitivos
Para eliminar la dependencia de tipos primitivos (`long`, `String`, `boolean`, `Map`, `List`) y encapsular las reglas de negocio, se ha diseñado un **Modelo de Dominio** explícito en el paquete `com.codurance.training.tasks.domain`:

- **Value Objects (Objetos de Valor):**
    - `TaskId`: Encapsula el identificador de tarea y valida en su construcción que sea estrictamente alfanumérico sin espacios ni caracteres especiales (`[a-zA-Z0-9]+`), soportando tanto IDs secuenciales generados automáticamente como IDs personalizados (`#<ID>`).
    - `ProjectName` y `TaskDescription`: Garantizan que ningún proyecto ni tarea pueda crearse con textos nulos o vacíos.
    - `Deadline` y `CreationDate`: Encapsulan fechas mediante `java.time.LocalDate`, atrayendo comportamiento propio como la comprobación de vencimiento en el día actual (`isToday`) y la ordenación cronológica (`Comparable`).
- **Entidades y Agregados:**
    - `Task`: Oculta su estado interno mediante métodos de negocio (`markDone()`, `markUndone()`, `assignDeadline()`, `isPendingAndDueOn()`) evitando setters genéricos y aplicando el principio *Tell, Don't Ask*.
    - `Project`: Agrupa las tareas pertenecientes a un proyecto y gestiona su búsqueda y eliminación.
    - `TaskRepository` e `InMemoryTaskRepository`: Desacoplan el almacenamiento de tareas del resto de la aplicación.

## 2. Aislamiento de la Capa de Infraestructura y Principios SOLID
- **Frontera de los Primitivos:** La interacción por consola (`BufferedReader` y `PrintWriter`) y el parseo de comandos CLI se han aislado en `TaskConsole` (paquete `infrastructure`), única capa donde se manipulan cadenas de texto crudas para comunicarse con el usuario.
- **Separación Comando-Consulta (CQS):** Las operaciones que mutan estado (`markDone`, `assignDeadline`, `deleteTask`) no devuelven datos de consulta, mientras que las consultas (`findTask`, `allProjects`, `isPendingAndDueOn`) no producen efectos secundarios.
- **Principio Abierto/Cerrado (OCP) y Polimorfismo:** La visualización de tareas se abstrae mediante la interfaz `TaskView` con implementaciones intercambiables (`ProjectTaskView`, `DateTaskView`, `DeadlineTaskView`), permitiendo añadir nuevos criterios de agrupación u ordenación sin modificar el núcleo del sistema.

## 3. Estrategia de Pruebas
- **Pruebas de Sistema (`ApplicationTest`):** Validan el flujo completo de entrada/salida por consola mediante tuberías (`PipedInputStream` / `PipedOutputStream`) y un reloj fijo (`Clock.fixed`) para garantizar determinismo en comandos dependientes de fecha (`today`, `view by date`).
- **Pruebas Unitarias (`DomainModelTest`):** Verifican de forma aislada las invariantes de los *Value Objects* (rechazo de espacios y caracteres especiales en `TaskId`), las reglas de vencimiento de `Task` y el borrado en `TaskRepository`.