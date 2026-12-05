# TV en Vivo 1.5

Lanzador de Mirada Nerd — https://www.marchiori.ar

Compatible con Android TV y Android móvil. Lista compacta con logos, 26 canales de video y 6 radios (8 señales de audio). La TV se abre en YouTube o VLC; las radios se reproducen en Media3/ExoPlayer sin navegador ni VLC.

- Se retiró Canal C; se conservó Canal U.
- Se agregaron Telefe Noticias, Canal Rural y Vorterix en video como accesos a YouTube, sin garantía de emisión permanente.
- YouTube abre la versión para el dispositivo, con alternativa a la otra aplicación. IPTV requiere VLC.
- Se conservaron las ocho fuentes IPTV de 1.4. Para eltrece, Net TV, Telefe y Canal 26 se aclara que YouTube incluye programas o fragmentos. Canal U conserva su acceso a contenidos.
- Favoritos: mantener OK o pulsación larga y elegir la fuente exacta. Cada fuente puede guardarse de forma independiente. Los accesos normales no recuerdan una fuente preferida. Último canal o radio conserva la fuente abierta (para video no se verifica reproducción dentro de la aplicación externa).
- Radio: pantalla propia oscura, logo, metadatos si la señal los entrega, controles táctiles, cambio de señal con flechas, pausa y pantalla negra. Tras 30 segundos se ocultan los controles y se desplaza suavemente el panel. La representación gráfica es decorativa, no mide el audio. No se impide el protector de pantalla del sistema; la continuidad del audio con suspensión o segundo plano depende de Android. Atrás libera el reproductor.
- Los logos pertenecen a sus respectivos titulares y se incluyen en el APK cuando se obtienen correctamente; las fuentes están en logos-sources.json. Eltres RGB-grad (positivo).png: EdicionSeptiembre, CC BY-SA 4.0; Radio El Observador 107.9.png: AutónomoDigital, CC BY-SA 4.0. Se redimensionan para identificación.
- Firma Mirada Nerd al pie y ayuda de retorno desde YouTube (aproximadamente cuatro pulsaciones de Atrás).

## Instalación

GitHub Actions → Build APK → artifact tv-en-vivo (solo APK).

```
adb install -r tv-en-vivo.apk
```

APK de prueba firmado con clave debug. Si falla la actualización por firma distinta, desinstalar ar.marchiori.tvenvivo e instalar nuevamente. Esto borra los favoritos y el historial de esa instalación.
