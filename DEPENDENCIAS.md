# Dependencias y construcción de AMPADMIN

El proyecto usa NetBeans y Ant, con nivel de fuente y de destino Java 22. Para reproducir el entorno de destino, usar JDK 22 y Ant 1.10 o posterior. Las bibliotecas de la aplicación se resuelven desde el repositorio mediante las rutas relativas de `nbproject/project.properties`.

| Biblioteca | Archivo | Licencia y origen |
| --- | --- | --- |
| AbsoluteLayout | `lib/AbsoluteLayout.jar` | Apache-2.0. Es la copia exacta de Apache NetBeans 29, build `29-e45e218307fce4891f6ea1d58efb5ff7031518e2`, módulo Form `1.88.0.4`. El JAR carece de versión propia en el manifiesto. Se conservan sus textos [LICENSE](lib/AbsoluteLayout-LICENSE.txt) y [NOTICE](lib/AbsoluteLayout-NOTICE.txt). |
| JFreeChart 1.5.6 | `lib/jfreechart-1.5.6.jar` | LGPL-2.1 o posterior. La copia local coincide con el SHA-256 publicado para `org.jfree:jfreechart:1.5.6`. [Licencia](lib/JFreeChart-LICENSE.txt) · [Código fuente de la versión](https://github.com/jfree/jfreechart/tree/v1.5.6) · [Maven Central](https://central.sonatype.com/artifact/org.jfree/jfreechart/1.5.6) |
| iText 5.5.13.3 | `libb/itextpdf-5.5.13.3.jar` | AGPL-3.0 o licencia comercial de iText. Se usa el binario existente. |
| JCalendar 1.4 | `lib/jcalendar-1.4/jcalendar-1.4.jar` | LGPL-2.1 o posterior. |
| JGoodies Common 1.2.0 | `lib/jcalendar-1.4/jgoodies-common-1.2.0.jar` | BSD de tres cláusulas. |
| Microsoft JDBC 13.4.0.jre11 | `lib/mssql-jdbc-13.4.0.jre11.jar` | MIT para el driver Java. |

Los JAR existentes de JGoodies Looks 2.4.1 (BSD de tres cláusulas), JUnit 4.6 (CPL-1.0) y las copias, fuentes y Javadoc de JDBC se conservan fuera del classpath de la aplicación.

- SHA-256 de AbsoluteLayout: `cbe5600e86eb64761e11e4cb046804a070bc214e00b9fa61413b59017089dfd1`.
- SHA-256 de JFreeChart: `be7ae6310ca005ac98eceb74fa514af88cad098c808845786f762ca08a5b4bb3`.

## Compilar y distribuir

En NetBeans, abrir el proyecto Ant y ejecutar **Clean and Build**. En consola, usar el Ant de la instalación o uno compatible. Para generar la distribución desde consola, pasar la ubicación de la tarea **CopyLibs** de NetBeans como propiedad de Ant.

```powershell
ant clean compile
ant "-Dlibs.CopyLibs.classpath=<ruta al JAR CopyLibs de NetBeans>" jar
```

El JAR de la tarea se llama `org-netbeans-modules-java-j2seproject-copylibstask.jar` y suele estar en `java/ant/extra/` de NetBeans. Es una dependencia de empaquetado. El manifiesto de `dist/AMPADMIN.jar` debe declarar `Main-Class: Presentacion.PPanelAMP` y un `Class-Path` relativo a los seis JAR de `dist/lib/`. Distribuir ambas cosas juntas, con este documento y los avisos y textos de licencia aplicables. Mantener JFreeChart como JAR separado y ofrecer acceso al código fuente correspondiente al distribuirlo.

## Ejecutar con autenticación integrada en Windows

La configuración privada de NetBeans va en `nbproject/private/private.properties`, que Git ignora. Para el entorno local que usa `AMPADMIN_TEST`, la propiedad Java se escribe así en ese archivo:

```properties
run.jvmargs=-Djava.library.path=C:\\JDBC_AUTH
```

Desde consola, pasar la misma ubicación al arrancar el JAR distribuido. El DLL local `mssql-jdbc_auth-13.4.0.x64.dll` debe coincidir con la versión del driver y la arquitectura de la JVM.

```powershell
java "-Djava.library.path=C:\JDBC_AUTH" -jar dist/AMPADMIN.jar
```

La selección de `AMPADMIN_TEST` depende de la configuración local de conexión incorporada al compilar. Para validar el acceso, confirmar primero el destino y usar únicamente comprobaciones de lectura.
