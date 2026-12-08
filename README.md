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

`curl -iL -X POST -G "http://localhost/api/v1/books/book"   --data-urlencode "title=The Pragmatic Programmer"   --data-urlencode "author=Andrew Hunt"`

```
HTTP/1.1 200 OK
Server: nginx/1.31.10
Date: Tue, 08 Dec 2026 19:32:54 GMT
Content-Type: text/plain
Content-Length: 10
Connection: keep-alive
```

`curl -iL http://localhost/api/v1/books/book?id=0`
```
HTTP/1.1 200 OK
Server: nginx/1.31.10
Date: Tue, 08 Dec 2026 19:33:24 GMT
Content-Type: text/plain
Content-Length: 79
Connection: keep-alive

{
  "id": 0,
  "title": "The Pragmatic Programmer",
  "author": "Andrew Hunt"
}
```
