package com.dujani.artex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.dujani.artex.activos.PantallaActivos
import com.dujani.artex.componentes.BarraInferior
import com.dujani.artex.entorno.PantallaEntorno
import com.dujani.artex.hallazgos.PantallaDetalleHallazgo
import com.dujani.artex.hallazgos.PantallaHallazgos
import com.dujani.artex.hallazgos.PantallaHallazgosVacio
import com.dujani.artex.mas.PantallaMas
import com.dujani.artex.panel.PantallaPanel
import com.dujani.artex.tareas.PantallaDetalleTarea
import com.dujani.artex.tareas.PantallaTareas
import com.dujani.artex.tareas.PantallaNuevaTarea
import com.dujani.artex.aprobaciones.PantallaAprobaciones
import com.dujani.artex.trafico.PantallaTrafico
import com.dujani.artex.chat.PantallaChat
import com.dujani.artex.modelos.PantallaModelos
import com.dujani.artex.agentes.PantallaAgentes
import com.dujani.artex.ejecucion.PantallaEjecucion
import com.dujani.artex.ajustes.PantallaAjustes
import com.dujani.artex.acceso.PantallaAcceso
import com.dujani.artex.habilidades.PantallaHabilidades
import com.dujani.artex.herramientas.PantallaHerramientas
import com.dujani.artex.mcp.PantallaMcp
import com.dujani.artex.grabacion.PantallaGrabacion
import com.dujani.artex.navegador.PantallaNavegador
import com.dujani.artex.espacio.PantallaEspacio
import com.dujani.artex.sincronizacion.PantallaSincronizacion
import com.dujani.artex.reglas.PantallaReglas
import com.dujani.artex.intercepcionactivos.PantallaIntercepcionActivos
import com.dujani.artex.bot.PantallaBot
import com.dujani.artex.registros.PantallaRegistros
import com.dujani.artex.dialogos.PantallaDialogoConfirmacion
import com.dujani.artex.empresas.PantallaEmpresas
import com.dujani.artex.categorias.PantallaCategorias
import com.dujani.artex.plantillas.PantallaPlantillas
import com.dujani.artex.tokens.PantallaTokens
import com.dujani.artex.auditoria.PantallaAuditoria
import com.dujani.artex.puerta.PantallaPuerta
import com.dujani.artex.dnslog.PantallaDnslog
import com.dujani.artex.proxies.PantallaProxies
import com.dujani.artex.conversaciones.PantallaConversaciones
import com.dujani.artex.agentesavanzados.PantallaAgentesAvanzados
import com.dujani.artex.ajustesparidad.PantallaAjustesParidad
import com.dujani.artex.cuenta.PantallaCambiarContrasena
import com.dujani.artex.local.PantallaLocal
import com.dujani.artex.cache.PantallaCacheLocal
import com.dujani.artex.cola.PantallaColaLocal
import com.dujani.artex.extractor.PantallaExtractorApk
import com.dujani.artex.alcance.PantallaAlcanceLocal
import com.dujani.artex.llmapi.PantallaLlmApi
import com.dujani.artex.jepa.PantallaJepa
import com.dujani.artex.reintentos.PantallaReintentos
import com.dujani.artex.contextollm.PantallaContextoLlm
import com.dujani.artex.ruido.PantallaRuido
import com.dujani.artex.ssrf.PantallaSsrf
import com.dujani.artex.frontera.PantallaFrontera
import com.dujani.artex.intenciones.PantallaIntenciones
import com.dujani.artex.tokensexploracion.PantallaTokensExploracion
import com.dujani.artex.anfitriones.PantallaAnfitriones
import com.dujani.artex.ganchos.PantallaGanchos
import com.dujani.artex.reglastrafico.PantallaReglasTrafico
import com.dujani.artex.crearempresa.PantallaCrearEmpresa
import com.dujani.artex.editarempresa.PantallaEditarEmpresa
import com.dujani.artex.crearcategoria.PantallaCrearCategoria
import com.dujani.artex.nuevareglaintercepcion.PantallaNuevaReglaIntercepcion
import com.dujani.artex.nuevareglaactivos.PantallaNuevaReglaActivos
import com.dujani.artex.nuevocanal.PantallaNuevoCanal
import com.dujani.artex.anadirservidormcp.PantallaAnadirServidorMcp
import com.dujani.artex.anadirperfilllm.PantallaAnadirPerfilLlm
import com.dujani.artex.crearhabilidad.PantallaCrearHabilidad
import com.dujani.artex.dondecorre.PantallaDondeCorre
import com.dujani.artex.vaciohabilidades.PantallaVacioHabilidades
import com.dujani.artex.editaragente.PantallaEditarAgente
import com.dujani.artex.eliminarmcp.PantallaEliminarMcp
import com.dujani.artex.cargandohabilidades.PantallaCargandoHabilidades
import com.dujani.artex.vacioherramientas.PantallaVacioHerramientas
import com.dujani.artex.editarherramientapropia.PantallaEditarHerramientaPropia
import com.dujani.artex.eliminarperfilllm.PantallaEliminarPerfilLlm
import com.dujani.artex.cargandoherramientas.PantallaCargandoHerramientas
import com.dujani.artex.mcpsinservidores.PantallaMcpSinServidores
import com.dujani.artex.editarreglaactivos.PantallaEditarReglaActivos
import com.dujani.artex.eliminarhabilidad.PantallaEliminarHabilidad
import com.dujani.artex.cargandomcp.PantallaCargandoMcp
import com.dujani.artex.modelosllmsinperfiles.PantallaModelosLlmSinPerfiles
import com.dujani.artex.editarempresa3.PantallaEditarEmpresa3
import com.dujani.artex.eliminarherramienta.PantallaEliminarHerramienta
import com.dujani.artex.cargandomodelosllm.PantallaCargandoModelosLlm
import com.dujani.artex.configuraragente.PantallaConfigurarAgente
import com.dujani.artex.detalleconversacion.PantallaDetalleConversacion
import com.dujani.artex.detalleejecucion.PantallaDetalleEjecucion
import com.dujani.artex.detalleactivo.PantallaDetalleActivo
import com.dujani.artex.detalletrafico.PantallaDetalleTrafico
import com.dujani.artex.traficorespuesta.PantallaTraficoRespuesta
import com.dujani.artex.confirmacionreforzada.PantallaConfirmacionReforzada
import com.dujani.artex.eliminarhallazgo.PantallaEliminarHallazgo
import com.dujani.artex.repetirtrafico.PantallaRepetirTrafico
import com.dujani.artex.cargandopanel.PantallaCargandoPanel
import com.dujani.artex.errorservidor.PantallaErrorServidor
import com.dujani.artex.sesionrevocada.PantallaSesionRevocada
import com.dujani.artex.capturadesactivada.PantallaCapturaDesactivada
import com.dujani.artex.navegadordesactivado.PantallaNavegadorDesactivado
import com.dujani.artex.sincronizacionsinconfigurar.PantallaSincronizacionSinConfigurar
import com.dujani.artex.coberturadesactivada.PantallaCoberturaDesactivada
import com.dujani.artex.vaciogeneral.PantallaVacioGeneral
import com.dujani.artex.tareaslote.PantallaTareasLote
import com.dujani.artex.objetivostarea.PantallaObjetivosTarea
import com.dujani.artex.restriccionestarea.PantallaRestriccionesTarea
import com.dujani.artex.editarempresa2.PantallaEditarEmpresa2
import com.dujani.artex.anadirproxigrupo.PantallaAnadirProxiGrupo
import com.dujani.artex.conversacionesavanzadas.PantallaConversacionesAvanzadas
import com.dujani.artex.agentespordentro.PantallaAgentesPorDentro
import com.dujani.artex.cargandotareas.PantallaCargandoTareas
import com.dujani.artex.tareasvacio.PantallaTareasVacio
import com.dujani.artex.errorhallazgos.PantallaErrorHallazgos
import com.dujani.artex.cargandoactivos.PantallaCargandoActivos
import com.dujani.artex.panelvacio.PantallaPanelVacio
import com.dujani.artex.errortrafico.PantallaErrorTrafico
import com.dujani.artex.editarperfil.PantallaEditarPerfil
import com.dujani.artex.editarmcp.PantallaEditarMcp
import com.dujani.artex.cargandohallazgos.PantallaCargandoHallazgos
import com.dujani.artex.chatvacio.PantallaChatVacio
import com.dujani.artex.editarhabilidad.PantallaEditarHabilidad
import com.dujani.artex.eliminartarea.PantallaEliminarTarea
import com.dujani.artex.sinactividad.PantallaSinActividad
import com.dujani.artex.erroractivos.PantallaErrorActivos
import com.dujani.artex.editarcanal.PantallaEditarCanal
import com.dujani.artex.eliminaractivo.PantallaEliminarActivo
import com.dujani.artex.cargandotrafico.PantallaCargandoTrafico
import com.dujani.artex.panelvaciogeneral.PantallaPanelVacioGeneral
import com.dujani.artex.editarreglaintercepcion.PantallaEditarReglaIntercepcion
import com.dujani.artex.eliminarcredencial.PantallaEliminarCredencial
import com.dujani.artex.cargandoactualizacion.PantallaCargandoActualizacion
import com.dujani.artex.cargandonotificaciones.PantallaCargandoNotificaciones
import com.dujani.artex.eliminaragente.PantallaEliminarAgente
import com.dujani.artex.editarplantilla.PantallaEditarPlantilla
import com.dujani.artex.todolisto.PantallaTodoListo
import com.dujani.artex.cargandoregistros.PantallaCargandoRegistros
import com.dujani.artex.eliminarplantilla.PantallaEliminarPlantilla
import com.dujani.artex.editarcategoria.PantallaEditarCategoria
import com.dujani.artex.sinregistros.PantallaSinRegistros
import com.dujani.artex.panelsinactividad.PantallaPanelSinActividad
import com.dujani.artex.crearcategoria2.PantallaCrearCategoria2
import com.dujani.artex.eliminarempresa.PantallaEliminarEmpresa
import com.dujani.artex.cargandoagentes.PantallaCargandoAgentes
import com.dujani.artex.panelsincredenciales.PantallaPanelSinCredenciales
import com.dujani.artex.crearplantilla.PantallaCrearPlantilla
import com.dujani.artex.eliminarcategoria.PantallaEliminarCategoria
import com.dujani.artex.cargandocredenciales.PantallaCargandoCredenciales
import com.dujani.artex.cargandonavegador.PantallaCargandoNavegador
import com.dujani.artex.eliminarreglaactiva.PantallaEliminarReglaActiva
import com.dujani.artex.crearperfilllm2.PantallaCrearPerfilLlm2
import com.dujani.artex.navegadorsinsesiones.PantallaNavegadorSinSesiones
import com.dujani.artex.cargandoespacio.PantallaCargandoEspacio
import com.dujani.artex.eliminarreglaintercepcion.PantallaEliminarReglaIntercepcion
import com.dujani.artex.crearagente.PantallaCrearAgente
import com.dujani.artex.espaciosinarchivos.PantallaEspacioSinArchivos
import com.dujani.artex.grabacionsingrabaciones.PantallaGrabacionSinGrabaciones
import com.dujani.artex.crearcanalnotificacion.PantallaCrearCanalNotificacion
import com.dujani.artex.eliminarcanalnotificacion.PantallaEliminarCanalNotificacion
import com.dujani.artex.cargandograbacionllm.PantallaCargandoGrabacionLlm
import com.dujani.artex.panelsindatos.PantallaPanelSinDatos
import com.dujani.artex.crearservidormcp2.PantallaCrearServidorMcp2
import com.dujani.artex.archivartarea.PantallaArchivarTarea
import com.dujani.artex.cargandobotchat.PantallaCargandoBotChat
import com.dujani.artex.panelvacio177.PantallaPanelVacio177
import com.dujani.artex.pausartarea.PantallaPausarTarea
import com.dujani.artex.exportarinforme.PantallaExportarInforme
import com.dujani.artex.cargandoajustes.PantallaCargandoAjustes
import com.dujani.artex.empresassinempresas.PantallaEmpresasSinEmpresas
import com.dujani.artex.reanudartarea.PantallaReanudarTarea
import com.dujani.artex.exportartrafico.PantallaExportarTrafico
import com.dujani.artex.cargandoempresas.PantallaCargandoEmpresas
import com.dujani.artex.panelaunsinactividad.PantallaPanelAunSinActividad
import com.dujani.artex.detenertarea.PantallaDetenerTarea
import com.dujani.artex.exportarhallazgos.PantallaExportarHallazgos
import com.dujani.artex.cargandocategorias.PantallaCargandoCategorias
import com.dujani.artex.panelvacioplantillas.PantallaPanelVacioPlantillas
import com.dujani.artex.retestearhallazgo.PantallaRetestearHallazgo
import com.dujani.artex.importaractivos.PantallaImportarActivos
import com.dujani.artex.cargandoplantillas.PantallaCargandoPlantillas
import com.dujani.artex.panelvaciosintokens.PantallaPanelVacioSinTokens
import com.dujani.artex.profundizarhallazgo.PantallaProfundizarHallazgo
import com.dujani.artex.anadiractivo.PantallaAnadirActivo
import com.dujani.artex.cargandotokens.PantallaCargandoTokens
import com.dujani.artex.auditoriasinregistros.PantallaAuditoriaSinRegistros
import com.dujani.artex.creartoken.PantallaCrearToken
import com.dujani.artex.editaractivo.PantallaEditarActivo
import com.dujani.artex.cargandoauditoria.PantallaCargandoAuditoria
import com.dujani.artex.proxiessingrupos.PantallaProxiesSinGrupos
import com.dujani.artex.revocartoken.PantallaRevocarToken
import com.dujani.artex.anadircredencial.PantallaAnadirCredencial
import com.dujani.artex.cargandoproxies.PantallaCargandoProxies
import com.dujani.artex.dnslogsinregistros.PantallaDnslogSinRegistros
import com.dujani.artex.editarcredencial.PantallaEditarCredencial
import com.dujani.artex.eliminarproxy.PantallaEliminarProxy
import com.dujani.artex.cargandodnslog.PantallaCargandoDnslog
import com.dujani.artex.jepasinmodelo.PantallaJepaSinModelo
import com.dujani.artex.creargrupoproxies.PantallaCrearGrupoProxies
import com.dujani.artex.regenerardominiodnslog.PantallaRegenerarDominioDnslog
import com.dujani.artex.cargandojepa.PantallaCargandoJepa
import com.dujani.artex.panelsintareas.PantallaPanelSinTareas
import com.dujani.artex.editargrupoproxies.PantallaEditarGrupoProxies
import com.dujani.artex.configurarmodelojepa.PantallaConfigurarModeloJepa
import com.dujani.artex.cargandopanel216.PantallaCargandoPanel216
import com.dujani.artex.panelssrfsinreglas.PantallaPanelSsrfSinReglas
import com.dujani.artex.eliminargrupoproxies.PantallaEliminarGrupoProxies
import com.dujani.artex.nuevareglaruido.PantallaNuevaReglaRuido
import com.dujani.artex.cargandossrf.PantallaCargandoSsrf
import com.dujani.artex.fronterasinreglas.PantallaFronteraSinReglas
import com.dujani.artex.editarreglaruido.PantallaEditarReglaRuido
import com.dujani.artex.nuevareglassrf.PantallaNuevaReglaSsrf
import com.dujani.artex.cargandofrontera.PantallaCargandoFrontera
import com.dujani.artex.intencionessinintenciones.PantallaIntencionesSinIntenciones
import com.dujani.artex.editarreglassrf.PantallaEditarReglaSsrf
import com.dujani.artex.definirfronteraalcance.PantallaDefinirFronteraAlcance
import com.dujani.artex.cargandointenciones.PantallaCargandoIntenciones
import com.dujani.artex.panellistoparaempezar.PantallaPanelListoParaEmpezar
import com.dujani.artex.nuevaintencion.PantallaNuevaIntencion
import com.dujani.artex.eliminarreglassrf.PantallaEliminarReglaSsrf
import com.dujani.artex.cargandopaneltokens.PantallaCargandoPanelTokens
import com.dujani.artex.sinanfitriones.PantallaSinAnfitriones
import com.dujani.artex.editarintencion.PantallaEditarIntencion
import com.dujani.artex.eliminarreglaruido.PantallaEliminarReglaRuido
import com.dujani.artex.cargandoanfitriones.PantallaCargandoAnfitriones
import com.dujani.artex.singanchos.PantallaSinGanchos
import com.dujani.artex.anadiranfitrion.PantallaAnadirAnfitrion
import com.dujani.artex.eliminarintencion.PantallaEliminarIntencion
import com.dujani.artex.cargandoganchos.PantallaCargandoGanchos
import com.dujani.artex.sinactividadreglas.PantallaSinActividadReglas
import com.dujani.artex.editaranfitrion.PantallaEditarAnfitrion
import com.dujani.artex.crearganchotrafico.PantallaCrearGanchoTrafico
import com.dujani.artex.cargandoreglastrafico.PantallaCargandoReglasTrafico
import com.dujani.artex.vacioparidad.PantallaVacioParidad
import com.dujani.artex.editarganchotrafico.PantallaEditarGanchoTrafico
import com.dujani.artex.eliminaranfitrion.PantallaEliminarAnfitrion
import com.dujani.artex.panelparidadcargando.PantallaPanelParidadCargando
import com.dujani.artex.destinossindatos.PantallaDestinosSinDatos
import com.dujani.artex.nuevareglatrafico.PantallaNuevaReglaTrafico
import com.dujani.artex.eliminarganchotrafico.PantallaEliminarGanchoTrafico
import com.dujani.artex.cargandolocaldestinos.PantallaCargandoLocalDestinos
import com.dujani.artex.panelvaciolocal.PantallaPanelVacioLocal
import com.dujani.artex.editarreglatrafico.PantallaEditarReglaTrafico
import com.dujani.artex.eliminarreglatrafico.PantallaEliminarReglaTrafico
import com.dujani.artex.cargandocachelocal.PantallaCargandoCacheLocal
import com.dujani.artex.panelvaciocola.PantallaPanelVacioCola
import com.dujani.artex.limpiarcachelocal.PantallaLimpiarCacheLocal
import com.dujani.artex.descartarcolalocal.PantallaDescartarColaLocal
import com.dujani.artex.cargandocolalocal.PantallaCargandoColaLocal
import com.dujani.artex.extractorapkvacio.PantallaExtractorApkVacio
import com.dujani.artex.elegirarchivoapk.PantallaElegirArchivoApk
import com.dujani.artex.confirmarenviocola.PantallaConfirmarEnvioCola
import com.dujani.artex.cargandoextractorapk.PantallaCargandoExtractorApk
import com.dujani.artex.panelsinresultados.PantallaPanelSinResultados
import com.dujani.artex.definiralcancelocal.PantallaDefinirAlcanceLocal
import com.dujani.artex.resultadoextractorapk.PantallaResultadoExtractorApk
import com.dujani.artex.cargandoentornoanalisis.PantallaCargandoEntornoAnalisis
import com.dujani.artex.panelllmsinclave.PantallaPanelLlmSinClave
import com.dujani.artex.guardarclavellmapi.PantallaGuardarClaveLlmApi
import com.dujani.artex.eliminaralcancelocal.PantallaEliminarAlcanceLocal
import com.dujani.artex.cargandollmapilocal.PantallaCargandoLlmApiLocal
import com.dujani.artex.sinactividadservidor.PantallaSinActividadServidor
import com.dujani.artex.borrarclavellmapi.PantallaBorrarClaveLlmApi
import com.dujani.artex.grupofunciones.PantallaGrupoFunciones
import com.dujani.artex.cargandofuncionesservidor.PantallaCargandoFuncionesServidor
import com.dujani.artex.operacionservidor.PantallaOperacionServidor
import com.dujani.artex.confirmaroperacion.PantallaConfirmarOperacion
import com.dujani.artex.resultadooperacion.PantallaResultadoOperacion
import com.dujani.artex.erroroperacionservidor.PantallaErrorOperacionServidor
import com.dujani.artex.confirmarborradoservidor.PantallaConfirmarBorradoServidor
import com.dujani.artex.parametrosinvalidos.PantallaParametrosInvalidos
import com.dujani.artex.sinconexionoperacion.PantallaSinConexionOperacion
import com.dujani.artex.tareasenlote284.PantallaTareasEnLote284
import com.dujani.artex.conversacionesavanzadas285.PantallaConversacionesAvanzadas285
import com.dujani.artex.agentesavanzados286.PantallaAgentesAvanzados286
import com.dujani.artex.traficoavanzado.PantallaTraficoAvanzado
import com.dujani.artex.avanzadooperaciones.PantallaAvanzadoOperaciones
import com.dujani.artex.hallazgos289.PantallaHallazgos289
import com.dujani.artex.intercepcionavanzada.PantallaIntercepcionAvanzada
import com.dujani.artex.modelos291.PantallaModelos291
import com.dujani.artex.alcanceautorizado.PantallaAlcanceAutorizado
import com.dujani.artex.holaequipo.PantallaHolaEquipo
import com.dujani.artex.subidasportrozos.PantallaSubidasPorTrozos
import com.dujani.artex.activosenlote.PantallaActivosEnLote
import com.dujani.artex.herramientaspropias.PantallaHerramientasPropias
import com.dujani.artex.navegador297.PantallaNavegador297
import com.dujani.artex.chat298.PantallaChat298
import com.dujani.artex.visibilidad.PantallaVisibilidad
import com.dujani.artex.espaciotrabajo300.PantallaEspacioTrabajo300
import com.dujani.artex.sesionactiva.PantallaSesionActiva
import com.dujani.artex.limpiezaservidor.PantallaLimpiezaServidor
import com.dujani.artex.grupoproxies.PantallaGrupoProxies
import com.dujani.artex.mas305.PantallaMas305
import com.dujani.artex.categorias306.PantallaCategorias306
import com.dujani.artex.tareas307.PantallaTareas307
import com.dujani.artex.errorpanel.PantallaErrorPanel
import com.dujani.artex.errortareas.PantallaErrorTareas
import com.dujani.artex.errorchat.PantallaErrorChat
import com.dujani.artex.panelerroragentes.PantallaPanelErrorAgentes
import com.dujani.artex.herramientaserror.PantallaHerramientasError
import com.dujani.artex.errormcp.PantallaErrorMcp
import com.dujani.artex.habilidadeserror.PantallaHabilidadesError
import com.dujani.artex.errormodelosllm.PantallaErrorModelosLlm
import com.dujani.artex.aprobacioneserror.PantallaAprobacionesError
import com.dujani.artex.registroserror.PantallaRegistrosError
import com.dujani.artex.notificacioneserror.PantallaNotificacionesError
import com.dujani.artex.errorsincronizacionpanel.PantallaErrorSincronizacionPanel
import com.dujani.artex.errorespaciotrabajo.PantallaErrorEspacioTrabajo
import kotlinx.coroutines.delay
import com.dujani.artex.tema.Colores
import com.dujani.artex.tema.TemaArtex

// Aplicacion nueva desde el codigo original del fork Dujani/ARTEX y las 754 imagenes.
// Organizacion por apartado: entorno, panel, tareas, hallazgos, activos, mas.
// Bucle 031-040: Entorno restaurado como inicio; captura por intent pantalla=
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TemaArtex {
                val pantallaIntent = intent.getStringExtra("pantalla")
                var enEntorno by remember { mutableStateOf(false) } // captura temporal bucle 313-314
                var remoto by remember { mutableStateOf(true) }
                var direccion by remember { mutableStateOf("https://artex.local") }
                var pestana by remember { mutableStateOf(pantallaIntent ?: "Error MCP") } // captura temporal bucle 313-314
                LaunchedEffect(Unit) { delay(4500); if (pestana == "Error MCP") pestana = "Habilidades error" } // avanceCaptura temporal 313-314
                var detalleTarea by remember { mutableStateOf<String?>(null) }
                var detalleHallazgo by remember { mutableStateOf<String?>(null) }

                Column(
                    Modifier.fillMaxSize().background(Colores.Fondo)
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    Box(Modifier.weight(1f)) {
                        when {
                            enEntorno -> PantallaEntorno(remoto, direccion) { r, d ->
                                remoto = r; direccion = d; enEntorno = false; pestana = "Panel"
                            }
                            detalleTarea != null -> PantallaDetalleTarea(remoto, direccion, detalleTarea!!, volver = {
                                detalleTarea = null
                            })
                            detalleHallazgo != null -> PantallaDetalleHallazgo(remoto, direccion, detalleHallazgo!!) {
                                detalleHallazgo = null
                            }
                            else -> when (pestana) {
                                "Tareas" -> PantallaTareas(remoto, direccion, verDetalle = { detalleTarea = it }, nuevaTarea = { pestana = "Nueva tarea" })
                                "Nueva tarea" -> PantallaNuevaTarea(remoto, direccion, volver = { pestana = "Tareas" }, creada = { pestana = "Tareas" })
                                "Aprobaciones" -> PantallaAprobaciones(remoto, direccion)
                                "Hallazgos" -> PantallaHallazgos(remoto, direccion) { detalleHallazgo = it }
                                "Activos" -> PantallaActivos(remoto, direccion)
                                "Tráfico" -> PantallaTrafico(remoto, direccion)
                                "Chat" -> PantallaChat(remoto, direccion)
                                "Modelos LLM" -> PantallaModelos(remoto, direccion)
                                "Agentes" -> PantallaAgentes(remoto, direccion)
                                "Ejecución de herramientas" -> PantallaEjecucion(remoto, direccion)
                                "Ajustes del sistema" -> PantallaAjustes(remoto, direccion) { destino ->
                                    if (destino == "Entorno") enEntorno = true else pestana = destino
                                }
                                "Acceso" -> PantallaAcceso(remoto, direccion) { r -> remoto = r; pestana = "Panel" }
                                "Habilidades" -> PantallaHabilidades(remoto, direccion)
                                "Herramientas" -> PantallaHerramientas(remoto, direccion)
                                "MCP" -> PantallaMcp(remoto, direccion)
                                "Grabación LLM" -> PantallaGrabacion(remoto, direccion)
                                "Navegador" -> PantallaNavegador(remoto, direccion)
                                "Espacio de trabajo" -> PantallaEspacio(remoto, direccion)
                                "Sincronización de activos" -> PantallaSincronizacion(remoto, direccion)
                                "Reglas de intercepción" -> PantallaReglas(remoto, direccion)
                                "Intercepción de activos" -> PantallaIntercepcionActivos(remoto, direccion)
                                "Bot de chat" -> PantallaBot(remoto, direccion)
                                "Registros" -> PantallaRegistros(remoto, direccion)
                                "Diálogo confirmación" -> PantallaDialogoConfirmacion(remoto, direccion)
                                "Empresas" -> PantallaEmpresas(remoto, direccion)
                                "Categorías de tarea" -> PantallaCategorias(remoto, direccion)
                                "Plantillas de tarea" -> PantallaPlantillas(remoto, direccion)
                                "Uso de tokens" -> PantallaTokens(remoto, direccion)
                                "Auditoría" -> PantallaAuditoria(remoto, direccion)
                                "Puerta de objetivo" -> PantallaPuerta(remoto, direccion)
                                "DNSLog" -> PantallaDnslog(remoto, direccion)
                                "Grupo de proxies" -> PantallaProxies(remoto, direccion)
                                "Conversaciones" -> PantallaConversaciones(remoto, direccion)
                                "Agentes avanzados" -> PantallaAgentesAvanzados(remoto, direccion)
                                "Ajustes y paridad" -> PantallaAjustesParidad(remoto, direccion)
                                "Cambiar contraseña" -> PantallaCambiarContrasena(remoto, direccion)
                                "Local en este teléfono" -> PantallaLocal(remoto, direccion)
                                "Caché local" -> PantallaCacheLocal(remoto, direccion)
                                "Cola local cifrada" -> PantallaColaLocal(remoto, direccion)
                                "Extractor de superficie APK" -> PantallaExtractorApk(remoto, direccion)
                                "Alcance local" -> PantallaAlcanceLocal(remoto, direccion)
                                "LLM por API" -> PantallaLlmApi(remoto, direccion)
                                "JEPA" -> PantallaJepa(remoto, direccion)
                                "Política de reintentos" -> PantallaReintentos(remoto, direccion)
                                "Contexto LLM" -> PantallaContextoLlm(remoto, direccion)
                                "Ruido de tráfico" -> PantallaRuido(remoto, direccion)
                                "SSRF Protección" -> PantallaSsrf(remoto, direccion)
                                "Frontera de exploración" -> PantallaFrontera(remoto, direccion)
                                "Intenciones de exploración" -> PantallaIntenciones(remoto, direccion)
                                "Tokens de exploración" -> PantallaTokensExploracion(remoto, direccion)
                                "Anfitriones" -> PantallaAnfitriones(remoto, direccion)
                                "Ganchos de tráfico" -> PantallaGanchos(remoto, direccion)
                                "Reglas de tráfico" -> PantallaReglasTrafico(remoto, direccion)
                                "Crear empresa" -> PantallaCrearEmpresa(remoto, direccion)
                                "Editar empresa" -> PantallaEditarEmpresa(remoto, direccion)
                                "Crear categoría" -> PantallaCrearCategoria(remoto, direccion)
                                "Crear habilidad" -> PantallaCrearHabilidad(remoto, direccion)
                                "Añadir perfil LLM" -> PantallaAnadirPerfilLlm(remoto, direccion)
                                "Añadir servidor MCP" -> PantallaAnadirServidorMcp(remoto, direccion)
                                "Nuevo canal de notificación" -> PantallaNuevoCanal(remoto, direccion)
                                "Nueva regla de activos" -> PantallaNuevaReglaActivos(remoto, direccion)
                                "Nueva regla de intercepción" -> PantallaNuevaReglaIntercepcion(remoto, direccion)
                                "¿Dónde corre?" -> PantallaDondeCorre(remoto, direccion)
                                "Configurar agente" -> PantallaConfigurarAgente(remoto, direccion)
                                "Detalle de conversación" -> PantallaDetalleConversacion(remoto, direccion)
                                "Detalle de ejecución" -> PantallaDetalleEjecucion(remoto, direccion)
                                "Detalle de activo" -> PantallaDetalleActivo(remoto, direccion)
                                "Detalle de tráfico" -> PantallaDetalleTrafico(remoto, direccion)
                                "Tráfico respuesta" -> PantallaTraficoRespuesta(remoto, direccion)
                                "Confirmación reforzada" -> PantallaConfirmacionReforzada(remoto, direccion)
                                "Eliminar hallazgo" -> PantallaEliminarHallazgo(remoto, direccion)
                                "Repetir tráfico" -> PantallaRepetirTrafico(remoto, direccion)
                                "Cargando Panel" -> PantallaCargandoPanel(remoto, direccion)
                                "Error del servidor" -> PantallaErrorServidor(remoto, direccion)
                                "Sesión revocada" -> PantallaSesionRevocada(remoto, direccion)
                                "Tráfico captura desactivada" -> PantallaCapturaDesactivada(remoto, direccion)
                                "Navegador desactivado" -> PantallaNavegadorDesactivado(remoto, direccion)
                                "Sincronización sin configurar" -> PantallaSincronizacionSinConfigurar(remoto, direccion)
                                "Cobertura desactivada" -> PantallaCoberturaDesactivada(remoto, direccion)
                                "Vacío general" -> PantallaVacioGeneral(remoto, direccion)
                                "Tareas en lote" -> PantallaTareasLote(remoto, direccion)
                                "Objetivos de tarea" -> PantallaObjetivosTarea(remoto, direccion)
                                "Restricciones de tarea" -> PantallaRestriccionesTarea(remoto, direccion)
                                "Editar empresa detalle" -> PantallaEditarEmpresa2(remoto, direccion)
                                "Añadir proxy grupo" -> PantallaAnadirProxiGrupo(remoto, direccion)
                                "Conversaciones avanzadas" -> PantallaConversacionesAvanzadas(remoto, direccion)
                                "Agentes por dentro" -> PantallaAgentesPorDentro(remoto, direccion)
                                "Cargando Tareas" -> PantallaCargandoTareas(remoto, direccion)
                                "Tareas vacío" -> PantallaTareasVacio(remoto, direccion)
                                "Error de hallazgos" -> PantallaErrorHallazgos(remoto, direccion)
                                "Cargando Activos" -> PantallaCargandoActivos(remoto, direccion)
                                "Panel vacío" -> PantallaPanelVacio(remoto, direccion)
                                "Error de tráfico" -> PantallaErrorTrafico(remoto, direccion)
                                "Editar perfil" -> PantallaEditarPerfil(remoto, direccion)
                                "Editar servidor MCP" -> PantallaEditarMcp(remoto, direccion)
                                "Cargando hallazgos" -> PantallaCargandoHallazgos(remoto, direccion)
                                "Chat vacío" -> PantallaChatVacio(remoto, direccion)
                                "Editar habilidad" -> PantallaEditarHabilidad(remoto, direccion)
                                "Eliminar tarea" -> PantallaEliminarTarea(remoto, direccion)
                                "Sin actividad" -> PantallaSinActividad(remoto, direccion)
                                "Error de activos" -> PantallaErrorActivos(remoto, direccion)
                                "Editar canal" -> PantallaEditarCanal(remoto, direccion)
                                "Eliminar activo" -> PantallaEliminarActivo(remoto, direccion)
                                "Cargando Tráfico" -> PantallaCargandoTrafico(remoto, direccion)
                                "Panel vacío general" -> PantallaPanelVacioGeneral(remoto, direccion)
                                "Editar regla intercepción" -> PantallaEditarReglaIntercepcion(remoto, direccion)
                                "Eliminar credencial" -> PantallaEliminarCredencial(remoto, direccion)
                                "Cargando actualización" -> PantallaCargandoActualizacion(remoto, direccion)
                                "Cargando Notificaciones" -> PantallaCargandoNotificaciones(remoto, direccion)
                                "Eliminar agente" -> PantallaEliminarAgente(remoto, direccion)
                                "Editar plantilla" -> PantallaEditarPlantilla(remoto, direccion)
                                "Todo listo" -> PantallaTodoListo(remoto, direccion)
                                "Cargando Registros" -> PantallaCargandoRegistros(remoto, direccion)
                                "Eliminar plantilla" -> PantallaEliminarPlantilla(remoto, direccion)
                                "Editar categoría" -> PantallaEditarCategoria(remoto, direccion)
                                "Sin registros" -> PantallaSinRegistros(remoto, direccion)
                                "Vacío habilidades" -> PantallaVacioHabilidades(remoto, direccion)
                                "Editar agente" -> PantallaEditarAgente(remoto, direccion)
                                "Eliminar servidor MCP" -> PantallaEliminarMcp(remoto, direccion)
                                "Cargando Habilidades" -> PantallaCargandoHabilidades(remoto, direccion)
                                "Vacío herramientas" -> PantallaVacioHerramientas(remoto, direccion)
                                "Editar herramienta propia" -> PantallaEditarHerramientaPropia(remoto, direccion)
                                "Eliminar perfil LLM" -> PantallaEliminarPerfilLlm(remoto, direccion)
                                "Cargando Herramientas" -> PantallaCargandoHerramientas(remoto, direccion)
                                "MCP sin servidores" -> PantallaMcpSinServidores(remoto, direccion)
                                "Editar regla activos" -> PantallaEditarReglaActivos(remoto, direccion)
                                "Eliminar habilidad" -> PantallaEliminarHabilidad(remoto, direccion)
                                "Cargando MCP" -> PantallaCargandoMcp(remoto, direccion)
                                "Modelos LLM sin perfiles" -> PantallaModelosLlmSinPerfiles(remoto, direccion)
                                "Editar empresa 150" -> PantallaEditarEmpresa3(remoto, direccion)
                                "Eliminar herramienta" -> PantallaEliminarHerramienta(remoto, direccion)
                                "Cargando Modelos LLM" -> PantallaCargandoModelosLlm(remoto, direccion)
                                "Panel sin actividad" -> PantallaPanelSinActividad(remoto, direccion)
                                "Crear categoría 154" -> PantallaCrearCategoria2(remoto, direccion)
                                "Eliminar empresa" -> PantallaEliminarEmpresa(remoto, direccion)
                                "Cargando agentes" -> PantallaCargandoAgentes(remoto, direccion)
                                "Panel sin credenciales" -> PantallaPanelSinCredenciales(remoto, direccion)
                                "Crear plantilla" -> PantallaCrearPlantilla(remoto, direccion)
                                "Eliminar categoría" -> PantallaEliminarCategoria(remoto, direccion)
                                "Cargando Credenciales" -> PantallaCargandoCredenciales(remoto, direccion)
                                "Cargando Navegador" -> PantallaCargandoNavegador(remoto, direccion)
                                "Eliminar regla activa" -> PantallaEliminarReglaActiva(remoto, direccion)
                                "Crear perfil LLM 166" -> PantallaCrearPerfilLlm2(remoto, direccion)
                                "Navegador sin sesiones" -> PantallaNavegadorSinSesiones(remoto, direccion)
                                "Cargando espacio" -> PantallaCargandoEspacio(remoto, direccion)
                                "Eliminar regla intercepción" -> PantallaEliminarReglaIntercepcion(remoto, direccion)
                                "Crear agente" -> PantallaCrearAgente(remoto, direccion)
                                "Espacio sin archivos" -> PantallaEspacioSinArchivos(remoto, direccion)
                                "Grabación sin grabaciones" -> PantallaGrabacionSinGrabaciones(remoto, direccion)
                                "Crear canal notificación" -> PantallaCrearCanalNotificacion(remoto, direccion)
                                "Eliminar canal notificación" -> PantallaEliminarCanalNotificacion(remoto, direccion)
                                "Cargando Grabación LLM" -> PantallaCargandoGrabacionLlm(remoto, direccion)
                                "Panel sin datos" -> PantallaPanelSinDatos(remoto, direccion)
                                "Crear servidor MCP 174" -> PantallaCrearServidorMcp2(remoto, direccion)
                                "Archivar tarea" -> PantallaArchivarTarea(remoto, direccion)
                                "Cargando Bot chat" -> PantallaCargandoBotChat(remoto, direccion)
                                "Panel vacío 177" -> PantallaPanelVacio177(remoto, direccion)
                                "Pausar tarea" -> PantallaPausarTarea(remoto, direccion)
                                "Exportar informe" -> PantallaExportarInforme(remoto, direccion)
                                "Cargando Ajustes" -> PantallaCargandoAjustes(remoto, direccion)
                                "Empresas sin empresas" -> PantallaEmpresasSinEmpresas(remoto, direccion)
                                "Reanudar tarea" -> PantallaReanudarTarea(remoto, direccion)
                                "Exportar tráfico" -> PantallaExportarTrafico(remoto, direccion)
                                "Cargando Empresas" -> PantallaCargandoEmpresas(remoto, direccion)
                                "Panel aún sin actividad" -> PantallaPanelAunSinActividad(remoto, direccion)
                                "Detener tarea" -> PantallaDetenerTarea(remoto, direccion)
                                "Exportar hallazgos" -> PantallaExportarHallazgos(remoto, direccion)
                                "Cargando categorías" -> PantallaCargandoCategorias(remoto, direccion)
                                "Panel vacío plantillas" -> PantallaPanelVacioPlantillas(remoto, direccion)
                                "Retestear hallazgo" -> PantallaRetestearHallazgo(remoto, direccion)
                                "Importar activos" -> PantallaImportarActivos(remoto, direccion)
                                "Cargando Plantillas" -> PantallaCargandoPlantillas(remoto, direccion)
                                "Panel vacío sin tokens" -> PantallaPanelVacioSinTokens(remoto, direccion)
                                "Profundizar hallazgo" -> PantallaProfundizarHallazgo(remoto, direccion)
                                "Añadir activo" -> PantallaAnadirActivo(remoto, direccion)
                                "Cargando Tokens" -> PantallaCargandoTokens(remoto, direccion)
                                "Auditoría sin registros" -> PantallaAuditoriaSinRegistros(remoto, direccion)
                                "Crear token" -> PantallaCrearToken(remoto, direccion)
                                "Editar activo" -> PantallaEditarActivo(remoto, direccion)
                                "Cargando Auditoría" -> PantallaCargandoAuditoria(remoto, direccion)
                                "Proxies sin grupos" -> PantallaProxiesSinGrupos(remoto, direccion)
                                "Revocar token" -> PantallaRevocarToken(remoto, direccion)
                                "Añadir credencial" -> PantallaAnadirCredencial(remoto, direccion)
                                "Cargando Proxies" -> PantallaCargandoProxies(remoto, direccion)
                                "DNSLog sin registros" -> PantallaDnslogSinRegistros(remoto, direccion)
                                "Editar credencial" -> PantallaEditarCredencial(remoto, direccion)
                                "Eliminar proxy" -> PantallaEliminarProxy(remoto, direccion)
                                "Cargando DNSLog" -> PantallaCargandoDnslog(remoto, direccion)
                                "JEPA sin modelo" -> PantallaJepaSinModelo(remoto, direccion)
                                "Crear grupo proxies" -> PantallaCrearGrupoProxies(remoto, direccion)
                                "Regenerar dominio DNSLog" -> PantallaRegenerarDominioDnslog(remoto, direccion)
                                "Cargando JEPA" -> PantallaCargandoJepa(remoto, direccion)
                                "Panel sin tareas" -> PantallaPanelSinTareas(remoto, direccion)
                                "Editar grupo proxies" -> PantallaEditarGrupoProxies(remoto, direccion)
                                "Configurar modelo JEPA" -> PantallaConfigurarModeloJepa(remoto, direccion)
                                "Cargando Panel 216" -> PantallaCargandoPanel216(remoto, direccion)
                                "Panel SSRF sin reglas" -> PantallaPanelSsrfSinReglas(remoto, direccion)
                                "Eliminar grupo proxies" -> PantallaEliminarGrupoProxies(remoto, direccion)
                                "Nueva regla de ruido" -> PantallaNuevaReglaRuido(remoto, direccion)
                                "Cargando SSRF" -> PantallaCargandoSsrf(remoto, direccion)
                                "Frontera sin reglas" -> PantallaFronteraSinReglas(remoto, direccion)
                                "Editar regla de ruido" -> PantallaEditarReglaRuido(remoto, direccion)
                                "Nueva regla SSRF" -> PantallaNuevaReglaSsrf(remoto, direccion)
                                "Cargando Frontera" -> PantallaCargandoFrontera(remoto, direccion)
                                "Intenciones sin intenciones" -> PantallaIntencionesSinIntenciones(remoto, direccion)
                                "Editar regla SSRF" -> PantallaEditarReglaSsrf(remoto, direccion)
                                "Definir frontera de alcance" -> PantallaDefinirFronteraAlcance(remoto, direccion)
                                "Cargando Intenciones" -> PantallaCargandoIntenciones(remoto, direccion)
                                "Panel listo para empezar" -> PantallaPanelListoParaEmpezar(remoto, direccion)
                                "Nueva intención" -> PantallaNuevaIntencion(remoto, direccion)
                                "Eliminar regla SSRF" -> PantallaEliminarReglaSsrf(remoto, direccion)
                                "Cargando Panel tokens" -> PantallaCargandoPanelTokens(remoto, direccion)
                                "Sin anfitriones" -> PantallaSinAnfitriones(remoto, direccion)
                                "Editar intención" -> PantallaEditarIntencion(remoto, direccion)
                                "Eliminar regla de ruido" -> PantallaEliminarReglaRuido(remoto, direccion)
                                "Cargando Anfitriones" -> PantallaCargandoAnfitriones(remoto, direccion)
                                "Sin ganchos" -> PantallaSinGanchos(remoto, direccion)
                                "Añadir anfitrión" -> PantallaAnadirAnfitrion(remoto, direccion)
                                "Eliminar intención" -> PantallaEliminarIntencion(remoto, direccion)
                                "Cargando Ganchos" -> PantallaCargandoGanchos(remoto, direccion)
                                "Sin actividad reglas" -> PantallaSinActividadReglas(remoto, direccion)
                                "Editar anfitrión" -> PantallaEditarAnfitrion(remoto, direccion)
                                "Crear gancho de tráfico" -> PantallaCrearGanchoTrafico(remoto, direccion)
                                "Cargando reglas tráfico" -> PantallaCargandoReglasTrafico(remoto, direccion)
                                "Vacío paridad servidor" -> PantallaVacioParidad(remoto, direccion)
                                "Editar gancho de tráfico" -> PantallaEditarGanchoTrafico(remoto, direccion)
                                "Eliminar anfitrión" -> PantallaEliminarAnfitrion(remoto, direccion)
                                "Panel paridad cargando" -> PantallaPanelParidadCargando(remoto, direccion)
                                "Destinos sin datos" -> PantallaDestinosSinDatos(remoto, direccion)
                                "Nueva regla de tráfico" -> PantallaNuevaReglaTrafico(remoto, direccion)
                                "Eliminar gancho tráfico" -> PantallaEliminarGanchoTrafico(remoto, direccion)
                                "Cargando Local destinos" -> PantallaCargandoLocalDestinos(remoto, direccion)
                                "Panel vacío local" -> PantallaPanelVacioLocal(remoto, direccion)
                                "Editar regla de tráfico" -> PantallaEditarReglaTrafico(remoto, direccion)
                                "Eliminar regla tráfico" -> PantallaEliminarReglaTrafico(remoto, direccion)
                                "Cargando caché local" -> PantallaCargandoCacheLocal(remoto, direccion)
                                "Panel vacío cola" -> PantallaPanelVacioCola(remoto, direccion)
                                "Limpiar caché local" -> PantallaLimpiarCacheLocal(remoto, direccion)
                                "Descartar cola local" -> PantallaDescartarColaLocal(remoto, direccion)
                                "Cargando cola local" -> PantallaCargandoColaLocal(remoto, direccion)
                                "Extractor APK vacío" -> PantallaExtractorApkVacio(remoto, direccion)
                                "Elegir archivo APK" -> PantallaElegirArchivoApk(remoto, direccion)
                                "Confirmar envío cola" -> PantallaConfirmarEnvioCola(remoto, direccion)
                                "Cargando extractor APK" -> PantallaCargandoExtractorApk(remoto, direccion)
                                "Panel sin resultados" -> PantallaPanelSinResultados(remoto, direccion)
                                "Definir alcance local" -> PantallaDefinirAlcanceLocal(remoto, direccion)
                                "Resultado extractor APK" -> PantallaResultadoExtractorApk(remoto, direccion)
                                "Cargando entorno análisis" -> PantallaCargandoEntornoAnalisis(remoto, direccion)
                                "Panel LLM sin clave" -> PantallaPanelLlmSinClave(remoto, direccion)
                                "Guardar clave LLM API" -> PantallaGuardarClaveLlmApi(remoto, direccion)
                                "Eliminar alcance local" -> PantallaEliminarAlcanceLocal(remoto, direccion)
                                "Cargando LLM API local" -> PantallaCargandoLlmApiLocal(remoto, direccion)
                                "Sin actividad servidor" -> PantallaSinActividadServidor(remoto, direccion)
                                "Borrar clave LLM API" -> PantallaBorrarClaveLlmApi(remoto, direccion)
                                "Grupo funciones" -> PantallaGrupoFunciones(remoto, direccion)
                                "Cargando funciones servidor" -> PantallaCargandoFuncionesServidor(remoto, direccion)
                                "Operación servidor" -> PantallaOperacionServidor(remoto, direccion)
                                "Confirmar operación" -> PantallaConfirmarOperacion(remoto, direccion)
                                "Resultado operación" -> PantallaResultadoOperacion(remoto, direccion)
                                "Error operación servidor" -> PantallaErrorOperacionServidor(remoto, direccion)
                                "Confirmar borrado servidor" -> PantallaConfirmarBorradoServidor(remoto, direccion)
                                "Parámetros inválidos" -> PantallaParametrosInvalidos(remoto, direccion)
                                "Sin conexión operación" -> PantallaSinConexionOperacion(remoto, direccion)
                                "Tareas en lote 284" -> PantallaTareasEnLote284(remoto, direccion)
                                "Conversaciones avanzadas 285" -> PantallaConversacionesAvanzadas285(remoto, direccion)
                                "Agentes avanzados 286" -> PantallaAgentesAvanzados286(remoto, direccion)
                                "Tráfico avanzado" -> PantallaTraficoAvanzado(remoto, direccion)
                                "Avanzado operaciones" -> PantallaAvanzadoOperaciones(remoto, direccion)
                                "Hallazgos 289" -> PantallaHallazgos289(remoto, direccion)
                                "Intercepción avanzada" -> PantallaIntercepcionAvanzada(remoto, direccion)
                                "Modelos 291" -> PantallaModelos291(remoto, direccion)
                                "Alcance autorizado" -> PantallaAlcanceAutorizado(remoto, direccion)
                                "Hola, equipo" -> PantallaHolaEquipo(remoto, direccion)
                                "Subidas por trozos" -> PantallaSubidasPorTrozos(remoto, direccion)
                                "Activos en lote" -> PantallaActivosEnLote(remoto, direccion)
                                "Herramientas propias" -> PantallaHerramientasPropias(remoto, direccion)
                                "Navegador 297" -> PantallaNavegador297(remoto, direccion)
                                "Chat 298" -> PantallaChat298(remoto, direccion)
                                "Visibilidad" -> PantallaVisibilidad(remoto, direccion)
                                "Espacio de trabajo 300" -> PantallaEspacioTrabajo300(remoto, direccion)
                                "Sesión activa" -> PantallaSesionActiva(remoto, direccion)
                                "Limpieza servidor" -> PantallaLimpiezaServidor(remoto, direccion)
                                "Sincronización" -> PantallaSincronizacion(remoto, direccion)
                                "Grupo proxies" -> PantallaGrupoProxies(remoto, direccion)
                                "Más 305" -> PantallaMas305(remoto, direccion)
                                "Categorías 306" -> PantallaCategorias306(remoto, direccion)
                                "Tareas 307" -> PantallaTareas307(remoto, direccion)
                                "Error panel" -> PantallaErrorPanel(remoto, direccion)
                                "Error tareas" -> PantallaErrorTareas(remoto, direccion)
                                "Error Chat" -> PantallaErrorChat(remoto, direccion)
                                "Panel error agentes" -> PantallaPanelErrorAgentes(remoto, direccion)
                                "Herramientas error" -> PantallaHerramientasError(remoto, direccion)
                                "Error MCP" -> PantallaErrorMcp(remoto, direccion)
                                "Habilidades error" -> PantallaHabilidadesError(remoto, direccion)
                                "Error Modelos LLM" -> PantallaErrorModelosLlm(remoto, direccion)
                                "Aprobaciones error" -> PantallaAprobacionesError(remoto, direccion)
                                "Registros error" -> PantallaRegistrosError(remoto, direccion)
                                "Notificaciones error" -> PantallaNotificacionesError(remoto, direccion)
                                "Error sincronización panel" -> PantallaErrorSincronizacionPanel(remoto, direccion)
                                "Error espacio trabajo" -> PantallaErrorEspacioTrabajo(remoto, direccion)
                                "Hallazgos vacío" -> PantallaHallazgosVacio("0", "0", "0", null) { pestana = "Hallazgos" }
                                "Panel sin conexión" -> PantallaPanel(remoto, direccion, irA = { pestana = it },
                                    alEntrarLocal = { remoto = false; pestana = "Panel" }, forzarSinConexion = true)
                                "Detalle Sesiones" -> PantallaDetalleTarea(remoto, direccion, "Tarea", volver = { pestana = "Tareas" }, pestanaInicial = "Sesiones")
                                "Detalle Resumen" -> PantallaDetalleTarea(remoto, direccion, "Tarea", volver = { pestana = "Tareas" }, pestanaInicial = "Resumen")
                                "Detalle Grafo" -> PantallaDetalleTarea(remoto, direccion, "Tarea", volver = { pestana = "Tareas" }, pestanaInicial = "Grafo")
                                "Detalle Difusión" -> PantallaDetalleTarea(remoto, direccion, "Tarea", volver = { pestana = "Tareas" }, pestanaInicial = "Difusión")
                                "Detalle Dreamer" -> PantallaDetalleTarea(remoto, direccion, "Tarea", volver = { pestana = "Tareas" }, pestanaInicial = "Dreamer")
                                "Detalle Hallazgos" -> PantallaDetalleTarea(remoto, direccion, "Tarea", volver = { pestana = "Tareas" }, pestanaInicial = "Hallazgos")
                                "Detalle Reverificaciones" -> PantallaDetalleTarea(remoto, direccion, "Tarea", volver = { pestana = "Tareas" }, pestanaInicial = "Reverificaciones")
                                "Detalle Activos" -> PantallaDetalleTarea(remoto, direccion, "Tarea", volver = { pestana = "Tareas" }, pestanaInicial = "Activos")
                                "Detalle Credenciales" -> PantallaDetalleTarea(remoto, direccion, "Tarea", volver = { pestana = "Tareas" }, pestanaInicial = "Credenciales")
                                "Detalle Cobertura" -> PantallaDetalleTarea(remoto, direccion, "Tarea", volver = { pestana = "Tareas" }, pestanaInicial = "Cobertura")
                                "Detalle Aprobación" -> PantallaDetalleTarea(remoto, direccion, "Tarea", volver = { pestana = "Tareas" }, pestanaInicial = "Aprobación")
                                "Detalle Informe" -> PantallaDetalleTarea(remoto, direccion, "Tarea", volver = { pestana = "Tareas" }, pestanaInicial = "Informe")
                                "Más" -> PantallaMas(remoto, irA = { pestana = it },
                                    cambiarEntorno = { enEntorno = true })
                                else -> PantallaPanel(remoto, direccion, irA = { pestana = it }, alEntrarLocal = { remoto = false })
                            }
                        }
                    }
                    if (!enEntorno) {
                        BarraInferior(when {
                            detalleTarea != null -> "Tareas"
                            detalleHallazgo != null -> "Hallazgos"
                            else -> when (pestana) { "Tráfico", "Chat", "Aprobaciones", "Modelos LLM", "Agentes", "Ejecución de herramientas", "Ajustes del sistema", "Acceso", "Habilidades", "Herramientas", "MCP", "Grabación LLM", "Navegador", "Espacio de trabajo", "Sincronización de activos", "Reglas de intercepción", "Intercepción de activos", "Bot de chat", "Registros", "Diálogo confirmación", "Empresas", "Categorías de tarea", "Plantillas de tarea", "Uso de tokens", "Auditoría", "Puerta de objetivo", "DNSLog", "Grupo de proxies", "Conversaciones", "Agentes avanzados", "Ajustes y paridad", "Cambiar contraseña", "Local en este teléfono", "Caché local", "Cola local cifrada", "Extractor de superficie APK", "Alcance local", "LLM por API", "JEPA", "Política de reintentos", "Contexto LLM", "Ruido de tráfico", "SSRF Protección", "Frontera de exploración", "Intenciones de exploración", "Tokens de exploración", "Anfitriones", "Ganchos de tráfico", "Reglas de tráfico", "Crear empresa", "Editar empresa", "Crear categoría", "Nueva regla de intercepción", "¿Dónde corre?", "Configurar agente", "Detalle de conversación", "Detalle de ejecución", "Detalle de activo", "Detalle de tráfico", "Tráfico respuesta", "Confirmación reforzada", "Eliminar hallazgo", "Repetir tráfico", "Cargando Panel", "Error del servidor", "Sesión revocada", "Tráfico captura desactivada", "Navegador desactivado", "Sincronización sin configurar", "Cobertura desactivada", "Vacío general", "Tareas en lote", "Objetivos de tarea", "Restricciones de tarea", "Editar empresa detalle", "Añadir proxy grupo", "Conversaciones avanzadas", "Agentes por dentro", "Cargando Tareas", "Tareas vacío", "Error de hallazgos", "Cargando Activos", "Panel vacío", "Error de tráfico", "Editar perfil", "Editar servidor MCP", "Cargando hallazgos", "Chat vacío", "Editar habilidad", "Eliminar tarea", "Sin actividad", "Error de activos", "Editar canal", "Eliminar activo", "Cargando Tráfico", "Panel vacío general", "Editar regla intercepción", "Eliminar credencial", "Cargando actualización", "Sin registros", "Grabación sin grabaciones", "Crear canal notificación", "Eliminar canal notificación", "Cargando Grabación LLM", "Panel sin datos", "Crear servidor MCP 174", "Archivar tarea", "Cargando Bot chat", "Panel vacío 177", "Pausar tarea", "Exportar informe", "Cargando Ajustes", "Empresas sin empresas", "Reanudar tarea", "Exportar tráfico", "Cargando Empresas", "Panel aún sin actividad", "Detener tarea", "Exportar hallazgos", "Cargando categorías", "Panel vacío plantillas", "Retestear hallazgo", "Importar activos", "Cargando Plantillas", "Panel vacío sin tokens", "Profundizar hallazgo", "Añadir activo", "Cargando Tokens", "Auditoría sin registros", "Crear token", "Editar activo", "Cargando Auditoría", "Proxies sin grupos", "Revocar token", "Añadir credencial", "Cargando Proxies", "DNSLog sin registros", "Editar credencial", "Eliminar proxy", "Cargando DNSLog", "JEPA sin modelo", "Crear grupo proxies", "Regenerar dominio DNSLog", "Cargando JEPA", "Panel sin tareas", "Editar grupo proxies", "Configurar modelo JEPA", "Cargando Panel 216", "Panel SSRF sin reglas", "Eliminar grupo proxies", "Nueva regla de ruido", "Cargando SSRF", "Frontera sin reglas", "Editar regla de ruido", "Nueva regla SSRF", "Cargando Frontera", "Intenciones sin intenciones", "Editar regla SSRF", "Definir frontera de alcance", "Cargando Intenciones", "Panel listo para empezar", "Nueva intención", "Eliminar regla SSRF", "Cargando Panel tokens", "Sin anfitriones", "Editar intención", "Eliminar regla de ruido", "Cargando Anfitriones", "Sin ganchos", "Añadir anfitrión", "Eliminar intención", "Cargando Ganchos", "Sin actividad reglas", "Editar anfitrión", "Crear gancho de tráfico", "Cargando reglas tráfico", "Vacío paridad servidor", "Editar gancho de tráfico", "Eliminar anfitrión", "Panel paridad cargando", "Destinos sin datos", "Nueva regla de tráfico", "Eliminar gancho tráfico", "Cargando Local destinos", "Panel vacío local", "Editar regla de tráfico", "Eliminar regla tráfico", "Cargando caché local", "Panel vacío cola", "Limpiar caché local", "Descartar cola local", "Cargando cola local", "Extractor APK vacío", "Elegir archivo APK", "Confirmar envío cola", "Cargando extractor APK", "Panel sin resultados", "Definir alcance local", "Resultado extractor APK", "Cargando entorno análisis", "Panel LLM sin clave", "Guardar clave LLM API", "Eliminar alcance local", "Cargando LLM API local" -> "Más"; "Nueva tarea", "Detalle Sesiones", "Detalle Resumen", "Detalle Grafo", "Detalle Difusión", "Detalle Dreamer", "Detalle Hallazgos", "Detalle Reverificaciones", "Detalle Activos", "Detalle Credenciales", "Detalle Cobertura", "Detalle Aprobación", "Detalle Informe" -> "Tareas"; "Hallazgos vacío" -> "Hallazgos"; "Panel sin conexión" -> "Panel"; else -> pestana }
                        }) { detalleTarea = null; detalleHallazgo = null; pestana = it }
                        Spacer(Modifier.windowInsetsPadding(WindowInsets.navigationBars))
                    }
                }
            }
        }
    }
}
