package com.kathsoft.visor.app.view.fiscal;

import com.kathsoft.visor.app.service.fiscal.EvidenciaFinancieraService;
import com.kathsoft.visor.app.service.fiscal.EvidenciaFinancieraService.AplicacionRegistrada;
import com.kathsoft.visor.app.service.fiscal.EvidenciaFinancieraService.ReferenciaRep;
import com.kathsoft.visor.app.service.fiscal.EvidenciaFinancieraService.MovimientoHistorial;
import com.kathsoft.visor.app.service.fiscal.EvidenciaFinancieraService.PagoTotalSugerido;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.*;
import javax.swing.text.MaskFormatter;

/**
 * Formulario de una factura: registra evidencia o ajuste sobre el modelo
 * financiero existente.
 */
public class Fr_DatosEvidencia extends JDialog {
	private static final long serialVersionUID = 1L;
	private JPanel contenido, panelPago, panelAjuste;
	private JTabbedPane pestanas;
	private JComboBox<ReferenciaRep> rep;
	private JCheckBox vincularRegistrado;
	private JComboBox<AplicacionRegistrada> registrados;
	private JComboBox<MovimientoHistorial> historial;
	private JLabel lblHistorial;
	private JComboBox<String> tipoAjuste;
	private JFormattedTextField fechaPago, fechaAjuste;
	private JTextField moneda, importePago, importeFactura, referencia, motivoPago, soporte, importeAjuste,
			motivoAjuste;
	private JLabel lblFechaPago, lblMoneda, lblImportePago, lblImporteFactura, lblReferencia, lblMotivoPago, lblRep;
	private JLabel lblRegistrado;
	private JLabel lblFechaAjuste, lblTipoAjuste, lblSoporte, lblImporteAjuste, lblMotivoAjuste, estado;
	private JButton guardar, cerrar, liquidar, revertir;
	private EvidenciaFinancieraService servicio;
	private Long actor;
	private long titular, documento;
	private boolean ocupado;
	private int generacion;

	private record Opciones(List<ReferenciaRep> referencias, List<AplicacionRegistrada> aplicaciones,
			List<MovimientoHistorial> historial, PagoTotalSugerido sugerencia) {
	}

	/** Constructor visual público sin persistencia, archivos ni red. */
	public Fr_DatosEvidencia() {
		setTitle("Evidencia de cobro, pago o ajuste");
		setModal(true);
		setSize(780, 540);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		contenido = new JPanel();
		setContentPane(contenido);
		panelPago = new JPanel();
		panelAjuste = new JPanel();
		pestanas = new JTabbedPane();
		lblRep = new JLabel("REP disponible");
		rep = new JComboBox<>();
		rep.setToolTipText("Sin REP: evidencia administrativa. Con REP: se vincula sin duplicarlo.");
		vincularRegistrado = new JCheckBox("Vincular pago ya registrado");
		vincularRegistrado.setToolTipText(
				"Concilia un pago manual existente con un REP posterior; conserva movimiento y aplicación.");
		lblRegistrado = new JLabel("Pago / cobro registrado");
		registrados = new JComboBox<>();
		lblHistorial = new JLabel("Historial de movimientos");
		historial = new JComboBox<>();
		historial.setToolTipText("Pagos manuales, conciliados con REP y revertidos. Seleccione para consultar el movimiento.");
		liquidar = new JButton("Marcar pagado total");
		liquidar.setToolTipText("Confirma el saldo completo usando como propuesta la fecha de la factura.");
		revertir = new JButton("Revertir pago manual");
		revertir.setToolTipText("Anula el efecto financiero de un pago manual sin borrarlo; conserva auditoría.");
		registrados
				.setToolTipText("Aplicaciones manuales de esta factura aún sin REP. Se muestran hasta 200 opciones.");
		lblFechaPago = new JLabel("Fecha y hora del pago");
		fechaPago = new JFormattedTextField();
		lblMoneda = new JLabel("Moneda del pago");
		moneda = new JTextField("MXN");
		lblImportePago = new JLabel("Importe en moneda del pago");
		importePago = new JTextField();
		lblImporteFactura = new JLabel("Importe aplicado en moneda de factura");
		importeFactura = new JTextField();
		lblReferencia = new JLabel("Referencia de evidencia");
		referencia = new JTextField();
		lblMotivoPago = new JLabel("Justificación");
		motivoPago = new JTextField();
		lblFechaAjuste = new JLabel("Fecha del ajuste");
		fechaAjuste = new JFormattedTextField();
		lblTipoAjuste = new JLabel("Tipo");
		tipoAjuste = new JComboBox<>(new String[] { "NOTA_CREDITO", "DESCUENTO", "DEVOLUCION", "ANTICIPO", "OTRO" });
		lblSoporte = new JLabel("UUID del comprobante soporte");
		soporte = new JTextField();
		lblImporteAjuste = new JLabel("Importe en moneda de factura");
		importeAjuste = new JTextField();
		lblMotivoAjuste = new JLabel("Justificación");
		motivoAjuste = new JTextField();
		try {
			MaskFormatter pago = new MaskFormatter("####-##-## ##:##:##");
			pago.setPlaceholderCharacter('_');
			pago.install(fechaPago);
			MaskFormatter ajuste = new MaskFormatter("####-##-##");
			ajuste.setPlaceholderCharacter('_');
			ajuste.install(fechaAjuste);
		} catch (java.text.ParseException e) {
			throw new IllegalStateException(e);
		}
		fechaPago.setText(LocalDate.now() + " 12:00:00");
		fechaAjuste.setText(LocalDate.now().toString());
		GroupLayout p = new GroupLayout(panelPago);
		panelPago.setLayout(p);
		p.setAutoCreateGaps(true);
		p.setAutoCreateContainerGaps(true);
		p.setHorizontalGroup(p.createParallelGroup()
				.addGroup(p.createSequentialGroup().addComponent(vincularRegistrado).addComponent(liquidar))
				.addGroup(p.createSequentialGroup().addComponent(lblHistorial)
						.addComponent(historial,0,220,Short.MAX_VALUE).addComponent(revertir))
				.addGroup(p.createSequentialGroup()
				.addGroup(p.createParallelGroup().addComponent(lblRegistrado).addComponent(lblRep)
						.addComponent(lblFechaPago).addComponent(lblMoneda).addComponent(lblImportePago)
						.addComponent(lblImporteFactura).addComponent(lblReferencia).addComponent(lblMotivoPago))
				.addGroup(p.createParallelGroup().addComponent(registrados, 0, 260, Short.MAX_VALUE)
						.addComponent(rep, 0, 260, Short.MAX_VALUE).addComponent(fechaPago).addComponent(moneda)
						.addComponent(importePago).addComponent(importeFactura).addComponent(referencia)
						.addComponent(motivoPago))));
		p.setVerticalGroup(p.createSequentialGroup()
				.addGroup(p.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(vincularRegistrado).addComponent(liquidar))
				.addGroup(p.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(lblHistorial)
						.addComponent(historial).addComponent(revertir))
				.addGroup(p.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(lblRegistrado)
						.addComponent(registrados))
				.addGroup(p.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(lblRep).addComponent(rep))
				.addGroup(p.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(lblFechaPago)
						.addComponent(fechaPago))
				.addGroup(p.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(lblMoneda)
						.addComponent(moneda))
				.addGroup(p.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(lblImportePago)
						.addComponent(importePago))
				.addGroup(p.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(lblImporteFactura)
						.addComponent(importeFactura))
				.addGroup(p.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(lblReferencia)
						.addComponent(referencia))
				.addGroup(p.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(lblMotivoPago)
						.addComponent(motivoPago)));
		GroupLayout a = new GroupLayout(panelAjuste);
		panelAjuste.setLayout(a);
		a.setAutoCreateGaps(true);
		a.setAutoCreateContainerGaps(true);
		a.setHorizontalGroup(a.createSequentialGroup()
				.addGroup(a.createParallelGroup().addComponent(lblFechaAjuste).addComponent(lblTipoAjuste)
						.addComponent(lblSoporte).addComponent(lblImporteAjuste).addComponent(lblMotivoAjuste))
				.addGroup(a.createParallelGroup().addComponent(fechaAjuste).addComponent(tipoAjuste)
						.addComponent(soporte).addComponent(importeAjuste).addComponent(motivoAjuste)));
		a.setVerticalGroup(a.createSequentialGroup()
				.addGroup(a.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(lblFechaAjuste)
						.addComponent(fechaAjuste))
				.addGroup(a.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(lblTipoAjuste)
						.addComponent(tipoAjuste))
				.addGroup(a.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(lblSoporte)
						.addComponent(soporte))
				.addGroup(a.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(lblImporteAjuste)
						.addComponent(importeAjuste))
				.addGroup(a.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(lblMotivoAjuste)
						.addComponent(motivoAjuste)));
		pestanas.addTab("Pago / cobro", panelPago);
		pestanas.addTab("Ajuste de saldo", panelAjuste);
		estado = new JLabel(
				"Evidencia administrativa no garantiza acreditamiento. Una nota de crédito no prueba restitución de dinero.");
		guardar = new JButton("Guardar");
		guardar.setEnabled(false);
		cerrar = new JButton("Cerrar");
		GroupLayout g = new GroupLayout(contenido);
		contenido.setLayout(g);
		g.setAutoCreateGaps(true);
		g.setAutoCreateContainerGaps(true);
		g.setHorizontalGroup(g.createParallelGroup().addComponent(pestanas).addComponent(estado)
				.addGroup(g.createSequentialGroup().addComponent(guardar).addComponent(cerrar)));
		g.setVerticalGroup(g.createSequentialGroup().addComponent(pestanas).addComponent(estado).addGroup(
				g.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(guardar).addComponent(cerrar)));
		rep.addActionListener(e -> {
			if (!vincularRegistrado.isSelected())
				presentarRep();
			controles();
		});
		registrados.addActionListener(e -> {
			if (!ocupado && registrados.getSelectedItem()!=null) presentarRegistrado();
			controles();
		});
		historial.addActionListener(e -> {
			if (!ocupado && historial.getSelectedItem()!=null) presentarHistorial();
			controles();
		});
		liquidar.addActionListener(e -> liquidar());
		revertir.addActionListener(e -> revertir());
		vincularRegistrado.addActionListener(e -> {
			if (vincularRegistrado.isSelected())
				presentarRegistrado();
			else
				presentarRep();
			controles();
		});
		pestanas.addChangeListener(e -> controles());
		guardar.addActionListener(e -> guardar());
		cerrar.addActionListener(e -> dispose());
		controles();
	}

	/** Inyecta factura y obtiene opciones REP fuera del EDT. */
	public void configurar(EvidenciaFinancieraService servicio, Long actor, long titular, long documento) {
		this.servicio = servicio;
		this.actor = actor;
		this.titular = titular;
		this.documento = documento;
		ocupado = true;
		int token = ++generacion;
		rep.removeAllItems();
		registrados.removeAllItems();
		historial.removeAllItems();
		vincularRegistrado.setSelected(false);
		controles();
		new SwingWorker<Opciones, Void>() {
			@Override
			protected Opciones doInBackground() {
				return new Opciones(servicio.referencias(actor, titular, documento),
						servicio.aplicacionesNoVinculadas(actor, titular, documento),
						servicio.historial(actor,titular,documento),
						servicio.sugerirPagoTotal(actor,titular,documento));
			}

			@Override
			protected void done() {
				if (token != generacion)
					return;
				try {
					Opciones opciones = get();
					rep.addItem(null);
					for (ReferenciaRep r : opciones.referencias())
						rep.addItem(r);
					for (AplicacionRegistrada a : opciones.aplicaciones())
						registrados.addItem(a);
					for (MovimientoHistorial m : opciones.historial())
						historial.addItem(m);
					ocupado = false;
					PagoTotalSugerido sugerencia=opciones.sugerencia();
					fechaPago.setText(sugerencia.fecha().atTime(12,0).toString().replace('T',' '));
					moneda.setText(sugerencia.moneda());
					importePago.setText(sugerencia.pendiente().toPlainString());
					importeFactura.setText(sugerencia.pendiente().toPlainString());
					// El historial es visible en el combo, pero no reemplaza los importes
					// propuestos para la siguiente parcialidad con los de un pago anterior.
					estado.setText("Historial: "+opciones.historial().size()+" movimiento(s). Pendiente documentado: "
						+sugerencia.pendiente()+" "+sugerencia.moneda()
						+". Método "+sugerencia.metodoPago()+" / forma "+sugerencia.formaPago());
					controles();
				} catch (Exception e) {
					estado.setText(causa(e));
					ocupado = false;
					guardar.setEnabled(false);
				}
			}
		}.execute();
	}

	private void presentarRep() {
		ReferenciaRep r = (ReferenciaRep) rep.getSelectedItem();
		if (r != null) {
			fechaPago.setText(r.fecha().toString().replace('T', ' '));
			moneda.setText(r.monedaPago());
			importePago.setText(r.importePago() == null ? "" : r.importePago().toPlainString());
			importeFactura.setText(r.importeFactura() == null ? "" : r.importeFactura().toPlainString());
			referencia.setText(r.uuid());
		}
	}

	private void presentarRegistrado() {
		AplicacionRegistrada a = (AplicacionRegistrada) registrados.getSelectedItem();
		if (a != null) {
			fechaPago.setText(a.fecha().toString().replace('T', ' '));
			moneda.setText(a.moneda());
			importePago.setText(a.importePago().toPlainString());
			importeFactura.setText(a.importeAplicado().toPlainString());
			referencia.setText(a.referencia() == null ? "" : a.referencia());
		}
	}

	private void presentarHistorial() {
		MovimientoHistorial m=(MovimientoHistorial)historial.getSelectedItem();
		if(m==null)return;
		fechaPago.setText(m.fecha().toString().replace('T',' '));
		moneda.setText(m.moneda());
		importePago.setText(m.importe().toPlainString());
		importeFactura.setText(m.aplicado().toPlainString());
		referencia.setText(m.referencia()==null?"":m.referencia());
	}

	private void liquidar(){
		if(!liquidar.isEnabled())return;
		try{
			LocalDateTime fecha=LocalDateTime.parse(fechaPago.getText().replace(' ','T'));
			int aceptar=JOptionPane.showConfirmDialog(this,
				"¿Confirma que el saldo de esta factura fue cubierto TOTALMENTE el "+fecha.toLocalDate()+"?\n"
					+"Se registrará evidencia administrativa sin modificar el XML.\n"
					+"No confirma automáticamente acreditamiento de IVA.",
				"Confirmar pago total",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE);
			if(aceptar!=JOptionPane.YES_OPTION)return;
			EvidenciaFinancieraService backend=servicio;Long usuario=actor;
			long contribuyente=titular,factura=documento;
			int token=++generacion;ocupado=true;controles();
			new SwingWorker<Long,Void>(){
				@Override protected Long doInBackground(){
					return backend.liquidarTotal(usuario,contribuyente,factura,fecha);
				}
				@Override protected void done(){
					if(token!=generacion)return;
					ocupado=false;
					try{get();dispose();}
					catch(Exception e){estado.setText(causa(e));}
					controles();
				}
			}.execute();
		}catch(RuntimeException e){estado.setText(e.getMessage());}
	}

	private void revertir(){
		if(!revertir.isEnabled())return;
		MovimientoHistorial m=(MovimientoHistorial)historial.getSelectedItem();
		if(m==null||!m.admiteReversion())return;
		String motivo=JOptionPane.showInputDialog(this,
			"Indique el motivo de la reversión del pago manual "+m.id()+":",
			"Reversión documentada",JOptionPane.QUESTION_MESSAGE);
		if(motivo==null)return;
		if(motivo.isBlank()){estado.setText("El motivo de reversión es obligatorio");return;}
		EvidenciaFinancieraService backend=servicio;Long usuario=actor;
		long contribuyente=titular,factura=documento;
		int token=++generacion;ocupado=true;controles();
		new SwingWorker<Void,Void>(){
			@Override protected Void doInBackground(){
				backend.revertirManual(usuario,contribuyente,factura,m.id(),motivo);
				return null;
			}
			@Override protected void done(){
				if(token!=generacion)return;
				ocupado=false;
				try{get();configurar(backend,usuario,contribuyente,factura);}
				catch(Exception e){estado.setText(causa(e));controles();}
			}
		}.execute();
	}

	private void controles() {
		boolean libre = servicio != null && !ocupado;
		boolean vincular = vincularRegistrado.isSelected();
		vincularRegistrado.setEnabled(libre && registrados.getItemCount() > 0);
		registrados.setEnabled(libre && registrados.getItemCount()>0);
		historial.setEnabled(libre && historial.getItemCount()>0);
		MovimientoHistorial m=(MovimientoHistorial)historial.getSelectedItem();
		revertir.setEnabled(libre && m!=null && m.admiteReversion());
		liquidar.setEnabled(libre && pestanas.getSelectedIndex()==0);
		rep.setEnabled(libre);
		fechaPago.setEnabled(libre && !vincular);
		moneda.setEnabled(libre && !vincular);
		importePago.setEnabled(libre && !vincular);
		importeFactura.setEnabled(libre && !vincular);
		referencia.setEnabled(libre && !vincular);
		motivoPago.setEnabled(libre);
		pestanas.setEnabled(!ocupado);
		guardar.setEnabled(libre && (pestanas.getSelectedIndex() != 0 || !vincular
				|| (registrados.getSelectedItem() != null && rep.getSelectedItem() != null)));
	}

	private void guardar() {
		if (ocupado || servicio == null)
			return;
		try {
			boolean pago = pestanas.getSelectedIndex() == 0;
			boolean vincular = pago && vincularRegistrado.isSelected();
			ReferenciaRep r = (ReferenciaRep) rep.getSelectedItem();
			AplicacionRegistrada registrada = (AplicacionRegistrada) registrados.getSelectedItem();
			if (vincular && (r == null || registrada == null))
				throw new IllegalArgumentException("Seleccione un pago registrado y un DR disponible");
			EvidenciaFinancieraService.Pago solicitud = pago && !vincular
					? new EvidenciaFinancieraService.Pago(LocalDateTime.parse(fechaPago.getText().replace(' ', 'T')),
							moneda.getText().strip().toUpperCase(java.util.Locale.ROOT),
							new BigDecimal(importePago.getText().strip()),
							new BigDecimal(importeFactura.getText().strip()), referencia.getText(),
							motivoPago.getText(), r == null ? null : r.id())
					: null;
			LocalDate fecha = pago ? null : LocalDate.parse(fechaAjuste.getText());
			BigDecimal importe = pago ? null : new BigDecimal(importeAjuste.getText().strip());
			String uuid = soporte.getText().strip(), tipo = (String) tipoAjuste.getSelectedItem(),
					motivo = motivoAjuste.getText();
			String motivoVinculo = motivoPago.getText();
			EvidenciaFinancieraService backend = servicio;
			Long usuario = actor;
			long contribuyente = titular, factura = documento;
			int token = ++generacion;
			ocupado = true;
			controles();
			new SwingWorker<Long, Void>() {
				@Override
				protected Long doInBackground() {
					if (vincular)
						return backend.vincular(usuario, contribuyente, factura, registrada.id(), r.id(),
								motivoVinculo);
					return pago ? backend.registrar(usuario, contribuyente, factura, solicitud)
							: backend.ajustarPorUuid(usuario, contribuyente, factura, uuid, fecha, tipo, importe,
									motivo);
				}

				@Override
				protected void done() {
					if (token != generacion)
						return;
					ocupado = false;
					try {
						get();
						dispose();
					} catch (Exception e) {
						estado.setText(causa(e));
					}
					controles();
				}
			}.execute();
		} catch (RuntimeException e) {
			estado.setText(e.getMessage());
		}
	}

	private static String causa(Exception e) {
		return (e.getCause() == null ? e : e.getCause()).getMessage();
	}
}
