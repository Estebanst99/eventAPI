# CHALLENGE MICROSERVICE

Microservice that exposes an endpoint to retrieve events from an external provider and store them locally for querying.

## Technology

This microservice uses the following stack:

* Java 17
* Spring Boot 3
* PostgreSQL
* Maven
* OpenAPI (Swagger UI)

## Running Locally (IntelliJ)

This is a Spring Boot application. The main class is:

```
com.esteban.fever.EventChallengeApplication
```

http://localhost:8080/swagger-ui.html

### VM Options
To run the app using the `local` profile in IntelliJ, set these VM options:
```

```

## Application Configuration



## Development 

I'll create two tables in the PostgreSQL database: `events` and `zones`.The two tables will be linked via a foreign key relationship.
No permitir duplicados de (base_event_id, event_id)
Si intentas INSERT con combinación existente → SQL error
indice para mejorar performance de búsquedas por fecha
indice para buscar zonas de un evento específico


Sync Service va a llamar al provider externo y guardar los datos en la base de datos. La idea es que haga llamadas cada 
cierto tiempo para recoger nuevos eventos y actualizar los existentes.Asi que el servicio va a tener un scheduler que se ejecute cada X minutos (configurable, en este caso 5 mins).

Unit test para service classes, necesito crear unit tests para la logica faltante en eventService. 

Siguiente paso pasar al controller. 

Test pueden ser optimizados(EST:usa parametros para evitar repetir codigo).
Logger puede ser optimizado al igual que el manejo de excepciones. (EST: si hay tiempo crear custom exceptions para diferenciar errores de DB, errores de red, etc).


EST: TODO
-Escribir comentarios en ingles o español, no mezclar.
-Crear controller y logica faltante en service. 
-Borra RuntimeException si da tiempo it´s DISGUSTING! 
-Ordenar imports.
-Ordernar readme y escribirlo bien, en ingles?
-Crear archivos configuracion para profiles y logging, uno prod y otro local. Prod con context file syntax. Prod log level INFO y posiblemente mejor opcion Rolling File.