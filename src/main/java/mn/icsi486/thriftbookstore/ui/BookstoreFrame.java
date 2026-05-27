package mn.icsi486.thriftbookstore.ui;

import mn.icsi486.thriftbookstore.core.application.BookDto;
import mn.icsi486.thriftbookstore.core.application.BookService;
import mn.icsi486.thriftbookstore.core.domain.BookCategory;
import mn.icsi486.thriftbookstore.core.domain.BookCondition;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Swing inbound adapter.
 */
public class BookstoreFrame extends JFrame {
    private final BookService bookService;
    private final BookTableModel tableModel = new BookTableModel();

    private final JTable table = new JTable(tableModel);
    private final JTextField titleField = new JTextField(24);
    private final JTextField authorField = new JTextField(18);
    private final JTextField isbnField = new JTextField(18);
    private final JTextField priceField = new JTextField(12);
    private final JTextField descriptionField = new JTextField(24);
    private final JTextField sellerField = new JTextField(14);
    private final JComboBox<BookCondition> conditionCombo = new JComboBox<>(BookCondition.values());
    private final JComboBox<BookCategory> categoryCombo = new JComboBox<>(BookCategory.values());
    private final JLabel statusLabel = new JLabel("Бэлэн");

    private final JButton addButton = new JButton("Нэмэх");
    private final JButton deleteButton = new JButton("Устгах");
    private final JButton refreshButton = new JButton("Шинэчлэх");
    private final JButton markSoldButton = new JButton("Зарагдсан");
    private final JButton clearButton = new JButton("Цэвэрлэх");

    private Long currentlySelectedId;

    public BookstoreFrame(BookService bookService) {
        super("Thrift Bookstore System - Хуучин номын дэлгүүр");
        this.bookService = bookService;
        initializeUi();
        wireEvents();
        clearSelection();
        loadData();
    }

    private void initializeUi() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(formPanel, gbc, 0, "Номын нэр:", titleField);
        addFormRow(formPanel, gbc, 1, "Зохиолч:", authorField);
        addFormRow(formPanel, gbc, 2, "ISBN:", isbnField);
        addFormRow(formPanel, gbc, 3, "Үнэ (₮):", priceField);
        addFormRow(formPanel, gbc, 4, "Тайлбар:", descriptionField);
        addFormRow(formPanel, gbc, 5, "Худалдагч:", sellerField);
        addFormRow(formPanel, gbc, 6, "Нөхцөл:", conditionCombo);
        addFormRow(formPanel, gbc, 7, "Ангилал:", categoryCombo);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tablePane = new JScrollPane(table);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(markSoldButton);
        buttonPanel.add(clearButton);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(buttonPanel, BorderLayout.CENTER);
        southPanel.add(statusLabel, BorderLayout.SOUTH);

        add(formPanel, BorderLayout.NORTH);
        add(tablePane, BorderLayout.CENTER);
        add(southPanel, BorderLayout.SOUTH);

        table.setRowHeight(24);
        setSize(1200, 720);
        setLocationRelativeTo(null);
        updateActionState();
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent component) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(component, gbc);
    }

    private void wireEvents() {
        addButton.addActionListener(e -> addBook());
        deleteButton.addActionListener(e -> deleteBook());
        refreshButton.addActionListener(e -> loadData());
        markSoldButton.addActionListener(e -> markAsSold());
        clearButton.addActionListener(e -> clearSelection());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int selectedRow = table.getSelectedRow();
            if (selectedRow < 0) {
                currentlySelectedId = null;
                updateActionState();
                return;
            }
            BookDto book = tableModel.getRow(selectedRow);
            currentlySelectedId = book.id();
            titleField.setText(book.title());
            authorField.setText(book.author());
            isbnField.setText(book.isbn() == null ? "" : book.isbn());
            priceField.setText(String.valueOf(book.price()));
            descriptionField.setText(book.description() == null ? "" : book.description());
            sellerField.setText(book.sellerUsername());
            conditionCombo.setSelectedItem(book.condition());
            categoryCombo.setSelectedItem(book.category());
            updateActionState();
        });
    }

    private void loadData() {
        runInBackground(
                "Номын мэдээллийг ачаалж байна...",
                bookService::listAllBooks,
                books -> {
                    tableModel.setData(books);
                    statusLabel.setText(books.size() + " ном ачааллаа");
                    updateActionState();
                }
        );
    }

    private void addBook() {
        String title = titleField.getText();
        String author = authorField.getText();
        String isbn = isbnField.getText();
        double price = parsePrice();
        String description = descriptionField.getText();
        String seller = sellerField.getText();
        BookCondition condition = (BookCondition) conditionCombo.getSelectedItem();
        BookCategory category = (BookCategory) categoryCombo.getSelectedItem();

        runInBackground(
                "Шинэ ном нэмж байна...",
                () -> bookService.createBook(title, author, isbn, price, description, condition, category, seller),
                book -> {
                    statusLabel.setText("Шинэ ном нэмэгдлээ. ID=" + book.id());
                    clearSelection();
                    loadData();
                }
        );
    }

    private void deleteBook() {
        if (currentlySelectedId == null) {
            showError(new IllegalArgumentException("Эхлээд нэг мөр сонгоно уу."));
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this,
                "Сонгосон номыг устгах уу?", "Устгах баталгаажуулалт",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (answer != JOptionPane.YES_OPTION) return;

        Long id = currentlySelectedId;
        runInBackground(
                "Номыг устгаж байна...",
                () -> { bookService.deleteBook(id); return null; },
                ignored -> {
                    statusLabel.setText("Ном устлаа. ID=" + id);
                    clearSelection();
                    loadData();
                }
        );
    }

    private void markAsSold() {
        if (currentlySelectedId == null) {
            showError(new IllegalArgumentException("Эхлээд нэг мөр сонгоно уу."));
            return;
        }
        Long id = currentlySelectedId;
        runInBackground(
                "Номыг зарагдсан болгож байна...",
                () -> bookService.markAsSold(id),
                book -> {
                    statusLabel.setText("ID=" + book.id() + " -> Зарагдсан");
                    clearSelection();
                    loadData();
                }
        );
    }

    private void clearSelection() {
        table.clearSelection();
        currentlySelectedId = null;
        titleField.setText("");
        authorField.setText("");
        isbnField.setText("");
        priceField.setText("0");
        descriptionField.setText("");
        sellerField.setText("");
        conditionCombo.setSelectedIndex(0);
        categoryCombo.setSelectedIndex(0);
        updateActionState();
    }

    private void updateActionState() {
        boolean selected = currentlySelectedId != null;
        deleteButton.setEnabled(selected);
        markSoldButton.setEnabled(selected);
    }

    private double parsePrice() {
        String raw = priceField.getText();
        try {
            return Double.parseDouble(raw == null ? "0" : raw.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Үнэ тоо байх ёстой");
        }
    }

    private <T> void runInBackground(String busyText, Supplier<T> supplier, Consumer<T> onSuccess) {
        setBusy(true, busyText);
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() {
                return supplier.get();
            }

            @Override
            protected void done() {
                try {
                    T result = get();
                    onSuccess.accept(result);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError(ex);
                } catch (ExecutionException ex) {
                    showError(ex.getCause() == null ? ex : ex.getCause());
                } finally {
                    setBusy(false, "Бэлэн");
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy, String text) {
        statusLabel.setText(text);
        addButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
        clearButton.setEnabled(!busy);
        table.setEnabled(!busy);
        if (!busy) updateActionState();
    }

    private void showError(Throwable throwable) {
        String message = throwable == null ? "Тодорхойгүй алдаа" : throwable.getMessage();
        JOptionPane.showMessageDialog(this, message, "Системийн алдаа", JOptionPane.ERROR_MESSAGE);
        statusLabel.setText("Алдаа: " + message);
    }
}
