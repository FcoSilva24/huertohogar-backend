# Despliegue de Huerto Hogar en AWS (EC2 + RDS)

```
Navegador → Nginx :80 (EC2) ─┬─ /            → React (/var/www/huertohogar)
                             ├─ /api/        → Spring Boot 127.0.0.1:8080
                             └─ /swagger-ui  → Spring Boot 127.0.0.1:8080
Spring Boot → MySQL en RDS :3306
```

Se administra con **MobaXterm** (SSH, puerto 22) y **MySQL Workbench** (puerto 3306).
Sigue las 4 partes de la guía de clase; aquí van los valores de este proyecto.

## 0. Recursos en AWS

**EC2:** Ubuntu Server 24.04 LTS, t3.micro, par de claves `.pem`.
Grupo de seguridad: SSH (22) y HTTP (80). El 8080 queda cerrado.

**RDS:** MySQL 8.4, plantilla *Capa gratuita*, usuario `admin`, *Acceso público: Sí*,
grupo de seguridad nuevo y *Nombre de base de datos inicial* `huertohogar` (en minúsculas).

Reglas de entrada del grupo de seguridad de RDS:

| Tipo | Puerto | Origen | Para qué |
|---|---|---|---|
| MYSQL/Aurora | 3306 | Mi IP | MySQL Workbench desde tu PC |
| MYSQL/Aurora | 3306 | Grupo de seguridad de la EC2 | El backend |

**Workbench:** Hostname = Endpoint de RDS, puerto 3306, usuario `admin`.

## 1. Instalaciones en el servidor

```bash
sudo apt update && sudo apt upgrade -y
sudo apt install -y openjdk-21-jre-headless nginx unzip
sudo systemctl enable --now nginx

# Swap de 1 GB: la instancia tiene solo 1 GB de RAM
sudo fallocate -l 1G /swapfile && sudo chmod 600 /swapfile
sudo mkswap /swapfile && sudo swapon /swapfile
echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab

# Usuario sin login para el servicio, y carpetas
sudo useradd -r -s /usr/sbin/nologin springapp
sudo mkdir -p /opt/huertohogar-backend /var/www/huertohogar
sudo chown -R ubuntu:springapp /opt/huertohogar-backend && sudo chmod 2775 /opt/huertohogar-backend
sudo chown -R ubuntu:www-data /var/www/huertohogar && sudo chmod 2775 /var/www/huertohogar
```

No se instala `mysql-server`: la base está en RDS.

## 2. Microservicio

En tu PC (PowerShell, carpeta `huertohogar-backend`):

```powershell
.\mvnw.cmd clean package -DskipTests
$llave = "RUTA\A\tu-llave.pem"
scp -i $llave target\huertohogar-backend-1.0.0.jar ubuntu@IP-PUBLICA:/opt/huertohogar-backend/app.jar
```

Si `scp` dice *UNPROTECTED PRIVATE KEY FILE*:

```powershell
icacls $llave /inheritance:r /grant:r "$($env:USERNAME):R"
icacls $llave /remove *S-1-5-11 *S-1-5-32-545 *S-1-1-0
```

En el servidor, crea el servicio con el contenido de `despliegue/huertohogar-backend.service`,
completando el Endpoint, la clave de RDS y un secreto generado con `openssl rand -base64 48`:

```bash
sudo nano /etc/systemd/system/huertohogar-backend.service
sudo chmod 600 /etc/systemd/system/huertohogar-backend.service
sudo systemctl daemon-reload
sudo systemctl enable --now huertohogar-backend
sudo journalctl -u huertohogar-backend -f      # esperar "Started HuertoHogarApplication"
curl -i http://127.0.0.1:8080/api/v1/productos
```

Al primer arranque se crean las 5 tablas en RDS y se cargan los productos y usuarios de prueba.

## 3. Web React

En tu PC (carpeta `huertohogar-react`). `scp -r dist/*` no funciona bien en Windows, así que se sube como zip:

```powershell
npm run build
Compress-Archive -Path dist\* -DestinationPath web.zip -Force
scp -i $llave web.zip ubuntu@IP-PUBLICA:/tmp/
```

En el servidor:

```bash
unzip -l /tmp/web.zip                          # index.html debe estar suelto, no en dist/
rm -rf /var/www/huertohogar/*
unzip -o /tmp/web.zip -d /var/www/huertohogar
rm /tmp/web.zip
```

## 4. Nginx

Crea el sitio con el contenido de `despliegue/nginx-huertohogar.conf`:

```bash
sudo nano /etc/nginx/sites-available/huertohogar
sudo rm /etc/nginx/sites-enabled/default
sudo ln -s /etc/nginx/sites-available/huertohogar /etc/nginx/sites-enabled/
sudo nginx -t && sudo systemctl reload nginx
```

## 5. Verificar

| Dónde | Comando o dirección | Resultado esperado |
|---|---|---|
| Servidor | `curl -I http://localhost/` | 200, text/html |
| Servidor | `curl -i http://localhost/api/v1/productos` | JSON de productos |
| Servidor | `sudo ss -tlnp \| grep -E ':80\|:8080'` | nginx en `0.0.0.0:80`, java en `127.0.0.1:8080` |
| PC | `curl.exe --max-time 5 http://IP-PUBLICA:8080/api/v1/productos` | Debe fallar (8080 cerrado) |
| Navegador | `http://IP-PUBLICA` | La tienda con productos |
| Navegador | `http://IP-PUBLICA/swagger-ui.html` | Los endpoints |
| Navegador | F5 en `/admin/productos` | Sigue en la misma vista |

## Al volver a iniciar el Learner Lab

- La EC2 vuelve a encenderse sola, pero con **otra IP pública**. No hay que recompilar nada:
  React llama a `/api` y el backend y Nginx arrancan solos.
- RDS no se detiene sola al terminar la sesión del lab.
- Si usas Workbench desde otra red, agrega tu IP nueva al grupo de seguridad de RDS.
- Nunca *Terminar* la instancia ni *Eliminar* la base: eso borra todo.

## Publicar una versión nueva

- **Backend:** compilar, subir `app.jar` con `scp` y `sudo systemctl restart huertohogar-backend`.
- **Frontend:** repetir la parte 3. Nginx no necesita reiniciarse; en el navegador, Ctrl+F5.

## Problemas comunes

| Síntoma | Causa |
|---|---|
| `Communications link failure` en los logs | La EC2 no llega a RDS: revisar la regla 3306 del grupo de RDS |
| `Access denied for user 'admin'` | La clave de `DB_CONTRASENA` no coincide con la de RDS |
| La web muestra *502 Bad Gateway* | El backend está detenido: `sudo systemctl status huertohogar-backend` |
| `nginx -t`: *duplicate default server* | Falta borrar `/etc/nginx/sites-enabled/default` |
| F5 en una ruta interna da 404 | Falta el `try_files ... /index.html` en Nginx |
| Swagger muestra la tienda en vez de los endpoints | Falta el bloque `location ~ ^/(swagger-ui\|v3/api-docs)` |
