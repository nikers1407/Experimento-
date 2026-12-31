# ABEL VISION

Proyecto Android para análisis visual local en Xiaomi Pad 8.

## Objetivo

Aplicación de análisis de imágenes y vídeos importados por el usuario, con detección y seguimiento visual para pruebas offline.

## Modos previstos

- Clásico: procesamiento visual sin modelo de IA.
- IA local: inferencia en el dispositivo mediante ONNX Runtime.
- Ambos: comparación de los dos métodos.

## Controles previstos

- Sensibilidad
- Confianza mínima
- Suavizado
- Persistencia del seguimiento
- Filtro de movimiento
- Tamaño mínimo del objeto

## Límites

El proyecto se orienta al análisis de medios y datasets locales. No automatiza apuntado, disparos, retroceso ni entradas en partidas de juegos.

## Estado

- Captura de pantalla mediante MediaProjection con autorización explícita del usuario: código inicial añadido.
- Análisis clásico de diferencias entre fotogramas y asociación IoU: implementaciones base añadidas.
- La captura actual solo calcula cambios visuales globales; **no reconoce enemigos ni clases de objetos** y no presenta todavía cajas en una capa flotante.
- Inferencia ONNX, modelo entrenado, visualización de detecciones, integración completa de ajustes y pruebas en dispositivo siguen pendientes.
- No se implementa movimiento de mira, inyección de toques, disparo ni automatización de controles de juegos.
