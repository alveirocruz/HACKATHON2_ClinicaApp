# ClinicaApp

Sistema de gestión de turnos médicos desarrollado en Java puro.

## Paquete principal

Este proyecto usa:

```text
generation.clinica
```

No usa:

```text
co.generation.clinica
```

## Cómo ejecutar

1. Abrir el proyecto en IntelliJ IDEA.
2. Marcar `src` como Sources Root.
3. Ejecutar la clase:

```text
generation.clinica.Main
```

## Estructura

```text
src/
 └── generation/clinica/
     ├── model/
     ├── interfaces/
     ├── service/
     ├── datos/
     └── Main.java
```

## Persistencia

Los archivos CSV se crean automáticamente en la carpeta `datos/` cuando sales usando la opción `0`.
