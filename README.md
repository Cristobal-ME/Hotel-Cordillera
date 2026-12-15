==================================================
HOTEL CORDILLERA - SOFTWARE DE GESTIÓN DE RESERVAS
==================================================
DESCRIPCIÓN
-----------
Sistema de gestión hotelera desarrollado en JavaFX y MySQL,
que permite administrar reservas, huéspedes  y habitaciones,
automatizando el cálculo de estadías y el control de estados de reserva.

EJECUCIÓN
----------
El programa se ejecuta en cl.duoc.hotelcordillera.app.Launcher. Asegurarse
previamente de cargar las dependencias Maven en el pom.xml.

Para asegurar su funcionamiento, se debe de ejecutar MySQL y crear un usuario
y contraseña con las credenciales USER y PASSWORD de database del proyecto. 
O en caso de crear uno propio, reemplazar los datos de database, 
pero asegurarse de que los datos no estén vacíos.

Una vez creado el usuario, se debe pegar en un script de la base de datos
el contenido del script del proyecto y se ejecuta. Esto creara las 
tablas y las inserciones correspondientes.

Si no se encuentra conectado a una base de datos su funcionamiento
se puede ver comprometido.

ESTRUCTURA
----------
cl.duoc.hotelcordillera
  app/----------------- App & Launcher (Ejecución del programa)
  controller/---------- ReservaController (Controlador de la ventana)
  dao/----------------- ReservaDAO, HuespedDAO & PersistenciaException
  dao/impl/------------ ReservaDAOImpl & HuespedDAOImpl
  database/------------ ConexionBD (Conexión con la base de datos)
  model/--------------- Huesped, Reserva, ReservaIndividual,
                        ReservaFamiliar, Ampliable, EstadoReserva & TipoCama
  service/------------- ReservaService & HuespedService
resources/cl/duoc/hotelcordillera/view
  main-view.fxml------- Ventana principal
pom.xml---------------- Dependencias y build
scripts/--------------- hotelcordillera_mysql.sql

TECNOLOGÍAS
-----------
Java 25
JavaFX
Maven
MySQL
