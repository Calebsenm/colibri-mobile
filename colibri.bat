@echo off
REM Wrapper de la CLI de colibriUI (requiere haber hecho `mvn install` en este repo).
java -jar "%~dp0cli\target\colibri-cli.jar" %*
