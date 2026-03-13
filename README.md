APIs Load Kata — Gatling Performance Tests
Descripción:

Proyecto de pruebas de carga sobre el flujo de autenticación de OrangeHRM usando Gatling 3.11.5 y Scala. Simula 50 usuarios concurrentes sostenidos durante 5 minutos ejecutando el ciclo completo de login: obtención del token CSRF, envío de credenciales y verificación del redirect.


Requisitos:

Para ejecutar el proyecto necesitas tener instalado Java 11 y Maven 3.8 o superior. Puedes verificar tu versión con java -version y mvn -version.

Ejecución local
Clona el repositorio y desde la raíz del proyecto ejecuta el siguiente comando. En PowerShell los argumentos -D deben ir entre comillas, de lo contrario Maven no los interpreta correctamente.

PowerShell (Windows)

mvn gatling:test "-Dgatling.simulationClass=apiKata.loginAuth.LoginAuthOrange"

Linux / macOS

mvn gatling:test -Dgatling.simulationClass=apiKata.loginAuth.LoginAuthOrange

Al finalizar, el reporte HTML se genera automáticamente en target/gatling/<nombre-simulacion>-<timestamp>/index.html. Ábrelo directamente en el navegador para ver las métricas.

