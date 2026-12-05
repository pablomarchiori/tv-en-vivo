# TV en Vivo 1.6

Lanzador de Mirada Nerd — https://www.marchiori.ar

Compatible con Android TV y Android móvil. Lista compacta con logos, 28 canales de video y 6 radios (8 señales de audio). La TV se abre en YouTube o VLC; las radios se reproducen en Media3/ExoPlayer sin navegador ni VLC.

- Se retiró Canal C; se conservó Canal U.
- Se agregaron Telefe Noticias, Canal Rural y Vorterix en video como accesos a YouTube, sin garantía de emisión permanente.
- YouTube abre la versión para el dispositivo, con alternativa a la otra aplicación. IPTV requiere VLC.
- Se conservaron las ocho fuentes IPTV de 1.4. Para eltrece, Net TV, Telefe y Canal 26 se aclara que YouTube incluye programas o fragmentos. Canal U conserva su acceso a contenidos.
- Favoritos: seleccionar la estrella de cada canal (o mantener OK) y marcar o desmarcar las fuentes exactas. Guardar aplica todos los cambios. Cada fuente puede guardarse de forma independiente. Los accesos normales no recuerdan una fuente preferida. Último canal o radio conserva la fuente abierta (para video no se verifica reproducción dentro de la aplicación externa).
- Radio: pantalla propia oscura, logo, metadatos si la señal los entrega, controles táctiles, cambio de señal con flechas, pausa y pantalla negra. Tras 30 segundos se ocultan los controles y se desplaza suavemente el panel. La representación gráfica es decorativa, no mide el audio. No se impide el protector de pantalla del sistema; la continuidad del audio con suspensión o segundo plano depende de Android. Atrás libera el reproductor.
- Los logos pertenecen a sus respectivos titulares y se incluyen en el APK cuando se obtienen correctamente; las fuentes están en logos-sources.json. Eltres RGB-grad (positivo).png: EdicionSeptiembre, CC BY-SA 4.0; Radio El Observador 107.9.png: AutónomoDigital, CC BY-SA 4.0. Se redimensionan para identificación.
- Firma Mirada Nerd al pie y ayuda de retorno desde YouTube (aproximadamente cuatro pulsaciones de Atrás).

## Cambios 1.6

- Se agregaron Telemax y Canal 9 de Río Cuarto, con IPTV confirmado por el usuario. Canal 10 conserva YouTube.
- Play Radio FM pasa a la primera posición de Radio y música.
- Se sustituyeron las fuentes de logos de Rock & Pop, Vorterix y Aspen por direcciones específicas de cada emisora.
- La estrella de cada canal abre un selector de favoritos por fuente; los accesos favoritos se distinguen de Último acceso. Se conserva la misma clave de preferencias de 1.5.
- Listas externas → IPTV-org Argentina: abre el M3U RAW en VLC para explorar la lista externa completa, independientemente de la grilla seleccionada. Su disponibilidad y contenido dependen de IPTV-org.

## Instalación

GitHub Actions → Build APK → artifact tv-en-vivo (solo APK).

```
adb install -r tv-en-vivo.apk
```

APK de prueba firmado con clave debug. Si falla la actualización por firma distinta, desinstalar ar.marchiori.tvenvivo e instalar nuevamente. Esto borra los favoritos y el historial de esa instalación.
