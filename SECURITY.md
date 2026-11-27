# Política de Seguridad y Gestión del Repositorio

Este documento describe las medidas aplicadas en este repositorio para proteger datos sensibles, gestionar los permisos de acceso del equipo y garantizar la integridad y recuperación del código y la documentación.

---

## 1. Protección de Datos Sensibles (`.gitignore`)

Para evitar fugas de información confidencial, conflictos de entorno y acumulación de ficheros innecesarios en el historial de Git, se ha configurado un archivo `.gitignore` que excluye automáticamente los siguientes tipos de archivos del control de versiones:

- **Contraseñas, credenciales y claves privadas (`.env`, `.env.*`, `*.pem`, `*.key`, `secrets/`):**
  - **Motivo de exclusión:** Subir credenciales, *tokens* de API o certificados al repositorio expone el sistema a accesos no autorizados. Incluso si se eliminan en un *commit* posterior, permanecen visibles en el historial de Git. En su lugar, se utiliza una plantilla segura (`.env.example`) sin valores reales.
- **Configuraciones locales de entorno e IDE (`.vscode/`, `.idea/`, `.DS_Store`, `Thumbs.db`):**
  - **Motivo de exclusión:** Cada desarrollador utiliza su propio sistema operativo, editor y rutas locales. Versionar estos archivos provoca conflictos constantes al fusionar ramas y puede filtrar rutas internas de los equipos.
- **Ficheros temporales, registros y cachés (`*.log`, `*.tmp`, `*.temp`, `*.bak`, `*.swp`, `__pycache__/`, `node_modules/`):**
  - **Motivo de exclusión:** Son archivos generados dinámicamente durante la ejecución o instalación de dependencias que cambian de forma continua, no forman parte del código fuente y aumentan innecesariamente el tamaño del repositorio.
- **Binarios y artefactos compilados (`*.exe`, `*.dll`, `*.so`, `*.dylib`, `*.bin`, `*.class`, `*.o`, `*.out`, `dist/`, `build/`, `target/`):**
  - **Motivo de exclusión:** Git está diseñado para gestionar texto plano y código fuente, no archivos binarios pesados. Los ejecutables dependen de la plataforma de destino y deben generarse mediante procesos de compilación o integración continua (CI/CD).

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
   - Se restringe el *push* directo sobre la rama `main` y se bloquea el *force push* (`git push --force`) para evitar la sobrescritura destructiva del historial de cambios.
2. **Revisión obligatoria mediante *Pull Requests* (PR):**
   - Cualquier modificación en código o documentación debe realizarse en una rama secundaria e integrarse mediante un *Pull Request* revisado y aprobado por al menos otro miembro del equipo antes de su fusión.
3. **Documentación versionada junto al código:**
   - Toda la documentación reside en el propio repositorio en formato Markdown, garantizando control de cambios, autoría por *commit* y sincronización con cada versión del proyecto.
4. **Control de credenciales y secretos:**
   - Uso exclusivo de *GitHub Secrets* o variables de entorno locales fuera del seguimiento de Git, evitando escribir contraseñas o claves directamente en el código o en guías de configuración.

---

## 4. Garantía de Recuperación del Repositorio ante Pérdida de Datos o Errores Graves

Para asegurar la continuidad del proyecto y evitar la pérdida irreversible de información ante fallos técnicos, eliminaciones accidentales o errores críticos en el historial, la recuperación del repositorio se garantiza mediante cuatro mecanismos complementarios:

### 4.1. Arquitectura distribuida de Git (Clones locales íntegros)
A diferencia de los sistemas centralizados, Git es un sistema de control de versiones distribuido. Cada miembro del equipo que dispone de un clon actualizado del repositorio en su equipo local posee una copia completa del proyecto, incluyendo todas las ramas, etiquetas (*tags*) e historial íntegro de *commits*.
- **Procedimiento de restauración:** En caso de caída del servidor remoto o borrado accidental del repositorio en GitHub, es posible crear un nuevo repositorio remoto y restaurar todo el historial y las ramas ejecutando `git push --mirror` desde cualquier copia local actualizada.

### 4.2. Copias de seguridad externas periódicas (*Mirror* y *Bundles*)
De forma complementaria a la infraestructura en la nube de GitHub, se realizan respaldos periódicos almacenados fuera de la plataforma (en servidores locales o almacenamiento cifrado en la nube) mediante dos formatos estándar de Git:
- **Clonación espejo (`git clone --mirror`):** Genera una copia exacta de todas las referencias internas, ramas y etiquetas del repositorio remoto, actualizable de manera incremental con `git remote update`.
- **Empaquetado en archivo único (`git bundle create respaldo.bundle --all`):** Permite exportar el historial completo del repositorio a un único fichero binario portable y verificable (`git bundle verify`), desde el cual se puede volver a clonar el proyecto íntegro sin depender de conexión a GitHub.

### 4.3. Reversión controlada de errores y recuperación de historial
Cuando se introducen cambios defectuosos, fusiones erróneas o se pierden referencias dentro del propio repositorio, Git permite volver a un estado estable sin destruir la trazabilidad:
- **Deshacer *commits* publicados (`git revert <hash_commit>`):** Crea un nuevo *commit* que revierte exactamente los cambios de una confirmación errónea en ramas compartidas como `main`, manteniendo intacto el historial y evitando conflictos al resto del equipo.
- **Recuperación de referencias perdidas (`git reflog`):** Permite consultar el registro local de movimientos del puntero `HEAD` para localizar *commits* huérfanos tras un `git reset` accidental o el borrado de una rama, restaurándolos mediante `git checkout -b rama-recuperada <hash>`.
- **Etiquetas de versión (*Tags*):** Los hitos estables del proyecto se marcan mediante etiquetas (`git tag -a v1.0`), facilitando el despliegue o retorno inmediato a una versión funcional conocida.

### 4.4. Protocolo ante exposición accidental de datos sensibles
Si a pesar de las reglas de `.gitignore` se subiera por error un archivo confidencial (contraseñas, claves privadas o *tokens*):
1. **Revocación inmediata:** Se invalidan y rotan las credenciales expuestas, ya que se consideran comprometidas desde el momento en que llegan al remoto.
2. **Limpieza del historial:** Dado que un borrado normal deja el archivo accesible en *commits* anteriores, se purga completamente del historial de Git mediante `git filter-repo --path <archivo> --invert-paths` y se actualiza el repositorio remoto de forma controlada.
