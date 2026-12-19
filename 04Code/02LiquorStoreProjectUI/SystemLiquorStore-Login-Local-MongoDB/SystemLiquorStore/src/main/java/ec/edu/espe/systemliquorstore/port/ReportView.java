package ec.edu.espe.systemliquorstore.port;

public interface ReportView extends Screen {
    String startDate();
    String endDate();
    String exportDirectory();
    void setPeriod(String start, String end);
    void setExportDirectory(String directory);
    void addPdfType(String label);
    int selectedPdfIndex();
    void showSummary(int salesCount, String revenue, String profit, String margin);
    void clearBestSellers();
    void addBestSeller(int position, String code, String name, int units, String revenue,
            String profit);
}
