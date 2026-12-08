# Cómo publicar el repositorio en GitHub

**Proyecto:** YENNYSALAS_AA2_EV02  
**Repositorio previsto:** <https://github.com/yennysalas1996-hue/YENNYSALAS_AA2_EV02>

El proyecto está publicado en GitHub y la rama `main` está sincronizada. Esta
guía sirve para actualizarlo o, si se necesita, volver a publicarlo desde la
interfaz web o la línea de comandos.

---

## Opción A — Desde la interfaz web de GitHub

1. Ingresar a <https://github.com> con la cuenta `yennysalas1996-hue`.
2. Hacer clic en **New repository**.
3. Completar:
   - **Repository name:** `YENNYSALAS_AA2_EV02`
   - **Description:** `Evidencia GA7-220501096-AA2-EV02 - Gestión de inventario con Servlets y JSP`
   - **Visibility:** Public (o Private, según la indicación del instructor).
   - **No** marcar “Add a README file”, “Add .gitignore” ni “Choose a license”,
     porque el proyecto ya los incluye.
4. Hacer clic en **Create repository**.
5. Copiar la URL HTTPS que muestra GitHub.

---

## Opción B — Con GitHub CLI (`gh`)

Si tiene GitHub CLI instalado y autenticado:

```bat
gh auth login
gh repo create yennysalas1996-hue/YENNYSALAS_AA2_EV02 --public --source=. --remote=origin --push
```

> Si el repositorio ya existe, no ejecute `gh repo create`. En ese caso basta
> con `git push -u origin main`.

---

## Publicar desde la carpeta del proyecto

Abrir una terminal en la carpeta `YENNYSALAS_AA2_EV02` y ejecutar:

```bat
git remote add origin https://github.com/yennysalas1996-hue/YENNYSALAS_AA2_EV02.git
git branch -M main
git push -u origin main
```

Si el remoto ya existe:

```bat
git remote set-url origin https://github.com/yennysalas1996-hue/YENNYSALAS_AA2_EV02.git
git push -u origin main
```

Git solicitará credenciales. En Windows se recomienda usar **Git Credential
Manager**, que abre el navegador para autenticarse con GitHub. También se puede
usar un **Personal Access Token (PAT)** como contraseña:

1. GitHub → **Settings** → **Developer settings** → **Personal access tokens**
   → **Tokens (classic)** → **Generate new token**.
2. Permisos: `repo` (y `workflow` si se usará GitHub Actions).
3. Copiar el token y usarlo como contraseña cuando Git lo solicite.

> No guarde el token dentro del proyecto ni lo comparta. El archivo `.gitignore`
> ya excluye `.env` y archivos temporales.

---

## Verificar la publicación

```bat
git remote -v
git status
git log --oneline --decorate -n 10
```

Luego abrir en el navegador:

```text
https://github.com/yennysalas1996-hue/YENNYSALAS_AA2_EV02
```

Debe verse el `README.md`, las carpetas `src`, `docs` y los archivos de
configuración.

---

## Solución de problemas

| Problema | Solución |
|---|---|
| `remote: Repository not found` | Crear el repositorio en GitHub o verificar el nombre y el usuario. |
| `Authentication failed` | Usar Git Credential Manager o un PAT vigente. |
| `src refspec main does not match any` | Verificar que exista al menos un commit: `git log`. |
| `failed to push some refs` | Ejecutar `git pull --rebase origin main` y volver a intentar. |
| El repositorio tiene otro README | No inicializarlo con README al crearlo; si ya existe, hacer `git pull --rebase`. |

---

## Nota sobre la entrega

El archivo `ENLACE_REPOSITORIO.txt` contiene la URL que debe registrarse en la
plataforma de la evidencia. Si por alguna razón cambia el nombre del
repositorio, actualice también ese archivo y el `README.md`.
