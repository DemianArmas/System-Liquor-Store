package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.CashExpense;
import ec.edu.espe.systemliquorstore.model.DailyCashRecord;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Validation;
import ec.edu.espe.systemliquorstore.view.DailyCashFrame;
import ec.edu.espe.systemliquorstore.view.ViewDialogs;
import java.awt.Color;
import java.util.Locale;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public final class DailyCashFrameController {
    private final DailyCashFrame view; private final StoreController store;
    private final JTextField date, opening, description, expenseAmount, counted;
    private final JTable expensesTable; private final DefaultTableModel expensesModel;
    private final JLabel status, openingSummary, cashSalesSummary, paymentsSummary, expensesSummary, expectedSummary, countedSummary, differenceSummary;
    public DailyCashFrameController(ApplicationServices services, DailyCashFrame view, JTextField date, JTextField opening,
            JTextField description, JTextField expenseAmount, JTextField counted, JTable expensesTable,
            JLabel status, JLabel openingSummary, JLabel cashSalesSummary, JLabel paymentsSummary,
            JLabel expensesSummary, JLabel expectedSummary, JLabel countedSummary, JLabel differenceSummary) {
        this.store=new StoreController(services); this.view=view; this.date=date; this.opening=opening;
        this.description=description; this.expenseAmount=expenseAmount; this.counted=counted; this.expensesTable=expensesTable;
        this.status=status; this.openingSummary=openingSummary; this.cashSalesSummary=cashSalesSummary;
        this.paymentsSummary=paymentsSummary; this.expensesSummary=expensesSummary; this.expectedSummary=expectedSummary;
        this.countedSummary=countedSummary; this.differenceSummary=differenceSummary;
        this.expensesModel=(DefaultTableModel)expensesTable.getModel();
    }
    public void initialize() { expensesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); expensesTable.getTableHeader().setReorderingAllowed(false); date.setText(ViewDialogs.today()); refresh(); }
    public void refresh() {
        String d=date.getText().trim(); expensesModel.setRowCount(0); DailyCashRecord r=store.findCashByDate(d);
        if(r==null){ status.setForeground(new Color(180,35,24)); status.setText("Estado: Caja no abierta para "+d); openingSummary.setText("Efectivo Inicial: USD 0.00"); cashSalesSummary.setText("Ventas Contado del Día: "+ViewDialogs.money(store.cashSales(d))); paymentsSummary.setText("Abonos Clientes del Día: "+ViewDialogs.money(store.customerPayments(d))); expensesSummary.setText("Total Gastos: USD 0.00"); expectedSummary.setText("Efectivo Esperado: USD 0.00"); countedSummary.setText("Efectivo Contado: No registrado"); differenceSummary.setText("Diferencia de Arqueo: Pendiente"); return; }
        status.setForeground(new Color(25,135,84)); status.setText("Estado: Caja ABIERTA ("+r.getDate()+")");
        double sales=store.cashSales(d), payments=store.customerPayments(d), expected=store.expectedCash(d);
        openingSummary.setText("Efectivo Inicial: "+ViewDialogs.money(r.getOpeningCash())); cashSalesSummary.setText("Ventas Contado del Día: "+ViewDialogs.money(sales)); paymentsSummary.setText("Abonos Clientes del Día: "+ViewDialogs.money(payments)); expensesSummary.setText("Total Gastos: "+ViewDialogs.money(r.getTotalExpenses())); expectedSummary.setText("Efectivo Esperado: "+ViewDialogs.money(expected));
        if(r.isCashCountRecorded()){ double diff=store.cashDifference(d); countedSummary.setText("Efectivo Contado: "+ViewDialogs.money(r.getCountedCash())); String tag=diff==0?" (Cuadrado)":(diff>0?" (Sobrante)":" (Faltante)"); differenceSummary.setText("Diferencia de Arqueo: "+ViewDialogs.money(diff)+tag); } else { countedSummary.setText("Efectivo Contado: Pendiente de arqueo"); differenceSummary.setText("Diferencia de Arqueo: Pendiente"); }
        int i=0; for(CashExpense e:r.getExpenses()) expensesModel.addRow(new Object[]{++i,e.getDescription(),String.format(Locale.US,"%.2f",e.getAmount())});
    }
    public void openCash(){if(actionOpenCash()){opening.setText("");refresh();}}
    private boolean actionOpenCash(){String d=date.getText().trim(); if(!Validation.isValidDate(d)){ViewDialogs.warn(view,"Ingrese una fecha válida (YYYY-MM-DD).");return false;} try{double a=Double.parseDouble(opening.getText().trim());if(!ViewDialogs.confirm(view,"¿Abrir caja para "+d+" con "+ViewDialogs.money(a)+"?"))return false;store.openCash(d,a);ViewDialogs.info(view,"Caja abierta correctamente para la fecha "+d+".");return true;}catch(NumberFormatException e){ViewDialogs.warn(view,"Ingrese un monto inicial numérico válido.");}catch(IllegalArgumentException|BusinessRuleException e){ViewDialogs.warn(view,e.getMessage());}return false;}
    public void addExpense(){String d=date.getText().trim();if(!Validation.isText(description.getText())){ViewDialogs.warn(view,"La descripción del gasto es obligatoria.");return;}try{double a=Double.parseDouble(expenseAmount.getText().trim());if(!ViewDialogs.confirm(view,"¿Registrar gasto de "+ViewDialogs.money(a)+" en la caja del "+d+"?"))return;store.addExpense(d,description.getText(),a);ViewDialogs.info(view,"Gasto registrado correctamente.");description.setText("");expenseAmount.setText("");refresh();}catch(NumberFormatException e){ViewDialogs.warn(view,"Ingrese un monto numérico válido para el gasto.");}catch(IllegalArgumentException|BusinessRuleException e){ViewDialogs.warn(view,e.getMessage());}}
    public void recordCount(){String d=date.getText().trim();try{double a=Double.parseDouble(counted.getText().trim());if(!ViewDialogs.confirm(view,"¿Registrar conteo físico de "+ViewDialogs.money(a)+" para "+d+"?"))return;store.recordCashCount(d,a);ViewDialogs.info(view,"Arqueo de caja registrado correctamente.");counted.setText("");refresh();}catch(NumberFormatException e){ViewDialogs.warn(view,"Ingrese un monto numérico válido para el efectivo contado.");}catch(IllegalArgumentException|BusinessRuleException e){ViewDialogs.warn(view,e.getMessage());}}
}
