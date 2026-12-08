# Kata 5 - Balanceo de carga dinámico con NGINX y Consul

## Objetivo de la entrega
El objetivo de esta kata consiste en la creación de un servidor simple Javalin usando NGINX y Consul.

## Cómo compilar y ejecutar
Ejecutar desde root del proyecto `mvn package -f pom.xml`<br>
Ejecutar en la ruta de Dockerfile `docker compose up -d --build`<br>

## Dependencias y versión de JDK
JDK Version 27

io.javalin 7.3.0<br>
org.slf4j 2.0.20<br>
com.google.code.gson 2.15.0<br>

## Estructura de la entrega y clases principales
```
├── docker-compose.yaml
├── Dockerfile
├── main
│   ├── java
│   │   ├── Main.java
│   │   └── ulpgc
│   │       └── software
│   │           ├── Book.java
│   │           └── BookServer.java
│   └── resources
├── nginx.conf
└── test
    └── java
```
## Enlace al vídeo explicativo de máximo 7 minutos
## Descripción breve de cómo se repitió la kata
Rep-1: Añadida implementación de autores<br>
Rep-2: Cambio de puertos<br>
Rep-3: Mejora general de servidor<br>

## Evidencias de verificación o pruebas realizadas
