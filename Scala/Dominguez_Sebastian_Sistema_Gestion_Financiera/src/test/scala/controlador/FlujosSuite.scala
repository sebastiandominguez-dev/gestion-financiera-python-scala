package controlador

import modelo._
import munit.FunSuite
import org.jfree.chart.ChartPanel
import org.jfree.data.category.CategoryDataset
import vista.VistaReporte

import java.awt.{Component, Container, GraphicsEnvironment, Window}
import java.io.{IOException, ObjectOutputStream}
import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path, Paths}
import java.time.LocalDate
import java.util.concurrent.{ConcurrentLinkedQueue, FutureTask, TimeUnit}
import javax.swing._
import javax.xml.parsers.DocumentBuilderFactory
import scala.jdk.CollectionConverters._
import scala.util.Using

class FlujosSuite extends FunSuite {
  private val cuenta = Usuario("Mara", "Ejemplo", "mara.demo", "ClaveFicticia-47")
  private val otraCuenta = cuenta.copy(usuario = "otra.demo")
  private val fecha = LocalDate.now()

  test("registro y autenticación persistente con sal individual") {
    conDatos { directorio =>
      val gestor = new GestorUsuarios()
      assert(!gestor.agregarUsuario(cuenta.copy(contrasena = "corta"))._1)
      assert(gestor.agregarUsuario(cuenta)._1)
      assert(!gestor.agregarUsuario(cuenta)._1)
      assert(gestor.agregarUsuario(otraCuenta)._1)

      val reabierto = new GestorUsuarios()
      assertEquals(reabierto.verificarCredenciales(cuenta.usuario, cuenta.contrasena).map(_.usuario), Some(cuenta.usuario))
      assertEquals(reabierto.verificarCredenciales(cuenta.usuario, "ClaveEquivocada-48"), None)
      assertEquals(reabierto.verificarCredenciales("nadie.demo", cuenta.contrasena), None)
      val hashes = reabierto.getUsuarios.map(_.contrasena)
      assert(hashes.forall(_.startsWith("PBKDF2WithHmacSHA256:600000:")))
      assertEquals(hashes.map(_.split(":")(2)).distinct.size, 2)
      assert(!Files.readString(directorio.resolve("usuarios.dat"), StandardCharsets.ISO_8859_1).contains(cuenta.contrasena))
    }
  }

  test("el archivo ficticio de formato antiguo se rechaza y conserva sus bytes") {
    conDatos { directorio =>
      val archivo = directorio.resolve("usuarios.dat")
      Using.resource(new ObjectOutputStream(Files.newOutputStream(archivo)))(_.writeObject(List(cuenta)))
      val antes = Files.readAllBytes(archivo).toSeq
      intercept[IOException](new GestorUsuarios())
      assertEquals(Files.readAllBytes(archivo).toSeq, antes)
    }
  }

  test("presupuestos anuales con edición, borrado, recarga y separación por usuario") {
    conDatos { _ =>
      val gestor = new GestorPresupuestos()
      val nuevo = presupuesto
      assert(!gestor.agregarPresupuesto(nuevo.copy(ingresosNetos = -1)))
      assert(gestor.agregarPresupuesto(nuevo))
      assert(!gestor.agregarPresupuesto(nuevo))
      assert(gestor.agregarPresupuesto(nuevo.copy(usuarioId = otraCuenta.usuario)))
      val guardado = new GestorPresupuestos().listarPorUsuario(cuenta.usuario).head
      assertEquals(guardado.diferencia, 800.0)
      assert(gestor.actualizarPresupuesto(guardado.copy(gastosDiscrecionales = 200)))
      val reabierto = new GestorPresupuestos()
      assertEquals(reabierto.obtenerPorId(guardado.id).map(_.diferencia), Some(700.0))
      assert(reabierto.eliminarPorId(guardado.id))
      assertEquals(new GestorPresupuestos().listarPorUsuario(cuenta.usuario), Nil)
      assertEquals(new GestorPresupuestos().listarPorUsuario(otraCuenta.usuario).size, 1)
    }
  }

  test("metas con edición, borrado, recarga e identificadores persistentes") {
    conDatos { _ =>
      val gestor = new GestorMetas()
      val nueva = meta(gestor.generarId())
      assert(gestor.agregarMeta(nueva))
      assertEquals(gestor.listarMetasUsuario(otraCuenta.usuario), Nil)
      val editada = nueva.copy(monto = 400)
      assert(gestor.actualizarMeta(editada))
      val reabierto = new GestorMetas()
      assertEquals(reabierto.obtenerMetaPorId(nueva.id), Some(editada))
      assert(reabierto.generarId() > nueva.id)
      assert(reabierto.eliminarMeta(nueva.id))
      assertEquals(new GestorMetas().listarMetasUsuario(cuenta.usuario), Nil)
    }
  }

  test("transacciones y categorías con edición, borrado y persistencia por usuario") {
    conDatos { _ =>
      val gestor = new GestorTransacciones()
      gestor.agregarCategoria(cuenta.usuario, "Material ficticio")
      gestor.agregarCategoria(cuenta.usuario, "Beca ficticia")
      gestor.agregarCategoria(otraCuenta.usuario, "Otra categoría")
      assert(gestor.agregar(transaccion("Gasto", "Material ficticio", 50)))
      assert(gestor.agregar(transaccion("Ingreso", "Beca ficticia", 250)))
      assertEquals(gestor.listarPorUsuario(otraCuenta.usuario), Nil)
      val gasto = gestor.listarPorUsuario(cuenta.usuario).find(_.tipo == "Gasto").get
      assert(gestor.editar(gasto.copy(monto = 55)))
      gestor.eliminarCategoria(cuenta.usuario, "Beca ficticia")

      val reabierto = new GestorTransacciones()
      assertEquals(reabierto.listarPorUsuario(cuenta.usuario).map(_.monto), List(55.0, 250.0))
      assertEquals(reabierto.obtenerCategorias(cuenta.usuario), List("Material ficticio"))
      assertEquals(reabierto.obtenerCategorias(otraCuenta.usuario), List("Otra categoría"))
      assert(reabierto.eliminar(gasto.id))
      assertEquals(new GestorTransacciones().listarPorUsuario(cuenta.usuario).map(_.tipo), List("Ingreso"))
    }
  }

  test("sbt inicializa todos los componentes enlazados de los doce formularios Swing") {
    val directorio = Paths.get("src", "main", "scala", "vista")
    val formularios = Using.resource(Files.list(directorio))(_.iterator().asScala.filter(_.toString.endsWith(".form")).toList)
    assertEquals(formularios.size, 12)

    SwingUtilities.invokeAndWait(() => {
      val xml = DocumentBuilderFactory.newInstance()
      xml.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
      val parser = xml.newDocumentBuilder()
      formularios.foreach { archivo =>
        val documento = parser.parse(archivo.toFile)
        val clase = Class.forName(documento.getDocumentElement.getAttribute("bind-to-class"))
        val vista = clase.getConstructor().newInstance()
        val nodos = documento.getElementsByTagName("*")
        for (i <- 0 until nodos.getLength) {
          val nodo = nodos.item(i).asInstanceOf[org.w3c.dom.Element]
          if (nodo.hasAttribute("binding")) {
            val campo = nodo.getAttribute("binding")
            assert(clase.getField(campo).get(vista) != null, s"${clase.getSimpleName}.$campo quedó sin inicializar")
          }
        }
      }
    })
  }

  test("los tres reportes calculan importes ficticios y JFreeChart renderiza sus gráficos") {
    conDatos { _ =>
      sembrarReportes()
      SwingUtilities.invokeAndWait(() => {
        val vista = new VistaReporte()
        new ControladorReporte(cuenta, vista).prepararVista()
        assert(vista.lblBalanceIngresosGastos.getText.contains("200"))
        assertEquals(vista.lblRubroIngresoAlto.getText.trim, "Beca ficticia")
        assertEquals(vista.lblRubroEgresoAlto.getText.trim, "Material ficticio")
        assertEquals(vista.tablaComparativoValores.getRowCount, 3)
        assertEquals(vista.tablaResumenMensual.getRowCount, 12)

        val paneles = Seq(vista.panelGraficoPastel, vista.panelGraficoLineas,
          vista.panelGraficoComparativo, vista.panelGraficoFlujoMensual)
        paneles.foreach { panel =>
          val grafico = panel.getComponent(0).asInstanceOf[ChartPanel].getChart
          assertEquals(grafico.createBufferedImage(320, 200).getWidth, 320)
        }
        val comparativo = vista.panelGraficoComparativo.getComponent(0)
          .asInstanceOf[ChartPanel].getChart.getCategoryPlot.getDataset
        assertEquals(valores(comparativo, 0), List(800.0, 300.0, 200.0))
        val flujo = vista.panelGraficoFlujoMensual.getComponent(0)
          .asInstanceOf[ChartPanel].getChart.getCategoryPlot.getDataset
        assertEquals(valores(flujo, fecha.getMonthValue - 1), List(250.0, 50.0, 200.0))
      })
    }
  }

  test("Main abre Swing, permite registrar e iniciar sesión y muestra las pantallas principales") {
    assume(!GraphicsEnvironment.isHeadless, "Esta prueba requiere una sesión con escritorio")
    conDatos { _ =>
      val errores = new ConcurrentLinkedQueue[Throwable]()
      val manejadorAnterior = Thread.getDefaultUncaughtExceptionHandler
      Thread.setDefaultUncaughtExceptionHandler((_, error) => errores.add(error))
      try {
        Class.forName("Main").getMethod("main", classOf[Array[String]]).invoke(null, Array.empty[String])
        val inicio = esperarVentana("Inicio de Sesión", errores)

        pulsar(inicio, "Registrarse")
        val primerRegistro = esperarVentana("Registro de Usuario", errores)
        enEdt(primerRegistro.dispose())
        pulsar(inicio, "Registrarse")
        val registro = esperarVentana("Registro de Usuario", errores)
        enEdt {
          val campos = componentes(registro).collect { case campo: JTextField if !campo.isInstanceOf[JPasswordField] => campo }
          assertEquals(campos.size, 3)
          campos.zip(List(cuenta.nombre, cuenta.apellido, cuenta.usuario)).foreach {
            case (campo, valor) => campo.setText(valor)
          }
          componentes(registro).collectFirst { case campo: JPasswordField => campo }.get.setText(cuenta.contrasena)
          assertEquals(boton(registro, "Registrarse").getActionListeners.length, 1)
        }
        pulsar(registro, "Registrarse")
        cerrarMensaje("Usuario registrado correctamente", errores)
        sembrarReportes()

        enEdt {
          componentes(inicio).collectFirst { case campo: JTextField if !campo.isInstanceOf[JPasswordField] => campo }
            .get.setText(cuenta.usuario)
          componentes(inicio).collectFirst { case campo: JPasswordField => campo }.get.setText(cuenta.contrasena)
        }
        pulsar(inicio, "Aceptar")
        cerrarMensaje(s"Bienvenid@ ${cuenta.nombre}!", errores)
        val principal = esperarVentana("Sistema de Gestión Financiera", errores)

        List(
          "Presupuesto" -> "Gestión de Presupuesto",
          "Metas" -> "Gestión de Metas",
          "Transacciones" -> "Gestión de Transacciones",
          "Reporte" -> "Reporte Financiero",
          "Notificaciones" -> "Notificaciones"
        ).foreach { case (textoBoton, titulo) =>
          pulsar(principal, textoBoton)
          val ventana = esperarVentana(titulo, errores)
          enEdt {
            if (textoBoton == "Reporte") {
              assertEquals(componentes(ventana).count(_.isInstanceOf[ChartPanel]), 4)
            }
            ventana.dispose()
          }
        }
        Option(errores.peek()).foreach(error => throw error)
      } finally {
        try enEdt(Window.getWindows.reverse.foreach(_.dispose()))
        finally Thread.setDefaultUncaughtExceptionHandler(manejadorAnterior)
      }
    }
  }

  private def enEdt[A](accion: => A): A = {
    val tarea = new FutureTask[A](() => accion)
    SwingUtilities.invokeLater(tarea)
    tarea.get(5, TimeUnit.SECONDS)
  }

  private def componentes(componente: Component): List[Component] = componente match {
    case contenedor: Container => componente :: contenedor.getComponents.toList.flatMap(componentes)
    case _ => List(componente)
  }

  private def boton(ventana: Window, texto: String): JButton =
    componentes(ventana).collectFirst { case boton: JButton if boton.getText == texto => boton }
      .getOrElse(fail(s"No se encontró el botón $texto"))

  private def pulsar(ventana: Window, texto: String): Unit = {
    val control = enEdt(boton(ventana, texto))
    SwingUtilities.invokeLater(() => control.doClick(0))
  }

  private def esperarVentana(titulo: String, errores: ConcurrentLinkedQueue[Throwable]): Window =
    esperar(titulo, errores) {
      Window.getWindows.collectFirst {
        case dialogo: JDialog if dialogo.isShowing && dialogo.getTitle == titulo => dialogo
        case ventana: JFrame if ventana.isShowing && ventana.getTitle == titulo => ventana
      }
    }

  private def cerrarMensaje(texto: String, errores: ConcurrentLinkedQueue[Throwable]): Unit = {
    val mensaje = esperar(texto, errores) {
      Window.getWindows.iterator.filter(_.isShowing).flatMap(componentes).collectFirst {
        case panel: JOptionPane if panel.getMessage == texto => panel
      }
    }
    enEdt(mensaje.setValue(JOptionPane.OK_OPTION))
  }

  private def esperar[A](descripcion: String, errores: ConcurrentLinkedQueue[Throwable])(buscar: => Option[A]): A = {
    val limite = System.nanoTime() + TimeUnit.SECONDS.toNanos(8)
    while (System.nanoTime() < limite) {
      Option(errores.peek()).foreach(error => throw error)
      enEdt(buscar) match {
        case Some(encontrado) => return encontrado
        case None => Thread.sleep(25)
      }
    }
    fail(s"No apareció en Swing: $descripcion")
  }

  private def valores(dataset: CategoryDataset, columna: Int): List[Double] =
    (0 until dataset.getRowCount).map(fila => dataset.getValue(fila, columna).doubleValue()).toList

  private def sembrarReportes(): Unit = {
    assert(new GestorPresupuestos().agregarPresupuesto(presupuesto))
    val metas = new GestorMetas()
    assert(metas.agregarMeta(meta(metas.generarId())))
    val transacciones = new GestorTransacciones()
    assert(transacciones.agregar(transaccion("Ingreso", "Beca ficticia", 250)))
    assert(transacciones.agregar(transaccion("Gasto", "Material ficticio", 50)))
  }

  private def presupuesto: Presupuesto =
    Presupuesto(0, "Presupuesto de muestra", 1500, 450, 150, 100, cuenta.usuario, fecha.getYear)

  private def meta(id: Int): Meta =
    Meta(id, "Meta de muestra", 300, fecha, "Ninguna", "Alta", cuenta.usuario)

  private def transaccion(tipo: String, categoria: String, monto: Double): Transaccion =
    Transaccion(0, tipo, categoria, monto, "Registro de muestra",
      fecha.getDayOfMonth, fecha.getMonthValue, fecha.getYear, cuenta.usuario)

  private def conDatos(prueba: Path => Unit): Unit = {
    val directorio = Files.createTempDirectory(Paths.get("target"), "prueba-finanzas-").toAbsolutePath
    val propiedad = "gestion.datos"
    val anterior = sys.props.get(propiedad)
    sys.props(propiedad) = directorio.toString
    try prueba(directorio)
    finally anterior match {
      case Some(valor) => sys.props(propiedad) = valor
      case None => sys.props.remove(propiedad)
    }
  }
}
