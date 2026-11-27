# Política de Seguridad y Gestión del Repositorio

Este documento describe las medidas aplicadas en este repositorio para proteger datos sensibles, gestionar los permisos de acceso del equipo y garantizar la integridad y recuperación del código y la documentación.


## 1. Protección de Datos Sensibles (`.gitignore`)

Para evitar fugas de información confidencial, conflictos de entorno y acumulación de ficheros innecesarios en el historial de Git, se ha configurado un archivo `.gitignore` que excluye automáticamente los siguientes tipos de archivos del control de versiones:

* **Contraseñas, credenciales y claves privadas (`.env`, `.env.*`, `*.pem`, `*.key`, `secrets/`):**
  * **Motivo de exclusión:** Subir credenciales, *tokens* de API o certificados al repositorio expone el sistema a accesos no autorizados. Incluso si se eliminan en un *commit* posterior, permanecen visibles en el historial de Git. En su lugar, se utiliza una plantilla segura (`.env.example`) sin valores reales.
* **Configuraciones locales de entorno e IDE (`.vscode/`, `.idea/`, `.DS_Store`, `Thumbs.db`):**
  * **Motivo de exclusión:** Cada desarrollador utiliza su propio sistema operativo, editor y rutas locales. Versionar estos archivos provoca conflictos constantes al fusionar ramas y puede filtrar rutas internas de los equipos.
* **Ficheros temporales, registros y cachés (`*.log`, `*.tmp`, `*.temp`, `*.bak`, `*.swp`, `__pycache__/`, `node_modules/`):**
  * **Motivo de exclusión:** Son archivos generados dinámicamente durante la ejecución o instalación de dependencias que cambian de forma continua, no forman parte del código fuente y aumentan innecesariamente el tamaño del repositorio.
* **Binarios y artefactos compilados (`*.exe`, `*.dll`, `*.so`, `*.dylib`, `*.bin`, `*.class`, `*.o`, `*.out`, `dist/`, `build/`, `target/`):**
  * **Motivo de exclusión:** Git está diseñado para gestionar texto plano y código fuente, no archivos binarios pesados. Los ejecutables dependen de la plataforma de destino y deben generarse mediante procesos de compilación o integración continua (CI/CD).

---

## 2. Control de Acceso y Gestión de Permisos

La gestión de colaboradores en el repositorio sigue el **principio de mínimo privilegio**, asignando a cada integrante únicamente los permisos necesarios para desempeñar su función:

| Nivel de permiso | Capacidades y restricciones | Rol recomendado en el equipo |
| :--- | :--- | :--- |
| **Solo lectura (*Read*)** | Permite visualizar y clonar el código, consultar la documentación y abrir *issues*, pero impide realizar *push* o modificar ramas y ajustes. | Auditores, revisores externos, clientes o perfiles de consulta que solo necesitan supervisar el proyecto. |
| **Escritura (*Write*)** | Permite crear ramas, subir *commits* (*push*) y abrir o comentar *pull requests*, sin acceso a la configuración crítica ni gestión de permisos. | Desarrolladores y redactores técnicos del equipo que trabajan diariamente en el código y la documentación. |
| **Administrador (*Admin*)** | Control total sobre el repositorio: gestión de colaboradores, reglas de protección de ramas, secretos y eliminación del repositorio. | Responsable técnico (*Tech Lead*), mantenedor principal o administrador de la organización. |

---

## 3. Buenas Prácticas para Proteger la Documentación y el Código

Para asegurar que tanto el código fuente como la documentación técnica (`README.md`, `SECURITY.md`, guías) mantengan su integridad y trazabilidad:

1. **Protección de ramas principales (`main`):**
   * Se restringe el *push* directo sobre la rama `main` y se bloquea el *force push* (`git push --force`) para evitar la sobrescritura destructiva del historial de cambios.
2. **Revisión obligatoria mediante *Pull Requests* (PR):**
   * Cualquier modificación en código o documentación debe realizarse en una rama secundaria y integrarse mediante un *Pull Request* revisado y aprobado por al menos otro miembro del equipo antes de su fusión.
3. **Documentación versionada junto al código:**
   * Toda la documentación reside en el propio repositorio en formato Markdown, garantizando control de cambios, autoría por *commit* y sincronización con cada versión del proyecto.
4. **Control de credenciales y secretos:**
   * Uso exclusivo de *GitHub Secrets* o variables de entorno locales fuera del seguimiento de Git, evitando escribir contraseñas o claves directamente en el código o en guías de configuración.

---

## 4. Plan de Recuperación ante Pérdida de Datos o Errores Graves

En caso de borrado accidental, corrupción de datos o introducción de errores críticos en el repositorio, la recuperación se garantiza mediante los siguientes mecanismos:

* **Naturaleza distribuida de Git:** Cada clon actualizado en los equipos locales de los colaboradores contiene una copia íntegra del repositorio y de todo su historial de *commits*, permitiendo restaurar el proyecto completo hacia un nuevo remoto si fuera necesario.
* **Copias de seguridad periódicas (*Mirror* / *Bundle*):** Se realizan respaldos externos programados mediante `git clone --mirror` o empaquetados completos con `git bundle create respaldo.bundle --all` almacenados fuera de GitHub.
* **Reversión segura de cambios erróneos:**
  * Ante un *commit* o fusión defectuosa en `main`, se utiliza `git revert <hash_commit>` para deshacer los cambios de forma limpia sin alterar el historial compartido.
  * Ante la pérdida accidental de referencias o ramas locales, se recurre a `git reflog` para localizar y restaurar el estado previo.
* **Respuesta ante exposición accidental de datos sensibles:** Si un archivo confidencial llegara a subirse por error, se revocan y rotan de inmediato las credenciales comprometidas y se purga el archivo del historial completo mediante `git filter-repo` antes de forzar la actualización del remoto.
