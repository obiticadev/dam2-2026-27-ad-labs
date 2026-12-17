# Idea: lanzador de OpenCode para ejercicios .NET MAUI

**Estado:** propuesta para integrar más adelante.

## Objetivo

Completar un ejercicio sencillo de .NET MAUI desde un equipo Windows con Visual Studio instalado, sin instalar OpenCode ni iniciar sesión en un navegador en cada equipo. El agente debe empezar a escribir código cuanto antes y dejar el proyecto preparado para que la persona lo compile después en Visual Studio.

El caso habitual es una aplicación de unas tres pantallas con un `CollectionView`, operaciones de alta, consulta, edición y borrado, y persistencia local en JSON o en un fichero de texto si el enunciado lo exige.

## Entradas

- **Proyecto base:** preferiblemente un proyecto que ya compila, con alguna parte del ejercicio hecha o con una estructura reutilizable. También puede servir un proyecto MAUI vacío.
- **Enunciado:** un PDF o un HTML. El PDF puede contener tanto el texto como las capturas; si el HTML referencia imágenes locales, deben estar disponibles junto con él y el lanzador debe pasárselas al agente.
- **Instrucciones reutilizables:** un `tarea.md` con los criterios que se aplican a todos los ejercicios.

## Flujo previsto

1. Abrir `Lanzar.bat` con doble clic. El lanzador inicia el script de PowerShell y busca el proyecto y el enunciado en la misma carpeta. Si encuentra varios candidatos, pide seleccionar uno en vez de adivinar.
2. Ejecutar el binario portátil de OpenCode V2 incluido en el paquete para la arquitectura del equipo. Usar la API de Gemini, con la clave en `GEMINI_API_KEY` o solicitándola de forma oculta si no está disponible. La clave no debe incluirse en el script, en el ejecutable ni en el repositorio.
3. Pasar al agente las instrucciones, el enunciado y las capturas. El agente compara lo pedido con lo que ya hay, reutiliza el código que funciona y modifica solo lo necesario.
4. Hacer una revisión estática breve y mostrar un resumen de los cambios y de las decisiones inferidas. La ejecución termina sin compilar ni arrancar la app, sin instalar dependencias y sin pedir permisos de administrador.

## Instrucción base para `tarea.md`

> Completa el proyecto existente según el enunciado y las capturas. Reutiliza las pantallas, modelos, navegación y persistencia que ya funcionan. Mantén la versión de .NET y la configuración del proyecto. Si falta una indicación, deduce el comportamiento más sencillo que encaje con las pantallas y anótalo en el resumen. No añadas paquetes si el proyecto puede resolverlo con lo que ya tiene. No compiles ni ejecutes la app.
>
> Antes de terminar, comprueba que las clases de XAML y C# coinciden; que los botones, enlaces de datos y rutas apuntan a elementos existentes; y que las operaciones de alta, edición y borrado actualizan la lista y el fichero. Comprueba también el primer arranque sin fichero de datos. Resume los archivos cambiados y los supuestos que hayas hecho.

## Resultado esperado

El proyecto queda modificado en la carpeta local y listo para abrirlo y compilarlo manualmente. Partir de una base que ya compila reduce el riesgo de fallo; la revisión estática no sustituye la compilación. Para ejecutar el lanzador, el equipo debe permitir PowerShell y el binario portátil, y tener conexión a la API de Gemini.
