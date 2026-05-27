package mn.icsi486.thriftbookstore.ui;

import mn.icsi486.thriftbookstore.core.application.BookDto;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * Adapter: List<BookDto> -> JTable.
 */
public class BookTableModel extends AbstractTableModel {
    private final String[] columns = {"ID", "Номын нэр", "Зохиолч", "Үнэ (₮)", "Нөхцөл", "Ангилал", "Төлөв", "Худалдагч"};
    private List<BookDto> data = new ArrayList<>();

    public void setData(List<BookDto> data) {
        this.data = data == null ? new ArrayList<>() : new ArrayList<>(data);
        fireTableDataChanged();
    }

    public BookDto getRow(int rowIndex) {
        return data.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        BookDto book = data.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> book.id();
            case 1 -> book.title();
            case 2 -> book.author();
            case 3 -> String.format("%.0f₮", book.price());
            case 4 -> toMongolianCondition(book.condition().name());
            case 5 -> book.category().name();
            case 6 -> toMongolianStatus(book.status().name());
            case 7 -> book.sellerUsername();
            default -> "";
        };
    }

    private String toMongolianStatus(String status) {
        return switch (status) {
            case "AVAILABLE" -> "Бэлэн";
            case "SOLD" -> "Зарагдсан";
            case "RESERVED" -> "Захиалсан";
            case "REMOVED" -> "Устгасан";
            default -> status;
        };
    }

    private String toMongolianCondition(String condition) {
        return switch (condition) {
            case "NEW" -> "Шинэ";
            case "LIKE_NEW" -> "Шинэ шиг";
            case "GOOD" -> "Сайн";
            case "FAIR" -> "Дунд";
            case "POOR" -> "Муу";
            default -> condition;
        };
    }
}
