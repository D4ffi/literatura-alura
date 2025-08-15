# Literatura Alura

Una aplicación de gestión de literatura construida con Spring Boot que permite consultar libros y autores a través de la API Gutendx desde una interfaz de terminal.

## Objetivo

Desarrollar una aplicación de consola para:
- Buscar libros
- Encontrar autores
- Guardar autores favoritos
- Listar libros por idiomas
- Listar autores vivos en un año determinado

## Tecnologías

- **Java**: 17
- **Spring Boot**: 3.5.4
- **Base de datos**: PostgreSQL
- **ORM**: Spring Data JPA
- **Herramienta de construcción**: Maven
- **Dependencias adicionales**: Lombok, Spring Boot DevTools

## Ejecución

### Prerrequisitos
- Java 17 instalado
- PostgreSQL servidor ejecutándose
- Base de datos configurada según `application.properties`

## API Gutendx

La aplicación consume la API pública de Gutendx para obtener información sobre libros del dominio público.

## Uso

Una vez ejecutada, la aplicación te guiará a través de una interfaz de terminal interactiva para realizar las diferentes operaciones disponibles.