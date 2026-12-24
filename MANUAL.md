# Manual de Usuario — StyleManagement

## ¿Qué es StyleManagement?
StyleManagement es una aplicación web diseñada para ayudar a pequeños negocios a organizar su catálogo de productos (camisas, gorras, botellas, etc.), sus clientes y, principalmente, el seguimiento de pedidos personalizados (diseños, precios acordados, fechas de entrega y estados).

## Cómo ingresar al sistema
1. Abra su navegador web e ingrese a `http://localhost:4200`.
2. En la pantalla de inicio de sesión, escriba su usuario y contraseña.
3. Haga clic en **Ingresar**.

![Pantalla de inicio de sesión](capturas/login.png)

### Usuarios de prueba
- **Administrador:** usuario `admin` / contraseña `admin123` (puede eliminar productos).
- **Empleado:** usuario `empleado` / contraseña `empleado123` (puede ver, registrar y editar productos, pero **no** eliminarlos).

## Procesos paso a paso

### A. Gestionar productos
1. En el menú superior, haga clic en **Productos**.
2. Para registrar un producto nuevo, complete **Nombre**, **Categoría**, **Características** (talla, capacidad, color), **Observaciones**, **Precio** y **Stock**, y presione **Registrar**.
3. Para modificar un producto existente, haga clic en **Editar** en su fila, los datos se pondran automaticamente en los cuadros correspondientes, realice los cambios y presione **Actualizar**.
4. Solo los usuarios con rol **ADMIN** verán y podrán usar el botón **Eliminar**.
5. Si el catálogo supera los 10 productos, navegue entre páginas con los botones **Anterior** y **Siguiente**.

- **Como ADMIN**
![Pantalla de gestión de productos como ADMIN](capturas/productos-admin.png)
- **Como EMPLEADO**
![Pantalla de gestión de productos como EMPLEADO](capturas/productos-empleado.png)

### B. Registrar y consultar clientes
1. En el menú superior, haga clic en **Clientes**.
2. Complete **Nombre completo**, **Cédula (9 dígitos)**, **Teléfono** y **Correo electrónico**.
3. Presione **Registrar Cliente**. El cliente aparecerá en la tabla inferior y podrá navegar entre páginas con **Anterior** y **Siguiente** cuando haya más de 10 registros.

![Pantalla de gestión de clientes](capturas/clientes.png)

### C. Consultar, filtrar y cancelar pedidos personalizados
1. En el menú superior, haga clic en **Pedidos**.
2. Use los filtros de **estado**, **fecha de entrega** u **ordenamiento** para encontrar pedidos rápidamente.
3. Navegue entre páginas con los botones **Anterior** y **Siguiente**.
4. Para cancelar un pedido activo, presione **Cancelar** en su fila y confirme la acción. El pedido **no se borra**, únicamente cambia su estado a `CANCELADO`.

![Listado de pedidos personalizados](capturas/pedidos.png)

### D. Registrar o editar un pedido personalizado
1. Desde **Pedidos**, haga clic en **+ Nuevo Pedido** (o **Editar** en un pedido existente).
2. Seleccione el **Cliente**, **Observaciones** y la **Fecha de entrega**.
3. Agregue uno o más detalles indicando la **Descripción del diseño**, características, cantidad y precio. Use **Agregar detalle** si el pedido incluye varios artículos.
4. Presione **Guardar Pedido**. Todo pedido nuevo inicia automáticamente en estado `PENDIENTE`.
5. **Nota sobre inventario:** Si el detalle del pedido elige un producto que hay en el catálogo, el sistema verificará que haya unidades disponibles y descontará automáticamente la cantidad del stock al guardar.
6. **Nota sobre Editar pedido existente:** Al editar un pedido el campo **Estado** funciona para actualizar el avance del pedido personalizado en (PENDIENTE, EN_DISEÑO, EN_PRODUCCIÓN, LISTO_PARA_ENTREGAR, ENTREGADO, CANCELADO).

![Formulario de pedido personalizado](capturas/pedido-form.png)

## Errores comunes y soluciones
| Mensaje / Situación | Causa | Solución |
| :--- | :--- | :--- |
| `Usuario o contraseña incorrectos` | Credenciales mal escritas o usuario inactivo. | Verificar mayúsculas/minúsculas y use los usuarios de prueba indicados. |
| `No tienes permisos para eliminar productos` (HTTP 403) | Está intentando eliminar con el rol `EMPLEADO`. | Inicie sesión con una cuenta `ADMIN`. |
| `Conflicto de concurrencia` (HTTP 409) | Otro usuario modificó el mismo pedido antes de que usted guardara. | Recargar la pantalla para ver la versión más reciente antes de volver a editar. |
| `Ya existe un cliente registrado con la cédula...` | La cédula ingresada ya está registrada en el sistema. | Buscar al cliente en la tabla o verifique los 9 dígitos de la cédula. |
| La página no carga | Los contenedores de Docker no están encendidos. | Asegúrarse de que Docker Desktop esté abierto y ejecute `docker compose up --build`. |
| `Stock insuficiente para '...'` (HTTP 409) | La cantidad solicitada en el pedido supera el stock disponible del producto. | Reducir la cantidad en el detalle o actualice las existencias del producto en el módulo **Productos**. |