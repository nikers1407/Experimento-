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

Estructura inicial y documentación. Los módulos de decodificación, detección, inferencia ONNX, tracking y overlay deben implementarse y probarse antes de considerar la app funcional.
