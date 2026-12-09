# Ejercicio de versionamiento remoto

Registro del ejercicio realizado para la evidencia `GA7-220501096-AA1-EV05`.

## Paso 1. Repositorio remoto

El repositorio público del proyecto se vincula al repositorio local con el alias
`origin`:

```bash
git remote -v
```

## Paso 2. Publicación de cambios

```bash
git add .
git commit -m "Documenta el ejercicio EV05"
git push origin main
```

## Paso 3. Archivo de datos del aprendiz

Se crea el archivo `kotlin.txt` con el nombre y el correo del aprendiz, se agrega
al área de preparación, se confirma con el mensaje «Añadido datos.» y se publica
en el repositorio remoto.

```bash
git add .
git commit -m "Añadido datos."
git push origin main
```

## Paso 4. Verificación

El historial de confirmaciones se comprueba en la plataforma GitHub, en la
dirección https://github.com/yersonn29/Reviewly/commits/main.

## Resultado

Los tres pasos del ejercicio se ejecutaron sobre el repositorio público del
proyecto y cada cambio quedó registrado con su autor, su fecha y su mensaje.

## Nota

El ejercicio se realizó sin narración de voz: cada paso se explica en pantalla
con un título y una descripción breve antes de los comandos.

## Comandos ejecutados

| Paso | Comando | Resultado |
|---|---|---|
| 1 | `git remote -v` | `origin` apunta a https://github.com/yersonn29/Reviewly.git |
| 2 | `git add .` + `git commit` + `git push origin main` | Rama `main` sincronizada con el remoto |
| 3 | `git add .` + `git commit -m "Añadido datos."` + `git push` | Archivo `kotlin.txt` publicado |
| 4 | Historial en GitHub | Confirmaciones visibles con autor, fecha y mensaje |
