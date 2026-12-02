# Página pública de la droguería

Página de presentación para los clientes: HTML y CSS estáticos, sin servidor ni base de datos.
No forma parte de la aplicación de inventario (Spring Boot); se publica por separado.

## Antes de publicar

1. Abre `index.html` y cambia `NUMERO_WHATSAPP` (al final del archivo) por el número real:
   indicativo del país más el celular, sin espacios ni `+`. Ejemplo: `573001234567`.
   Ese número se aplica a los tres botones de WhatsApp.
2. El mensaje predeterminado del pedido está en `MENSAJE`, en el mismo bloque.
3. Si la dirección cambia, actualiza el texto, el enlace "Abrir en Google Maps" y las coordenadas del `src`
   del mapa (`<iframe>` de la sección "Visítanos"): `q=latitud,longitud`.

## Publicar en Cloudflare Pages

1. En Cloudflare: Workers & Pages > Create > Pages > Connect to Git, y elige este repositorio.
2. Framework preset: `None`. Build command: vacío. Build output directory: `sitio-publico`.
3. Cada cambio que se suba a la rama configurada se publica solo.

Para ver la página en local basta con abrir `index.html` en el navegador.
