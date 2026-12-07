# Casa de las Tortas — App Móvil 🎂

> **Trabajo Final — Programación de Dispositivos Móviles (3.er año)**
> Tecnicatura en Desarrollo de Software · Universidad de La Punta
> Alumno: **Leandro Troncoso**

Aplicación **Android nativa** (Java, arquitectura **MVVM**) que funciona como cliente del
marketplace **Casa de las Tortas** para el rol **Comprador**. No implementa la lógica de
negocio: consume la **API REST** (ASP.NET Core + JWT) de la plataforma.

### ¿Qué hace y cómo funciona?
El comprador inicia sesión (o se registra con verificación de correo), **explora el catálogo**
de tortas artesanales con búsqueda y filtros, ve el **detalle** con la ubicación del vendedor en
un mapa, arma su **carrito** y concreta el **pedido para retiro en el local**. Luego **sube el
comprobante** de pago, sigue el **estado del pedido** (Mis Compras + seguimiento), confirma la
**recepción** o, ante un problema, abre un **reclamo**. La app guarda el token JWT en el
dispositivo y lo adjunta en cada llamada protegida; el carrito se mantiene por sesión (cookie).

📄 **Documentación completa** (análisis, diagramas UML/DER, requerimientos, casos de uso):
ver `documento_final_casaDeLasTortas_ACTUALIZADO.doc` (entrega formal de la materia).

---

El sistema tiene **dos partes** que se clonan por separado:

1. **Servidor** (ASP.NET Core + MySQL) — la API REST con JWT.
2. **App Android** (este repositorio) — el cliente del **Comprador**.

> ⚠️ El servidor debe estar **corriendo primero**. La app no funciona sin él.

---

## 1) Servidor (correr primero)

**Requisitos:** .NET SDK 8, XAMPP (MySQL) o MySQL local.

```bash
git clone <URL-del-repo-servidor> CasaDeLasTortas
cd CasaDeLasTortas
```

1. Iniciá **MySQL** desde XAMPP.
2. Configurá la cadena de conexión en `appsettings.json` (usuario/clave/puerto de tu MySQL).
3. El esquema se crea/actualiza solo la primera vez **aplicando las migraciones** al iniciar la
   app (y se cargan datos de prueba). Si preferís hacerlo a mano: `dotnet ef database update`.
4. Levantá la **API**:
   ```bash
   dotnet run
   ```
   Queda escuchando en `http://localhost:5169` (o el puerto que muestre la consola).
   **Esto es lo único que necesita la app móvil.**

> **Opcional — plataforma web:** si además querés usar el sitio web (paneles de
> admin/vendedor/comprador), compilá su frontend (SPA en Vue 3 + Vite). Desde la carpeta
> `ClientApp`, ejecutá `npm install` y luego `npm run dev` (compila y observa los assets que
> sirve ASP.NET). **No es necesario para la app móvil.**

---

## 2) App Android

**Requisitos:** Android Studio, JDK 17, un dispositivo/emulador.

```bash
git clone <URL-del-repo-app> CasaDeLas
```

1. Abrí la carpeta **`CasaDeLas`** con Android Studio y esperá el *Gradle sync*.
2. Apuntá la app a tu servidor en
   [`ApiClient.java`](app/src/main/java/com/trabajopractico/casatortas/request/ApiClient.java):
   ```java
   public final static String BASE_URL = "http://TU_IP:5169/";
   ```
   - **Emulador:** usá `http://10.0.2.2:5169/`
   - **Celular real:** usá la **IP de tu PC** en la red WiFi (ej. `http://192.168.0.105:5169/`),
     con la PC y el celu en la **misma red**.
3. (Firebase) Habilitá **Email/Password** en la consola de Firebase del proyecto, para la
   verificación de correo en el registro.
4. Ejecutá ▶️ **Run app**.

---

## Notas

- Primer arranque: pantallas de **onboarding** (solo la primera vez), luego **login**.
- Podés **registrarte** desde la app (te llega un mail de verificación de Firebase; hay que
  **confirmarlo antes de ingresar**) o entrar con un comprador existente de la base.
- El carrito del servidor es por **sesión (cookie)**; la app ya la persiste automáticamente.
- **Stack:** Retrofit + Gson + OkHttp (cookies), Glide, Navigation Component (menú lateral),
  Google Maps, Firebase (Auth + Crashlytics).

---

**Usuario de prueba:** `comprador1@test.com` / `Password123!`
